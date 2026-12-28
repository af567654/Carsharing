package ru.kursu.carsharing.ui;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.ui.fragments.AdminBookingsFragment;
import ru.kursu.carsharing.ui.fragments.AdminCarsFragment;
import ru.kursu.carsharing.ui.fragments.AdminServicesFragment;
import ru.kursu.carsharing.util.SessionManager;

/** Панель администратора: ViewPager2 + TabLayout (автомобили, брони, услуги). */
public class AdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!new SessionManager(this).isAdmin()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 pager = findViewById(R.id.viewPager);

        pager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                if (position == 1) {
                    return new AdminBookingsFragment();
                } else if (position == 2) {
                    return new AdminServicesFragment();
                }
                return new AdminCarsFragment();
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        });
        String[] titles = getResources().getStringArray(R.array.admin_tabs);
        new TabLayoutMediator(tabLayout, pager, (tab, position) -> tab.setText(titles[position])).attach();
    }
}
