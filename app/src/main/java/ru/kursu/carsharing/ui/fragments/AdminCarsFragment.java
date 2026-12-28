package ru.kursu.carsharing.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Car;
import ru.kursu.carsharing.ui.EditCarActivity;
import ru.kursu.carsharing.ui.adapters.CarAdapter;

/** Администратор: управление автопарком (добавление, изменение, удаление). */
public class AdminCarsFragment extends Fragment {
    private Repository repository;
    private CarAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;

    public AdminCarsFragment() {
        super(R.layout.fragment_list);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = Repository.getInstance(requireContext());

        RecyclerView rvList = view.findViewById(R.id.rvList);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);
        FloatingActionButton fab = view.findViewById(R.id.fabAdd);

        rvList.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.car_span)));
        adapter = new CarAdapter(car -> openEditor(car.id), new CarAdapter.OnCarAdminAction() {
            @Override
            public void onEdit(Car car) {
                openEditor(car.id);
            }

            @Override
            public void onDelete(Car car) {
                confirmDelete(car);
            }
        });
        rvList.setAdapter(adapter);

        fab.setVisibility(View.VISIBLE);
        fab.setOnClickListener(v -> openEditor(0));
    }

    @Override
    public void onResume() {
        super.onResume();
        load();
    }

    private void openEditor(long carId) {
        Intent intent = new Intent(requireContext(), EditCarActivity.class);
        intent.putExtra(EditCarActivity.EXTRA_CAR_ID, carId);
        startActivity(intent);
    }

    private void load() {
        if (getView() == null) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        repository.getCars(null, null, cars -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            progress.setVisibility(View.GONE);
            List<Car> list = cars == null ? new ArrayList<>() : cars;
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void confirmDelete(Car car) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_car_fmt, car.title()))
                .setPositiveButton(R.string.delete, (dialog, which) ->
                        repository.deleteCar(car.id, ok -> {
                            if (!isAdded() || getView() == null) {
                                return;
                            }
                            Snackbar.make(requireView(),
                                    ok != null && ok ? R.string.car_deleted : R.string.error_generic,
                                    Snackbar.LENGTH_SHORT).show();
                            load();
                        }))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
