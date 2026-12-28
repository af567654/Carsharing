package ru.kursu.carsharing.ui.adapters;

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
import ru.kursu.carsharing.data.model.ExtraService;

/** Адаптер списка дополнительных услуг (панель администратора). */
public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.Holder> {

    public interface OnDelete {
        void onDelete(ExtraService service);
    }

    private final List<ExtraService> items = new ArrayList<>();
    private final OnDelete listener;

    public ServiceAdapter(OnDelete listener) {
        this.listener = listener;
    }

    public void submit(List<ExtraService> services) {
        items.clear();
        items.addAll(services);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_service, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        final ExtraService s = items.get(position);
        h.name.setText(s.name);
        h.price.setText(h.itemView.getContext().getString(R.string.price_fmt, s.price));
        h.delete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(s);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView price;
        final Button delete;

        Holder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvServiceName);
            price = itemView.findViewById(R.id.tvServicePrice);
            delete = itemView.findViewById(R.id.btnServiceDelete);
        }
    }
}
