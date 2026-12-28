package ru.kursu.carsharing.data.model;

/** Отзыв клиента об автомобиле. */
public class Review {
    public long id;
    public String userName;
    public int rating;
    public String comment;
    public long createdAt;
}
