package ru.kursu.carsharing.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Booking;
import ru.kursu.carsharing.ui.adapters.BookingAdapter;

/** Администратор: просмотр всех броней и смена их статуса. */
public class AdminBookingsFragment extends Fragment {
    private Repository repository;
    private BookingAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    public AdminBookingsFragment() {
        super(R.layout.fragment_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = Repository.getInstance(requireContext());

        RecyclerView rvList = view.findViewById(R.id.rvList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);

        rvList.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookingAdapter(true, this::showStatusMenu);
        rvList.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        if (getView() == null) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        repository.getAllBookings(bookings -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            progress.setVisibility(View.GONE);
            List<Booking> list = bookings == null ? new ArrayList<>() : bookings;
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void showStatusMenu(Booking booking, View anchor) {
        PopupMenu popup = new PopupMenu(requireContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.booking_status, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            String status;
            int id = item.getItemId();
            if (id == R.id.status_confirmed) {
                status = Booking.STATUS_CONFIRMED;
            } else if (id == R.id.status_done) {
                status = Booking.STATUS_DONE;
            } else if (id == R.id.status_cancelled) {
                status = Booking.STATUS_CANCELLED;
            } else {
                status = Booking.STATUS_NEW;
            }
            repository.updateBookingStatus(booking.id, status, ok -> {
                if (!isAdded() || getView() == null) {
                    return;
                }
                Snackbar.make(requireView(),
                        ok != null && ok ? R.string.status_changed : R.string.error_generic,
                        Snackbar.LENGTH_SHORT).show();
                load();
            });
            return true;
        });
        popup.show();
    }
}
