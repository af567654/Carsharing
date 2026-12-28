package ru.kursu.carsharing.data.model;

/** Пользователь приложения (клиент или администратор). */
public class User {
    public static final String ROLE_CLIENT = "client";
    public static final String ROLE_ADMIN = "admin";

    public long id;
    public String login;
    public String fullName;
    public String phone;
    public String role;

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }
}
