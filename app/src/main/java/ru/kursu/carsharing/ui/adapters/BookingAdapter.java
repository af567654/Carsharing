package ru.kursu.carsharing.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.model.Booking;
import ru.kursu.carsharing.util.FormatUtil;

/**
 * Адаптер списка броней.
 * Клиент видит кнопку «Отменить» у активных броней, администратор - «Изменить статус».
 */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.Holder> {

    public interface OnBookingAction {
        void onAction(Booking booking, View anchor);
    }

    private final List<Booking> items = new ArrayList<>();
    private final boolean adminMode;
    private final OnBookingAction listener;

    public BookingAdapter(boolean adminMode, OnBookingAction listener) {
        this.adminMode = adminMode;
        this.listener = listener;
    }

    public void submit(List<Booking> bookings) {
        items.clear();
        items.addAll(bookings);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final Booking b = items.get(position);
        Context context = h.itemView.getContext();

        h.car.setText(context.getString(R.string.booking_car_fmt, b.carTitle, b.plate));
        h.status.setText(FormatUtil.statusText(context, b.status));
        h.status.setTextColor(FormatUtil.statusColor(context, b.status));
        h.period.setText(FormatUtil.period(context, b));
        if (b.services == null || b.services.isEmpty()) {
            h.services.setText(R.string.booking_no_services);
        } else {
            h.services.setText(context.getString(R.string.booking_services_fmt, b.services));
        }
        h.total.setText(context.getString(R.string.booking_total_short_fmt, b.total));

        if (adminMode) {
            h.user.setVisibility(View.VISIBLE);
            h.user.setText(context.getString(R.string.booking_user_fmt, b.userName));
            h.action.setVisibility(View.VISIBLE);
            h.action.setText(R.string.change_status);
        } else {
            h.user.setVisibility(View.GONE);
            if (b.isActive()) {
                h.action.setVisibility(View.VISIBLE);
                h.action.setText(R.string.cancel_booking);
            } else {
                h.action.setVisibility(View.GONE);
            }
        }
        h.action.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(b, v);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView car;
        final TextView status;
        final TextView period;
        final TextView services;
        final TextView user;
        final TextView total;
        final Button action;

        Holder(@NonNull View itemView) {
            super(itemView);
            car = itemView.findViewById(R.id.tvBookingCar);
            status = itemView.findViewById(R.id.tvBookingStatus);
            period = itemView.findViewById(R.id.tvBookingPeriod);
            services = itemView.findViewById(R.id.tvBookingServices);
            user = itemView.findViewById(R.id.tvBookingUser);
            total = itemView.findViewById(R.id.tvBookingTotal);
            action = itemView.findViewById(R.id.btnBookingAction);
        }
    }
}
