package ru.kursu.carsharing.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.res.Resources;
import android.database.sqlite.SQLiteDatabase;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.model.Booking;
import ru.kursu.carsharing.data.model.User;
import ru.kursu.carsharing.util.HashUtil;
import ru.kursu.carsharing.util.PriceCalculator;

/** Начальные данные: пользователи, 30 автомобилей, услуги, отзывы и примеры броней. */
final class SeedData {
    private static final long HOUR = 3600_000L;
    private static final long DAY = 24 * HOUR;

    private SeedData() {
    }

    static void fill(Context context, SQLiteDatabase db) {
        Resources res = context.getResources();

        insertUser(db, "admin", "admin123", res.getString(R.string.seed_admin_name),
                "+7 900 000-00-00", User.ROLE_ADMIN);
        insertUser(db, "demo", "demo123", res.getString(R.string.seed_user_name),
                "+7 900 111-22-33", User.ROLE_CLIENT);

        // brand|model|year|plate|category|price|seats|fuel|description|available
        for (String row : res.getStringArray(R.array.seed_cars)) {
            String[] p = row.split("\\|");
            ContentValues v = new ContentValues();
            v.put("brand", p[0]);
            v.put("model", p[1]);
            v.put("year", Integer.parseInt(p[2]));
            v.put("plate", p[3]);
            v.put("category", p[4]);
            v.put("price_per_hour", Integer.parseInt(p[5]));
            v.put("seats", Integer.parseInt(p[6]));
            v.put("fuel", p[7]);
            v.put("description", p[8]);
            v.put("available", Integer.parseInt(p[9]));
            db.insert("cars", null, v);
        }

        // name|price
        for (String row : res.getStringArray(R.array.seed_services)) {
            String[] p = row.split("\\|");
            ContentValues v = new ContentValues();
            v.put("name", p[0]);
            v.put("price", Integer.parseInt(p[1]));
            db.insert("services", null, v);
        }

        long now = System.currentTimeMillis();

        // carId|userId|rating|comment|daysAgo
        for (String row : res.getStringArray(R.array.seed_reviews)) {
            String[] p = row.split("\\|");
            ContentValues v = new ContentValues();
            v.put("car_id", Long.parseLong(p[0]));
            v.put("user_id", Long.parseLong(p[1]));
            v.put("rating", Integer.parseInt(p[2]));
            v.put("comment", p[3]);
            v.put("created_at", now - Long.parseLong(p[4]) * DAY);
            db.insert("reviews", null, v);
        }

        // Примеры броней (услуги: 1 - детское кресло 150, 2 - КАСКО 300, 3 - доп. водитель 200)
        insertBooking(db, 2, 1, now - 3 * DAY, 4, 250, 150, Booking.STATUS_DONE, new long[]{1});
        insertBooking(db, 2, 11, now + DAY, 6, 350, 300, Booking.STATUS_CONFIRMED, new long[]{2});
        insertBooking(db, 2, 19, now + 2 * DAY, 10, 480, 350, Booking.STATUS_NEW, new long[]{1, 3});
        insertBooking(db, 1, 28, now - DAY, 2, 800, 0, Booking.STATUS_CANCELLED, new long[]{});
    }

    private static void insertUser(SQLiteDatabase db, String login, String password,
                                   String fullName, String phone, String role) {
        ContentValues v = new ContentValues();
        v.put("login", login);
        v.put("password_hash", HashUtil.sha256(password));
        v.put("full_name", fullName);
        v.put("phone", phone);
        v.put("role", role);
        db.insert("users", null, v);
    }

    private static void insertBooking(SQLiteDatabase db, long userId, long carId, long startTs,
                                      int hours, int pricePerHour, int servicesSum,
                                      String status, long[] serviceIds) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("car_id", carId);
        v.put("start_ts", startTs);
        v.put("end_ts", startTs + hours * HOUR);
        v.put("hours", hours);
        v.put("total", PriceCalculator.total(pricePerHour, hours, servicesSum));
        v.put("status", status);
        v.put("created_at", System.currentTimeMillis());
        long bookingId = db.insert("bookings", null, v);
        for (long serviceId : serviceIds) {
            ContentValues link = new ContentValues();
            link.put("booking_id", bookingId);
            link.put("service_id", serviceId);
            db.insert("booking_services", null, link);
        }
    }
}
