package ru.kursu.carsharing.ui.fragments;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Booking;
import ru.kursu.carsharing.ui.adapters.BookingAdapter;
import ru.kursu.carsharing.util.SessionManager;

/** Список броней текущего пользователя (активные или история). Активную бронь можно отменить. */
public class BookingListFragment extends Fragment {
    private static final String ARG_ACTIVE = "arg_active";

    private Repository repository;
    private SessionManager session;
    private BookingAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;
    private boolean activeOnly;

    public static BookingListFragment newInstance(boolean activeOnly) {
        BookingListFragment fragment = new BookingListFragment();
        Bundle args = new Bundle();
        args.putBoolean(ARG_ACTIVE, activeOnly);
        fragment.setArguments(args);
        return fragment;
    }

    public BookingListFragment() {
        super(R.layout.fragment_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = Repository.getInstance(requireContext());
        session = new SessionManager(requireContext());
        activeOnly = requireArguments().getBoolean(ARG_ACTIVE, true);

        RecyclerView rvList = view.findViewById(R.id.rvList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);

        rvList.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookingAdapter(false, (booking, anchor) -> confirmCancel(booking));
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
        repository.getUserBookings(session.getUserId(), activeOnly, bookings -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            progress.setVisibility(View.GONE);
            List<Booking> list = bookings == null ? new ArrayList<>() : bookings;
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void confirmCancel(Booking booking) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.cancel_booking)
                .setMessage(getString(R.string.confirm_cancel_fmt, booking.carTitle))
                .setPositiveButton(R.string.yes, (dialog, which) ->
                        repository.updateBookingStatus(booking.id, Booking.STATUS_CANCELLED, ok -> {
                            if (!isAdded() || getView() == null) {
                                return;
                            }
                            Snackbar.make(requireView(),
                                    ok != null && ok ? R.string.booking_cancelled : R.string.error_generic,
                                    Snackbar.LENGTH_SHORT).show();
                            load();
                        }))
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
