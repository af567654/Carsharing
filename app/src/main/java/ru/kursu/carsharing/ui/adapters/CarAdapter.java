package ru.kursu.carsharing.ui.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.model.Car;

/** Адаптер списка автомобилей. В режиме администратора показывает кнопки «Изменить» и «Удалить». */
public class CarAdapter extends RecyclerView.Adapter<CarAdapter.Holder> {

    public interface OnCarClick {
        void onClick(Car car);
    }

    public interface OnCarAdminAction {
        void onEdit(Car car);

        void onDelete(Car car);
    }

    private final List<Car> items = new ArrayList<>();
    private final OnCarClick clickListener;
    private final OnCarAdminAction adminListener;

    public CarAdapter(OnCarClick clickListener, OnCarAdminAction adminListener) {
        this.clickListener = clickListener;
        this.adminListener = adminListener;
    }

    public void submit(List<Car> cars) {
        items.clear();
        items.addAll(cars);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_car, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final Car car = items.get(position);
        Context context = h.itemView.getContext();

        h.title.setText(car.title());
        h.plate.setText(context.getString(R.string.car_plate_fmt, car.plate));
        h.info.setText(context.getString(R.string.car_info_fmt,
                car.category, car.year, car.seats, car.fuel));
        h.price.setText(context.getString(R.string.price_per_hour_fmt, car.pricePerHour));
        if (car.reviewsCount == 0) {
            h.rating.setText(R.string.no_rating);
        } else {
            h.rating.setText(context.getString(R.string.rating_fmt, car.avgRating, car.reviewsCount));
        }
        h.status.setText(car.available ? R.string.car_available : R.string.car_unavailable);
        h.status.setTextColor(ContextCompat.getColor(context,
                car.available ? R.color.status_confirmed : R.color.status_cancelled));

        h.itemView.setOnClickListener(v -> {
            if (clickListener != null) {
                clickListener.onClick(car);
            }
        });

        if (adminListener != null) {
            h.adminRow.setVisibility(View.VISIBLE);
            h.btnEdit.setOnClickListener(v -> adminListener.onEdit(car));
            h.btnDelete.setOnClickListener(v -> adminListener.onDelete(car));
        } else {
            h.adminRow.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView plate;
        final TextView info;
        final TextView price;
        final TextView rating;
        final TextView status;
        final View adminRow;
        final Button btnEdit;
        final Button btnDelete;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvCarTitle);
            plate = itemView.findViewById(R.id.tvCarPlate);
            info = itemView.findViewById(R.id.tvCarInfo);
            price = itemView.findViewById(R.id.tvCarPrice);
            rating = itemView.findViewById(R.id.tvCarRating);
            status = itemView.findViewById(R.id.tvCarStatus);
            adminRow = itemView.findViewById(R.id.layoutCarAdmin);
            btnEdit = itemView.findViewById(R.id.btnCarEdit);
            btnDelete = itemView.findViewById(R.id.btnCarDelete);
        }
    }
}
