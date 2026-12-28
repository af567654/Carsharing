package ru.kursu.carsharing.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Car;
import ru.kursu.carsharing.data.model.ExtraService;
import ru.kursu.carsharing.util.PriceCalculator;
import ru.kursu.carsharing.util.SessionManager;

/**
 * Бронирование: выбор даты (DatePickerDialog), времени (TimePickerDialog),
 * длительности (SeekBar) и доп. услуг (CheckBox) с расчётом стоимости в реальном времени.
 */
public class BookingActivity extends AppCompatActivity {
    public static final String EXTRA_CAR_ID = "extra_car_id";

    private static final String STATE_YEAR = "state_year";
    private static final String STATE_MONTH = "state_month";
    private static final String STATE_DAY = "state_day";
    private static final String STATE_HOUR = "state_hour";
    private static final String STATE_MINUTE = "state_minute";
    private static final String STATE_HOURS = "state_hours";
    private static final String STATE_SERVICES = "state_services";
    private static final int MAX_HOURS = 72;

    private Repository repository;
    private SessionManager session;
    private Car car;
    private final List<ExtraService> services = new ArrayList<>();
    private final Set<Long> selectedServiceIds = new HashSet<>();

    private int year;
    private int month;
    private int day;
    private int hour;
    private int minute;
    private int rentHours = 2;

    private TextView tvCarTitle;
    private TextView tvCarPrice;
    private TextView tvHoursLabel;
    private TextView tvBreakdown;
    private TextView tvTotal;
    private Button btnDate;
    private Button btnTime;
    private Button btnConfirm;
    private SeekBar seekHours;
    private LinearLayout layoutServices;
    private DatePickerDialog datePickerDialog;
    private TimePickerDialog timePickerDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);
        long carId = getIntent().getLongExtra(EXTRA_CAR_ID, -1);
        if (carId == -1) {
            finish();
            return;
        }
        repository = Repository.getInstance(this);
        session = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvCarTitle = findViewById(R.id.tvBookCarTitle);
        tvCarPrice = findViewById(R.id.tvBookCarPrice);
        tvHoursLabel = findViewById(R.id.tvHoursLabel);
        tvBreakdown = findViewById(R.id.tvBreakdown);
        tvTotal = findViewById(R.id.tvTotal);
        btnDate = findViewById(R.id.btnDate);
        btnTime = findViewById(R.id.btnTime);
        btnConfirm = findViewById(R.id.btnConfirm);
        seekHours = findViewById(R.id.seekHours);
        layoutServices = findViewById(R.id.layoutServices);

        // По умолчанию: ближайший час сегодня
        Calendar now = Calendar.getInstance();
        now.add(Calendar.HOUR_OF_DAY, 1);
        year = now.get(Calendar.YEAR);
        month = now.get(Calendar.MONTH);
        day = now.get(Calendar.DAY_OF_MONTH);
        hour = now.get(Calendar.HOUR_OF_DAY);
        minute = 0;

        if (savedInstanceState != null) {
            year = savedInstanceState.getInt(STATE_YEAR, year);
            month = savedInstanceState.getInt(STATE_MONTH, month);
            day = savedInstanceState.getInt(STATE_DAY, day);
            hour = savedInstanceState.getInt(STATE_HOUR, hour);
            minute = savedInstanceState.getInt(STATE_MINUTE, minute);
            rentHours = savedInstanceState.getInt(STATE_HOURS, rentHours);
            long[] ids = savedInstanceState.getLongArray(STATE_SERVICES);
            if (ids != null) {
                for (long id : ids) {
                    selectedServiceIds.add(id);
                }
            }
        }

        seekHours.setMax(MAX_HOURS - 1);
        seekHours.setProgress(rentHours - 1);
        seekHours.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rentHours = progress + 1;
                updateTotals();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnDate.setOnClickListener(v -> showDatePicker());
        btnTime.setOnClickListener(v -> showTimePicker());
        btnConfirm.setEnabled(false);
        btnConfirm.setOnClickListener(v -> confirm());

        updateDateTimeButtons();
        updateTotals();

        repository.getCar(carId, result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (result == null) {
                finish();
                return;
            }
            car = result;
            tvCarTitle.setText(car.title());
            tvCarPrice.setText(getString(R.string.price_per_hour_fmt, car.pricePerHour));
            btnConfirm.setEnabled(car.available);
            if (!car.available) {
                Toast.makeText(this, R.string.car_unavailable, Toast.LENGTH_SHORT).show();
            }
            updateTotals();
        });
        repository.getServices(list -> {
            if (isFinishing() || isDestroyed() || list == null) {
                return;
            }
            services.clear();
            services.addAll(list);
            buildServiceCheckboxes();
            updateTotals();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_YEAR, year);
        outState.putInt(STATE_MONTH, month);
        outState.putInt(STATE_DAY, day);
        outState.putInt(STATE_HOUR, hour);
        outState.putInt(STATE_MINUTE, minute);
        outState.putInt(STATE_HOURS, rentHours);
        long[] ids = new long[selectedServiceIds.size()];
        int i = 0;
        for (Long id : selectedServiceIds) {
            ids[i++] = id;
        }
        outState.putLongArray(STATE_SERVICES, ids);
    }

    @Override
    protected void onDestroy() {
        if (datePickerDialog != null) {
            datePickerDialog.dismiss();
        }
        if (timePickerDialog != null) {
            timePickerDialog.dismiss();
        }
        super.onDestroy();
    }

    private void buildServiceCheckboxes() {
        layoutServices.removeAllViews();
        for (ExtraService s : services) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(getString(R.string.service_checkbox_fmt, s.name, s.price));
            checkBox.setChecked(selectedServiceIds.contains(s.id));
            checkBox.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    selectedServiceIds.add(s.id);
                } else {
                    selectedServiceIds.remove(s.id);
                }
                updateTotals();
            });
            layoutServices.addView(checkBox);
        }
    }

    private void showDatePicker() {
        datePickerDialog = new DatePickerDialog(this, (view, y, m, d) -> {
            year = y;
            month = m;
            day = d;
            updateDateTimeButtons();
        }, year, month, day);
        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        timePickerDialog = new TimePickerDialog(this, (view, h, m) -> {
            hour = h;
            minute = m;
            updateDateTimeButtons();
        }, hour, minute, true);
        timePickerDialog.show();
    }

    private void updateDateTimeButtons() {
        btnDate.setText(String.format(Locale.getDefault(), "%02d.%02d.%04d", day, month + 1, year));
        btnTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
    }

    private int selectedServicesSum() {
        int sum = 0;
        for (ExtraService s : services) {
            if (selectedServiceIds.contains(s.id)) {
                sum += s.price;
            }
        }
        return sum;
    }

    /** Пересчитывает стоимость при любом изменении параметров. */
    private void updateTotals() {
        tvHoursLabel.setText(getString(R.string.booking_hours_fmt, rentHours));
        int price = car == null ? 0 : car.pricePerHour;
        int base = PriceCalculator.base(price, rentHours);
        int discount = PriceCalculator.discount(price, rentHours);
        int servicesSum = selectedServicesSum();
        int total = PriceCalculator.total(price, rentHours, servicesSum);
        tvBreakdown.setText(getString(R.string.booking_breakdown_fmt, base, discount, servicesSum));
        tvTotal.setText(getString(R.string.booking_total_fmt, total));
    }

    private void confirm() {
        if (car == null) {
            return;
        }
        Calendar start = Calendar.getInstance();
        start.set(year, month, day, hour, minute, 0);
        start.set(Calendar.MILLISECOND, 0);
        long startTs = start.getTimeInMillis();
        if (startTs < System.currentTimeMillis()) {
            Toast.makeText(this, R.string.error_past_time, Toast.LENGTH_SHORT).show();
            return;
        }
        int total = PriceCalculator.total(car.pricePerHour, rentHours, selectedServicesSum());
        List<Long> ids = new ArrayList<>(selectedServiceIds);

        btnConfirm.setEnabled(false);
        repository.createBooking(session.getUserId(), car.id, startTs, rentHours, total, ids, result -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            btnConfirm.setEnabled(true);
            if (result == null || result == Repository.BOOKING_ERROR) {
                Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
            } else if (result == Repository.BOOKING_BUSY) {
                Toast.makeText(this, R.string.error_car_busy, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, R.string.booking_created, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
