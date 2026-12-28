package ru.kursu.carsharing.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Создание и обновление версий базы данных SQLite.
 * Схема: users, cars, services, bookings, booking_services, reviews (6 связанных таблиц).
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "carsharing.db";
    public static final int DB_VERSION = 1;

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // В SQLite внешние ключи по умолчанию выключены, включаем явно
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "login TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                + "password_hash TEXT NOT NULL, "
                + "full_name TEXT NOT NULL, "
                + "phone TEXT, "
                + "role TEXT NOT NULL DEFAULT 'client')");

        db.execSQL("CREATE TABLE cars ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "brand TEXT NOT NULL, "
                + "model TEXT NOT NULL, "
                + "year INTEGER NOT NULL, "
                + "plate TEXT NOT NULL UNIQUE, "
                + "category TEXT NOT NULL, "
                + "price_per_hour INTEGER NOT NULL, "
                + "seats INTEGER NOT NULL, "
                + "fuel TEXT NOT NULL, "
                + "description TEXT, "
                + "available INTEGER NOT NULL DEFAULT 1)");

        db.execSQL("CREATE TABLE services ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL UNIQUE, "
                + "price INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE bookings ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL, "
                + "car_id INTEGER NOT NULL, "
                + "start_ts INTEGER NOT NULL, "
                + "end_ts INTEGER NOT NULL, "
                + "hours INTEGER NOT NULL, "
                + "total INTEGER NOT NULL, "
                + "status TEXT NOT NULL DEFAULT 'NEW', "
                + "created_at INTEGER NOT NULL, "
                + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (car_id) REFERENCES cars(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE booking_services ("
                + "booking_id INTEGER NOT NULL, "
                + "service_id INTEGER NOT NULL, "
                + "PRIMARY KEY (booking_id, service_id), "
                + "FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE CASCADE)");

        db.execSQL("CREATE TABLE reviews ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "user_id INTEGER NOT NULL, "
                + "car_id INTEGER NOT NULL, "
                + "rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5), "
                + "comment TEXT NOT NULL, "
                + "created_at INTEGER NOT NULL, "
                + "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE, "
                + "FOREIGN KEY (car_id) REFERENCES cars(id) ON DELETE CASCADE)");

        db.execSQL("CREATE INDEX idx_bookings_car ON bookings(car_id, start_ts)");
        db.execSQL("CREATE INDEX idx_reviews_car ON reviews(car_id)");

        SeedData.fill(context, db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Учебный вариант миграции: удаляем таблицы (сначала дочерние) и создаём заново
        db.execSQL("DROP TABLE IF EXISTS booking_services");
        db.execSQL("DROP TABLE IF EXISTS reviews");
        db.execSQL("DROP TABLE IF EXISTS bookings");
        db.execSQL("DROP TABLE IF EXISTS services");
        db.execSQL("DROP TABLE IF EXISTS cars");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }
}
