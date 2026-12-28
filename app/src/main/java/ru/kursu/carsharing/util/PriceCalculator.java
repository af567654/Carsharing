package ru.kursu.carsharing.util;

/**
 * Расчёт стоимости аренды.
 * Итого = часы * тариф - скидка + доп. услуги.
 * Скидка 10% на аренду, если автомобиль берут от 8 часов.
 */
public final class PriceCalculator {
    public static final int DISCOUNT_FROM_HOURS = 8;
    public static final int DISCOUNT_PERCENT = 10;

    private PriceCalculator() {
    }

    public static int base(int pricePerHour, int hours) {
        return pricePerHour * hours;
    }

    public static int discount(int pricePerHour, int hours) {
        if (hours < DISCOUNT_FROM_HOURS) {
            return 0;
        }
        return base(pricePerHour, hours) * DISCOUNT_PERCENT / 100;
    }

    public static int total(int pricePerHour, int hours, int servicesSum) {
        return base(pricePerHour, hours) - discount(pricePerHour, hours) + servicesSum;
    }
}
