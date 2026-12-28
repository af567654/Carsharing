package ru.kursu.carsharing;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

import ru.kursu.carsharing.util.SessionManager;

/** Применяет сохранённую тему (светлая/тёмная) при запуске приложения. */
public class CarsharingApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppCompatDelegate.setDefaultNightMode(new SessionManager(this).getNightMode());
    }
}
