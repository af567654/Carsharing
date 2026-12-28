package ru.kursu.carsharing.data.model;

/** Автомобиль каршеринга. */
public class Car {
    public long id;
    public String brand;
    public String model;
    public int year;
    public String plate;
    public String category;
    public int pricePerHour;
    public int seats;
    public String fuel;
    public String description;
    public boolean available;
    /** Средняя оценка по отзывам (0, если отзывов нет). */
    public double avgRating;
    public int reviewsCount;

    public String title() {
        return brand + " " + model;
    }
}
