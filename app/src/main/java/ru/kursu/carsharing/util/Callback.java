package ru.kursu.carsharing.util;

/** Обратный вызов, который выполняется в главном потоке после операции в фоновом потоке. */
public interface Callback<T> {
    void onResult(T result);
}
