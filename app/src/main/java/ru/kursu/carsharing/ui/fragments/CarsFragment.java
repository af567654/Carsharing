package ru.kursu.carsharing.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Car;
import ru.kursu.carsharing.ui.CarDetailActivity;
import ru.kursu.carsharing.ui.adapters.CarAdapter;

/** Каталог автомобилей: поиск в реальном времени (SearchView) и фильтр по категории (Spinner). */
public class CarsFragment extends Fragment {
    private static final String STATE_QUERY = "state_query";
    private static final String STATE_CATEGORY = "state_category";

    private Repository repository;
    private CarAdapter adapter;
    private TextView tvEmpty;
    private ProgressBar progress;
    private Spinner spinnerCategory;
    private ArrayAdapter<String> categoryAdapter;
    private final List<String> categories = new ArrayList<>();
    private boolean categoriesLoaded;
    private String query = "";
    private String category;

    public CarsFragment() {
        super(R.layout.fragment_cars);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        repository = Repository.getInstance(requireContext());
        if (savedInstanceState != null) {
            query = savedInstanceState.getString(STATE_QUERY, "");
            category = savedInstanceState.getString(STATE_CATEGORY);
        }

        SearchView searchView = view.findViewById(R.id.searchView);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
        RecyclerView rvCars = view.findViewById(R.id.rvCars);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        progress = view.findViewById(R.id.progress);

        // Количество колонок зависит от ориентации (integers.xml / values-land)
        rvCars.setLayoutManager(new GridLayoutManager(requireContext(),
                getResources().getInteger(R.integer.car_span)));
        adapter = new CarAdapter(car -> {
            Intent intent = new Intent(requireContext(), CarDetailActivity.class);
            intent.putExtra(CarDetailActivity.EXTRA_CAR_ID, car.id);
            startActivity(intent);
        }, null);
        rvCars.setAdapter(adapter);

        searchView.setQuery(query, false);
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                query = text;
                load();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                query = text;
                load();
                return true;
            }
        });

        categories.add(getString(R.string.all_categories));
        categoryAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(categoryAdapter);
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!categoriesLoaded) {
                    return;
                }
                String selected = position == 0 ? null : categories.get(position);
                if (!Objects.equals(selected, category)) {
                    category = selected;
                    load();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        repository.getCategories(list -> {
            if (!isAdded() || getView() == null || list == null) {
                return;
            }
            categories.clear();
            categories.add(getString(R.string.all_categories));
            categories.addAll(list);
            categoryAdapter.notifyDataSetChanged();
            int index = category == null ? 0 : categories.indexOf(category);
            if (index < 0) {
                index = 0;
                category = null;
            }
            categoriesLoaded = true;
            spinnerCategory.setSelection(index);
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Обновляем список при возврате (например, после нового отзыва меняется рейтинг)
        load();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_QUERY, query);
        outState.putString(STATE_CATEGORY, category);
    }

    private void load() {
        if (repository == null || getView() == null) {
            return;
        }
        progress.setVisibility(View.VISIBLE);
        repository.getCars(query, category, cars -> {
            if (!isAdded() || getView() == null) {
                return;
            }
            progress.setVisibility(View.GONE);
            List<Car> list = cars == null ? new ArrayList<>() : cars;
            adapter.submit(list);
            tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
