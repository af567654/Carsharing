package ru.kursu.carsharing.util;

import android.content.Context;

import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.model.Booking;

/** Форматирование дат, периодов аренды и статусов броней. */
public final class FormatUtil {
    private static final String DATE_PATTERN = "dd.MM.yyyy";
    private static final String TIME_PATTERN = "HH:mm";

    private FormatUtil() {
    }

    public static String date(long ts) {
        return new SimpleDateFormat(DATE_PATTERN, Locale.getDefault()).format(new Date(ts));
    }

    public static String time(long ts) {
        return new SimpleDateFormat(TIME_PATTERN, Locale.getDefault()).format(new Date(ts));
    }

    public static String dateTime(long ts) {
        return date(ts) + " " + time(ts);
    }

    public static String period(Context context, Booking b) {
        if (date(b.startTs).equals(date(b.endTs))) {
            return context.getString(R.string.period_same_day_fmt,
                    date(b.startTs), time(b.startTs), time(b.endTs), b.hours);
        }
        return context.getString(R.string.period_diff_fmt,
                dateTime(b.startTs), dateTime(b.endTs), b.hours);
    }

    public static String statusText(Context context, String status) {
        int res;
        if (Booking.STATUS_CONFIRMED.equals(status)) {
            res = R.string.status_confirmed;
        } else if (Booking.STATUS_DONE.equals(status)) {
            res = R.string.status_done;
        } else if (Booking.STATUS_CANCELLED.equals(status)) {
            res = R.string.status_cancelled;
        } else {
            res = R.string.status_new;
        }
        return context.getString(res);
    }

    public static int statusColor(Context context, String status) {
        int res;
        if (Booking.STATUS_CONFIRMED.equals(status)) {
            res = R.color.status_confirmed;
        } else if (Booking.STATUS_DONE.equals(status)) {
            res = R.color.status_done;
        } else if (Booking.STATUS_CANCELLED.equals(status)) {
            res = R.color.status_cancelled;
        } else {
            res = R.color.status_new;
        }
        return ContextCompat.getColor(context, res);
    }
}
