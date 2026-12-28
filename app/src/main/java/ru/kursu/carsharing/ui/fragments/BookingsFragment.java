package ru.kursu.carsharing.ui.fragments;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import ru.kursu.carsharing.R;

/** Мои поездки: две вкладки (активные и история) через ViewPager2 + TabLayout. */
public class BookingsFragment extends Fragment {

    public BookingsFragment() {
        super(R.layout.fragment_bookings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TabLayout tabLayout = view.findViewById(R.id.tabLayout);
        ViewPager2 pager = view.findViewById(R.id.viewPager);

        pager.setAdapter(new FragmentStateAdapter(getChildFragmentManager(),
                getViewLifecycleOwner().getLifecycle()) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return BookingListFragment.newInstance(position == 0);
            }

            @Override
            public int getItemCount() {
                return 2;
            }
        });
        String[] titles = getResources().getStringArray(R.array.booking_tabs);
        new TabLayoutMediator(tabLayout, pager, (tab, position) -> tab.setText(titles[position])).attach();
    }
}
