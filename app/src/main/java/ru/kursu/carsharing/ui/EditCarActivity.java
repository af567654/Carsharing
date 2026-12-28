package ru.kursu.carsharing.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Car;

/** Форма добавления и редактирования автомобиля (CRUD, панель администратора) с валидацией. */
public class EditCarActivity extends AppCompatActivity {
    public static final String EXTRA_CAR_ID = "extra_car_id";

    private static final int MIN_YEAR = 1990;
    private static final int MAX_SEATS = 9;

    private Repository repository;
    private long carId;

    private TextInputLayout tilBrand;
    private TextInputLayout tilModel;
    private TextInputLayout tilYear;
    private TextInputLayout tilPlate;
    private TextInputLayout tilCategory;
    private TextInputLayout tilPrice;
    private TextInputLayout tilSeats;
    private TextInputEditText etBrand;
    private TextInputEditText etModel;
    private TextInputEditText etYear;
    private TextInputEditText etPlate;
    private TextInputEditText etCategory;
    private TextInputEditText etPrice;
    private TextInputEditText etSeats;
    private TextInputEditText etDescription;
    private Spinner spinnerFuel;
    private CheckBox cbAvailable;
    private Button btnSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_car);
        repository = Repository.getInstance(this);
        carId = getIntent().getLongExtra(EXTRA_CAR_ID, 0);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle(carId == 0 ? R.string.add_car : R.string.edit_car);

        tilBrand = findViewById(R.id.tilBrand);
        tilModel = findViewById(R.id.tilModel);
        tilYear = findViewById(R.id.tilYear);
        tilPlate = findViewById(R.id.tilPlate);
        tilCategory = findViewById(R.id.tilCategory);
        tilPrice = findViewById(R.id.tilPrice);
        tilSeats = findViewById(R.id.tilSeats);
        etBrand = findViewById(R.id.etBrand);
        etModel = findViewById(R.id.etModel);
        etYear = findViewById(R.id.etYear);
        etPlate = findViewById(R.id.etPlate);
        etCategory = findViewById(R.id.etCategory);
        etPrice = findViewById(R.id.etPrice);
        etSeats = findViewById(R.id.etSeats);
        etDescription = findViewById(R.id.etDescription);
        spinnerFuel = findViewById(R.id.spinnerFuel);
        cbAvailable = findViewById(R.id.cbAvailable);
        btnSave = findViewById(R.id.btnSaveCar);

        spinnerFuel.setAdapter(ArrayAdapter.createFromResource(this, R.array.fuel_types,
                android.R.layout.simple_spinner_dropdown_item));
        cbAvailable.setChecked(true);

        // При повороте экрана введённые данные восстанавливает система, поэтому грузим только в первый раз
        if (carId != 0 && savedInstanceState == null) {
            repository.getCar(carId, car -> {
                if (isFinishing() || isDestroyed() || car == null) {
                    return;
                }
                fill(car);
            });
        }
        btnSave.setOnClickListener(v -> save());
    }

    private void fill(Car car) {
        etBrand.setText(car.brand);
        etModel.setText(car.model);
        etYear.setText(String.valueOf(car.year));
        etPlate.setText(car.plate);
        etCategory.setText(car.category);
        etPrice.setText(String.valueOf(car.pricePerHour));
        etSeats.setText(String.valueOf(car.seats));
        etDescription.setText(car.description);
        cbAvailable.setChecked(car.available);
        String[] fuels = getResources().getStringArray(R.array.fuel_types);
        for (int i = 0; i < fuels.length; i++) {
            if (fuels[i].equals(car.fuel)) {
                spinnerFuel.setSelection(i);
                break;
            }
        }
    }

    private String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private boolean require(TextInputLayout layout, String value) {
        if (value.isEmpty()) {
            layout.setError(getString(R.string.error_required));
            return false;
        }
        layout.setError(null);
        return true;
    }

    private Integer parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void save() {
        String brand = text(etBrand);
        String model = text(etModel);
        String yearText = text(etYear);
        String plate = text(etPlate).toUpperCase(Locale.getDefault());
        String category = text(etCategory);
        String priceText = text(etPrice);
        String seatsText = text(etSeats);

        // &= вычисляет обе части, поэтому ошибки подсвечиваются у всех пустых полей сразу
        boolean valid = true;
        valid &= require(tilBrand, brand);
        valid &= require(tilModel, model);
        valid &= require(tilPlate, plate);
        valid &= require(tilCategory, category);

        int maxYear = Calendar.getInstance().get(Calendar.YEAR) + 1;
        Integer year = parseInt(yearText);
        if (year == null || year < MIN_YEAR || year > maxYear) {
            tilYear.setError(getString(R.string.error_year, MIN_YEAR, maxYear));
            valid = false;
        } else {
            tilYear.setError(null);
        }
        Integer price = parseInt(priceText);
        if (price == null || price <= 0) {
            tilPrice.setError(getString(R.string.error_price));
            valid = false;
        } else {
            tilPrice.setError(null);
        }
        Integer seats = parseInt(seatsText);
        if (seats == null || seats < 1 || seats > MAX_SEATS) {
            tilSeats.setError(getString(R.string.error_seats, MAX_SEATS));
            valid = false;
        } else {
            tilSeats.setError(null);
        }
        if (!valid) {
            return;
        }

        Car car = new Car();
        car.id = carId;
        car.brand = brand;
        car.model = model;
        car.year = year;
        car.plate = plate;
        car.category = category;
        car.pricePerHour = price;
        car.seats = seats;
        car.fuel = (String) spinnerFuel.getSelectedItem();
        car.description = text(etDescription);
        car.available = cbAvailable.isChecked();

        btnSave.setEnabled(false);
        repository.saveCar(car, id -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            btnSave.setEnabled(true);
            if (id == null) {
                Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            } else if (id == -1) {
                tilPlate.setError(getString(R.string.error_plate_taken));
            } else {
                Toast.makeText(this, R.string.car_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
