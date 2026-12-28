package ru.kursu.carsharing.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.ui.fragments.BookingsFragment;
import ru.kursu.carsharing.ui.fragments.CarsFragment;
import ru.kursu.carsharing.ui.fragments.ProfileFragment;
import ru.kursu.carsharing.util.SessionManager;

/** Главный экран: BottomNavigationView + фрагменты (автомобили, поездки, профиль). */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SessionManager session = new SessionManager(this);
        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        BottomNavigationView nav = findViewById(R.id.bottomNav);
        // Пункт «Админ» виден только администратору
        nav.getMenu().findItem(R.id.nav_admin).setVisible(session.isAdmin());

        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_admin) {
                startActivity(new Intent(this, AdminActivity.class));
                return false;
            }
            Fragment fragment;
            if (id == R.id.nav_bookings) {
                fragment = new BookingsFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                fragment = new CarsFragment();
            }
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, fragment)
                    .commit();
            toolbar.setTitle(item.getTitle());
            return true;
        });
        nav.setOnItemReselectedListener(item -> {
            // Повторное нажатие на тот же пункт ничего не делает
        });

        if (savedInstanceState == null) {
            nav.setSelectedItemId(R.id.nav_cars);
        } else {
            // После поворота экрана FragmentManager сам восстановит фрагмент
            toolbar.setTitle(nav.getMenu().findItem(nav.getSelectedItemId()).getTitle());
        }
    }
}
