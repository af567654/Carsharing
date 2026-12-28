package ru.kursu.carsharing.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.Car;
import ru.kursu.carsharing.ui.adapters.ReviewAdapter;
import ru.kursu.carsharing.util.SessionManager;

/** Экран деталей автомобиля: характеристики, отзывы, переход к бронированию. */
public class CarDetailActivity extends AppCompatActivity {
    public static final String EXTRA_CAR_ID = "extra_car_id";

    private Repository repository;
    private SessionManager session;
    private long carId;
    private AlertDialog reviewDialog;

    private MaterialToolbar toolbar;
    private TextView tvTitle;
    private TextView tvPlate;
    private TextView tvSpecs;
    private TextView tvDescription;
    private TextView tvPrice;
    private TextView tvRating;
    private TextView tvNoReviews;
    private Button btnBook;
    private ReviewAdapter reviewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car_detail);
        carId = getIntent().getLongExtra(EXTRA_CAR_ID, -1);
        if (carId == -1) {
            finish();
            return;
        }
        repository = Repository.getInstance(this);
        session = new SessionManager(this);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        tvTitle = findViewById(R.id.tvDetailTitle);
        tvPlate = findViewById(R.id.tvDetailPlate);
        tvSpecs = findViewById(R.id.tvDetailSpecs);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvPrice = findViewById(R.id.tvDetailPrice);
        tvRating = findViewById(R.id.tvDetailRating);
        tvNoReviews = findViewById(R.id.tvNoReviews);
        btnBook = findViewById(R.id.btnBook);
        Button btnAddReview = findViewById(R.id.btnAddReview);

        RecyclerView rvReviews = findViewById(R.id.rvReviews);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        reviewAdapter = new ReviewAdapter();
        rvReviews.setAdapter(reviewAdapter);

        btnBook.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra(BookingActivity.EXTRA_CAR_ID, carId);
            startActivity(intent);
        });
        btnAddReview.setOnClickListener(v -> showReviewDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (carId != -1) {
            loadData();
        }
    }

    @Override
    protected void onDestroy() {
        if (reviewDialog != null) {
            reviewDialog.dismiss();
        }
        super.onDestroy();
    }

    private void loadData() {
        repository.getCar(carId, car -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (car == null) {
                finish();
                return;
            }
            bind(car);
        });
        repository.getReviews(carId, reviews -> {
            if (isFinishing() || isDestroyed() || reviews == null) {
                return;
            }
            reviewAdapter.submit(reviews);
            tvNoReviews.setVisibility(reviews.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }

    private void bind(Car car) {
        toolbar.setTitle(car.title());
        tvTitle.setText(car.title());
        tvPlate.setText(getString(R.string.car_plate_fmt, car.plate));
        tvSpecs.setText(getString(R.string.car_info_fmt, car.category, car.year, car.seats, car.fuel));
        tvDescription.setText(car.description);
        tvPrice.setText(getString(R.string.price_per_hour_fmt, car.pricePerHour));
        if (car.reviewsCount == 0) {
            tvRating.setText(R.string.no_rating);
        } else {
            tvRating.setText(getString(R.string.rating_fmt, car.avgRating, car.reviewsCount));
        }
        btnBook.setEnabled(car.available);
        btnBook.setText(car.available ? R.string.action_book : R.string.car_unavailable);
    }

    private void showReviewDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_review, null);
        RatingBar ratingBar = view.findViewById(R.id.ratingBar);
        TextInputLayout tilComment = view.findViewById(R.id.tilComment);
        TextInputEditText etComment = view.findViewById(R.id.etComment);

        reviewDialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.add_review)
                .setView(view)
                .setPositiveButton(R.string.save, null)
                .setNegativeButton(R.string.cancel, null)
                .create();
        // Кнопка переопределяется, чтобы диалог не закрывался при ошибке валидации
        reviewDialog.setOnShowListener(d ->
                reviewDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String comment = etComment.getText() == null ? "" : etComment.getText().toString().trim();
                    int rating = Math.round(ratingBar.getRating());
                    if (rating < 1) {
                        Toast.makeText(this, R.string.error_rating, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (comment.isEmpty()) {
                        tilComment.setError(getString(R.string.error_required));
                        return;
                    }
                    repository.addReview(session.getUserId(), carId, rating, comment, ok -> {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (ok != null && ok) {
                            Toast.makeText(this, R.string.review_added, Toast.LENGTH_SHORT).show();
                            loadData();
                        } else {
                            Toast.makeText(this, R.string.error_generic, Toast.LENGTH_SHORT).show();
                        }
                    });
                    reviewDialog.dismiss();
                }));
        reviewDialog.show();
    }
}
