package ru.kursu.carsharing.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.kursu.carsharing.R;
import ru.kursu.carsharing.data.Repository;
import ru.kursu.carsharing.data.model.User;
import ru.kursu.carsharing.util.SessionManager;

/** Экран авторизации и регистрации. Если сессия сохранена - сразу открывает главный экран. */
public class AuthActivity extends AppCompatActivity {
    private static final String STATE_REGISTER_MODE = "state_register_mode";
    private static final int MIN_PASSWORD_LENGTH = 6;

    private Repository repository;
    private SessionManager session;
    private boolean registerMode;

    private TextInputLayout tilLogin;
    private TextInputLayout tilPassword;
    private TextInputLayout tilFullName;
    private TextInputLayout tilPhone;
    private TextInputEditText etLogin;
    private TextInputEditText etPassword;
    private TextInputEditText etFullName;
    private TextInputEditText etPhone;
    private TextView tvTitle;
    private Button btnSubmit;
    private Button btnToggle;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }
        setContentView(R.layout.activity_auth);
        repository = Repository.getInstance(this);

        tvTitle = findViewById(R.id.tvAuthTitle);
        tilLogin = findViewById(R.id.tilLogin);
        tilPassword = findViewById(R.id.tilPassword);
        tilFullName = findViewById(R.id.tilFullName);
        tilPhone = findViewById(R.id.tilPhone);
        etLogin = findViewById(R.id.etLogin);
        etPassword = findViewById(R.id.etPassword);
        etFullName = findViewById(R.id.etFullName);
        etPhone = findViewById(R.id.etPhone);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnToggle = findViewById(R.id.btnToggle);
        progress = findViewById(R.id.progress);

        if (savedInstanceState != null) {
            registerMode = savedInstanceState.getBoolean(STATE_REGISTER_MODE);
        }
        applyMode();

        btnSubmit.setOnClickListener(v -> submit());
        btnToggle.setOnClickListener(v -> {
            registerMode = !registerMode;
            clearErrors();
            applyMode();
        });
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_REGISTER_MODE, registerMode);
    }

    private void applyMode() {
        int visibility = registerMode ? View.VISIBLE : View.GONE;
        tilFullName.setVisibility(visibility);
        tilPhone.setVisibility(visibility);
        tvTitle.setText(registerMode ? R.string.auth_title_register : R.string.auth_title_login);
        btnSubmit.setText(registerMode ? R.string.action_register : R.string.action_login);
        btnToggle.setText(registerMode ? R.string.auth_switch_to_login : R.string.auth_switch_to_register);
    }

    private void clearErrors() {
        tilLogin.setError(null);
        tilPassword.setError(null);
        tilFullName.setError(null);
        tilPhone.setError(null);
    }

    private String text(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private void submit() {
        String login = text(etLogin);
        // Пароль не обрезаем, чтобы пробелы по краям не менялись
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String fullName = text(etFullName);
        String phone = text(etPhone);

        boolean valid = true;
        if (login.isEmpty()) {
            tilLogin.setError(getString(R.string.error_empty_login));
            valid = false;
        } else {
            tilLogin.setError(null);
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.error_empty_password));
            valid = false;
        } else if (registerMode && password.length() < MIN_PASSWORD_LENGTH) {
            tilPassword.setError(getString(R.string.error_password_short, MIN_PASSWORD_LENGTH));
            valid = false;
        } else {
            tilPassword.setError(null);
        }
        if (registerMode) {
            if (fullName.isEmpty()) {
                tilFullName.setError(getString(R.string.error_empty_name));
                valid = false;
            } else {
                tilFullName.setError(null);
            }
            if (!phone.isEmpty() && !Patterns.PHONE.matcher(phone).matches()) {
                tilPhone.setError(getString(R.string.error_phone));
                valid = false;
            } else {
                tilPhone.setError(null);
            }
        }
        if (!valid) {
            return;
        }

        setLoading(true);
        if (registerMode) {
            repository.register(login, password, fullName, phone, user -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (user == null) {
                    tilLogin.setError(getString(R.string.error_login_taken));
                } else {
                    Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
                    startSession(user);
                }
            });
        } else {
            repository.login(login, password, user -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (user == null) {
                    Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show();
                } else {
                    startSession(user);
                }
            });
        }
    }

    private void setLoading(boolean loading) {
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSubmit.setEnabled(!loading);
    }

    private void startSession(User user) {
        session.saveSession(user);
        openMain();
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
