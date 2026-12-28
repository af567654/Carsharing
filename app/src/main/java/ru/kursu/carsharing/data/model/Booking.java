package ru.kursu.carsharing.data.model;

/** Бронирование автомобиля. */
public class Booking {
    public static final String STATUS_NEW = "NEW";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_CANCELLED = "CANCELLED";

    public long id;
    public long userId;
    public long carId;
    public long startTs;
    public long endTs;
    public int hours;
    public int total;
    public String status;
    public long createdAt;

    // Поля, получаемые через JOIN
    public String carTitle;
    public String plate;
    public String userName;
    public String services;

    /** Бронь ещё не завершена и не отменена. */
    public boolean isActive() {
        return STATUS_NEW.equals(status) || STATUS_CONFIRMED.equals(status);
    }
}
