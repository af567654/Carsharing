package ru.kursu.carsharing.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteConstraintException;
import android.database.sqlite.SQLiteDatabase;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import ru.kursu.carsharing.data.model.Booking;
import ru.kursu.carsharing.data.model.Car;
import ru.kursu.carsharing.data.model.ExtraService;
import ru.kursu.carsharing.data.model.Review;
import ru.kursu.carsharing.data.model.User;
import ru.kursu.carsharing.util.Callback;
import ru.kursu.carsharing.util.HashUtil;

/**
 * Паттерн Repository: единая точка доступа к данным, изолирует SQL-запросы от интерфейса.
 * Все операции CRUD выполняются в фоновом потоке (ExecutorService),
 * результат возвращается в главный поток через Callback.
 * При ошибке БД в Callback приходит null.
 */
public class Repository {
    private static final String TAG = "Repository";

    public static final int BOOKING_OK = 1;
    public static final int BOOKING_BUSY = 0;
    public static final int BOOKING_ERROR = -1;

    private static final String USER_SELECT = "SELECT id, login, full_name, phone, role FROM users ";

    private static final String CAR_SELECT = "SELECT c.id, c.brand, c.model, c.year, c.plate, c.category, "
            + "c.price_per_hour, c.seats, c.fuel, c.description, c.available, "
            + "(SELECT AVG(r.rating) FROM reviews r WHERE r.car_id = c.id) AS avg_rating, "
            + "(SELECT COUNT(*) FROM reviews r WHERE r.car_id = c.id) AS reviews_count "
            + "FROM cars c ";

    private static final String BOOKING_SELECT = "SELECT b.id, b.user_id, b.car_id, b.start_ts, b.end_ts, "
            + "b.hours, b.total, b.status, b.created_at, c.brand || ' ' || c.model AS car_title, "
            + "c.plate, u.full_name, "
            + "(SELECT GROUP_CONCAT(s.name, ', ') FROM booking_services bs "
            + "JOIN services s ON s.id = bs.service_id WHERE bs.booking_id = b.id) AS services "
            + "FROM bookings b JOIN cars c ON c.id = b.car_id JOIN users u ON u.id = b.user_id ";

    private static Repository instance;

    private final DatabaseHelper helper;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private Repository(Context context) {
        helper = new DatabaseHelper(context);
    }

    public static synchronized Repository getInstance(Context context) {
        if (instance == null) {
            instance = new Repository(context.getApplicationContext());
        }
        return instance;
    }

    /** Выполняет задачу в фоновом потоке и возвращает результат в главный поток. */
    private <T> void async(Callable<T> job, Callback<T> callback) {
        executor.execute(() -> {
            T result = null;
            try {
                result = job.call();
            } catch (Exception e) {
                Log.e(TAG, "Database error", e);
            }
            final T finalResult = result;
            mainHandler.post(() -> {
                if (callback != null) {
                    callback.onResult(finalResult);
                }
            });
        });
    }

    private static String[] args(Object... values) {
        String[] result = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = String.valueOf(values[i]);
        }
        return result;
    }

    // ======================================================================
    // Пользователи
    // ======================================================================

    public void login(String login, String password, Callback<User> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            try (Cursor c = db.rawQuery(USER_SELECT + "WHERE login = ? AND password_hash = ?",
                    new String[]{login, HashUtil.sha256(password)})) {
                return c.moveToFirst() ? readUser(c) : null;
            }
        }, callback);
    }

    /** Возвращает созданного пользователя или null, если логин занят. */
    public void register(String login, String password, String fullName, String phone,
                         Callback<User> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("login", login);
            v.put("password_hash", HashUtil.sha256(password));
            v.put("full_name", fullName);
            v.put("phone", phone);
            v.put("role", User.ROLE_CLIENT);
            long id = db.insert("users", null, v);
            if (id == -1) {
                return null;
            }
            User user = new User();
            user.id = id;
            user.login = login;
            user.fullName = fullName;
            user.phone = phone;
            user.role = User.ROLE_CLIENT;
            return user;
        }, callback);
    }

    public void getUser(long id, Callback<User> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            try (Cursor c = db.rawQuery(USER_SELECT + "WHERE id = ?", args(id))) {
                return c.moveToFirst() ? readUser(c) : null;
            }
        }, callback);
    }

    public void updateProfile(long id, String fullName, String phone, Callback<Boolean> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("full_name", fullName);
            v.put("phone", phone);
            return db.update("users", v, "id = ?", args(id)) > 0;
        }, callback);
    }

    private static User readUser(Cursor c) {
        User u = new User();
        u.id = c.getLong(0);
        u.login = c.getString(1);
        u.fullName = c.getString(2);
        u.phone = c.getString(3);
        u.role = c.getString(4);
        return u;
    }

    // ======================================================================
    // Автомобили
    // ======================================================================

    /** Поиск по марке, модели или номеру + фильтр по категории (category == null - все). */
    public void getCars(String query, String category, Callback<List<Car>> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            StringBuilder sql = new StringBuilder(CAR_SELECT).append("WHERE 1 = 1 ");
            List<String> params = new ArrayList<>();
            if (query != null && !query.trim().isEmpty()) {
                sql.append("AND (c.brand LIKE ? OR c.model LIKE ? OR c.plate LIKE ?) ");
                String like = "%" + query.trim() + "%";
                params.add(like);
                params.add(like);
                params.add(like);
            }
            if (category != null) {
                sql.append("AND c.category = ? ");
                params.add(category);
            }
            sql.append("ORDER BY c.available DESC, c.brand, c.model");
            List<Car> result = new ArrayList<>();
            try (Cursor c = db.rawQuery(sql.toString(), params.toArray(new String[0]))) {
                while (c.moveToNext()) {
                    result.add(readCar(c));
                }
            }
            return result;
        }, callback);
    }

    public void getCar(long id, Callback<Car> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            try (Cursor c = db.rawQuery(CAR_SELECT + "WHERE c.id = ?", args(id))) {
                return c.moveToFirst() ? readCar(c) : null;
            }
        }, callback);
    }

    public void getCategories(Callback<List<String>> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            List<String> result = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT DISTINCT category FROM cars ORDER BY category", null)) {
                while (c.moveToNext()) {
                    result.add(c.getString(0));
                }
            }
            return result;
        }, callback);
    }

    /**
     * Создаёт (car.id == 0) или обновляет автомобиль.
     * Возвращает id, либо -1 если госномер уже существует.
     */
    public void saveCar(Car car, Callback<Long> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("brand", car.brand);
            v.put("model", car.model);
            v.put("year", car.year);
            v.put("plate", car.plate);
            v.put("category", car.category);
            v.put("price_per_hour", car.pricePerHour);
            v.put("seats", car.seats);
            v.put("fuel", car.fuel);
            v.put("description", car.description);
            v.put("available", car.available ? 1 : 0);
            if (car.id == 0) {
                return db.insert("cars", null, v);
            }
            try {
                int rows = db.update("cars", v, "id = ?", args(car.id));
                return rows > 0 ? car.id : -1L;
            } catch (SQLiteConstraintException e) {
                return -1L;
            }
        }, callback);
    }

    public void deleteCar(long id, Callback<Boolean> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            return db.delete("cars", "id = ?", args(id)) > 0;
        }, callback);
    }

    private static Car readCar(Cursor c) {
        Car car = new Car();
        car.id = c.getLong(0);
        car.brand = c.getString(1);
        car.model = c.getString(2);
        car.year = c.getInt(3);
        car.plate = c.getString(4);
        car.category = c.getString(5);
        car.pricePerHour = c.getInt(6);
        car.seats = c.getInt(7);
        car.fuel = c.getString(8);
        car.description = c.getString(9);
        car.available = c.getInt(10) == 1;
        car.avgRating = c.isNull(11) ? 0 : c.getDouble(11);
        car.reviewsCount = c.getInt(12);
        return car;
    }

    // ======================================================================
    // Дополнительные услуги
    // ======================================================================

    public void getServices(Callback<List<ExtraService>> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            List<ExtraService> result = new ArrayList<>();
            try (Cursor c = db.rawQuery("SELECT id, name, price FROM services ORDER BY id", null)) {
                while (c.moveToNext()) {
                    ExtraService s = new ExtraService();
                    s.id = c.getLong(0);
                    s.name = c.getString(1);
                    s.price = c.getInt(2);
                    result.add(s);
                }
            }
            return result;
        }, callback);
    }

    /** Возвращает id новой услуги или -1, если услуга с таким названием уже есть. */
    public void addService(String name, int price, Callback<Long> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("name", name);
            v.put("price", price);
            return db.insert("services", null, v);
        }, callback);
    }

    public void deleteService(long id, Callback<Boolean> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            return db.delete("services", "id = ?", args(id)) > 0;
        }, callback);
    }

    // ======================================================================
    // Бронирования
    // ======================================================================

    /**
     * Создаёт бронь вместе с выбранными услугами в одной транзакции.
     * Перед этим проверяет, что автомобиль свободен на выбранный период.
     */
    public void createBooking(long userId, long carId, long startTs, int hours, int total,
                              List<Long> serviceIds, Callback<Integer> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            long endTs = startTs + hours * 3600_000L;

            String busySql = "SELECT COUNT(*) FROM bookings WHERE car_id = ? AND status IN ('"
                    + Booking.STATUS_NEW + "','" + Booking.STATUS_CONFIRMED + "') "
                    + "AND start_ts < ? AND end_ts > ?";
            try (Cursor c = db.rawQuery(busySql, args(carId, endTs, startTs))) {
                if (c.moveToFirst() && c.getInt(0) > 0) {
                    return BOOKING_BUSY;
                }
            }

            db.beginTransaction();
            try {
                ContentValues v = new ContentValues();
                v.put("user_id", userId);
                v.put("car_id", carId);
                v.put("start_ts", startTs);
                v.put("end_ts", endTs);
                v.put("hours", hours);
                v.put("total", total);
                v.put("status", Booking.STATUS_NEW);
                v.put("created_at", System.currentTimeMillis());
                long bookingId = db.insertOrThrow("bookings", null, v);
                for (Long serviceId : serviceIds) {
                    ContentValues link = new ContentValues();
                    link.put("booking_id", bookingId);
                    link.put("service_id", serviceId);
                    db.insertOrThrow("booking_services", null, link);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
            return BOOKING_OK;
        }, callback);
    }

    public void getUserBookings(long userId, boolean activeOnly, Callback<List<Booking>> callback) {
        async(() -> {
            String statuses = activeOnly
                    ? "('" + Booking.STATUS_NEW + "','" + Booking.STATUS_CONFIRMED + "')"
                    : "('" + Booking.STATUS_DONE + "','" + Booking.STATUS_CANCELLED + "')";
            return queryBookings(BOOKING_SELECT + "WHERE b.user_id = ? AND b.status IN " + statuses
                    + " ORDER BY b.start_ts DESC", args(userId));
        }, callback);
    }

    public void getAllBookings(Callback<List<Booking>> callback) {
        async(() -> queryBookings(BOOKING_SELECT + "ORDER BY b.created_at DESC", null), callback);
    }

    public void updateBookingStatus(long bookingId, String status, Callback<Boolean> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("status", status);
            return db.update("bookings", v, "id = ?", args(bookingId)) > 0;
        }, callback);
    }

    private List<Booking> queryBookings(String sql, String[] params) {
        SQLiteDatabase db = helper.getReadableDatabase();
        List<Booking> result = new ArrayList<>();
        try (Cursor c = db.rawQuery(sql, params)) {
            while (c.moveToNext()) {
                Booking b = new Booking();
                b.id = c.getLong(0);
                b.userId = c.getLong(1);
                b.carId = c.getLong(2);
                b.startTs = c.getLong(3);
                b.endTs = c.getLong(4);
                b.hours = c.getInt(5);
                b.total = c.getInt(6);
                b.status = c.getString(7);
                b.createdAt = c.getLong(8);
                b.carTitle = c.getString(9);
                b.plate = c.getString(10);
                b.userName = c.getString(11);
                b.services = c.getString(12);
                result.add(b);
            }
        }
        return result;
    }

    // ======================================================================
    // Отзывы
    // ======================================================================

    public void getReviews(long carId, Callback<List<Review>> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getReadableDatabase();
            List<Review> result = new ArrayList<>();
            String sql = "SELECT r.id, u.full_name, r.rating, r.comment, r.created_at "
                    + "FROM reviews r JOIN users u ON u.id = r.user_id "
                    + "WHERE r.car_id = ? ORDER BY r.created_at DESC";
            try (Cursor c = db.rawQuery(sql, args(carId))) {
                while (c.moveToNext()) {
                    Review r = new Review();
                    r.id = c.getLong(0);
                    r.userName = c.getString(1);
                    r.rating = c.getInt(2);
                    r.comment = c.getString(3);
                    r.createdAt = c.getLong(4);
                    result.add(r);
                }
            }
            return result;
        }, callback);
    }

    public void addReview(long userId, long carId, int rating, String comment,
                          Callback<Boolean> callback) {
        async(() -> {
            SQLiteDatabase db = helper.getWritableDatabase();
            ContentValues v = new ContentValues();
            v.put("user_id", userId);
            v.put("car_id", carId);
            v.put("rating", rating);
            v.put("comment", comment);
            v.put("created_at", System.currentTimeMillis());
            return db.insert("reviews", null, v) != -1;
        }, callback);
    }
}
