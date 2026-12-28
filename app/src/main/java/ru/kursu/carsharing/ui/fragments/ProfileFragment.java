package ru.kursu.carsharing.ui.fragments;

import android.content.Intent;
import android.content.res.Configuration;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.ui.AuthActivity;
import ru.kursu.carsharing.util.SessionManager;

/** Профиль: редактирование данных, переключение темы, выход из аккаунта. */
public class ProfileFragment extends Fragment {

    public ProfileFragment() {
        super(R.layout.fragment_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        Repository repository = Repository.getInstance(requireContext());
        SessionManager session = new SessionManager(requireContext());

        TextView tvLogin = view.findViewById(R.id.tvProfileLogin);
        TextView tvRole = view.findViewById(R.id.tvProfileRole);
        TextInputLayout tilName = view.findViewById(R.id.tilProfileName);
        TextInputLayout tilPhone = view.findViewById(R.id.tilProfilePhone);
        TextInputEditText etName = view.findViewById(R.id.etProfileName);
        TextInputEditText etPhone = view.findViewById(R.id.etProfilePhone);
        Button btnSave = view.findViewById(R.id.btnSaveProfile);
        Button btnLogout = view.findViewById(R.id.btnLogout);
        SwitchMaterial switchTheme = view.findViewById(R.id.switchTheme);

        repository.getUser(session.getUserId(), user -> {
            if (!isAdded() || getView() == null || user == null) {
                return;
            }
            tvLogin.setText(getString(R.string.profile_login_fmt, user.login));
            tvRole.setText(getString(R.string.profile_role_fmt,
                    getString(user.isAdmin() ? R.string.role_admin : R.string.role_client)));
            // Не затираем текст, который восстановила система после поворота экрана
            if (TextUtils.isEmpty(etName.getText())) {
                etName.setText(user.fullName);
            }
            if (TextUtils.isEmpty(etPhone.getText())) {
                etPhone.setText(user.phone);
            }
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText() == null ? "" : etName.getText().toString().trim();
            String phone = etPhone.getText() == null ? "" : etPhone.getText().toString().trim();
            boolean valid = true;
            if (name.isEmpty()) {
                tilName.setError(getString(R.string.error_empty_name));
                valid = false;
            } else {
                tilName.setError(null);
            }
            if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
                tilPhone.setError(getString(R.string.error_phone));
                valid = false;
            } else {
                tilPhone.setError(null);
            }
            if (!valid) {
                return;
            }
            repository.updateProfile(session.getUserId(), name, phone, ok -> {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(requireContext(),
                        ok != null && ok ? R.string.profile_saved : R.string.error_generic,
                        Toast.LENGTH_SHORT).show();
            });
        });

        boolean isDark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        switchTheme.setChecked(isDark);
        switchTheme.setOnCheckedChangeListener((button, checked) -> {
            int mode = checked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            session.setNightMode(mode);
            AppCompatDelegate.setDefaultNightMode(mode);
        });

        btnLogout.setOnClickListener(v -> {
            session.clearSession();
            Intent intent = new Intent(requireContext(), AuthActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }
}
