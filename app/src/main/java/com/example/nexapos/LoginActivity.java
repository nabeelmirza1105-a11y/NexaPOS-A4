package com.example.nexapos;

import android.animation.ObjectAnimator;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.text.TextUtils;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/** Staff login: the first screen of Nexa POS. */
public class LoginActivity extends AppCompatActivity {
    private EditText etUsername;
    private EditText etPassword;
    private CheckBox cbRemember;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_login);
        UiInsets.apply(this);

        // White status bar icons, because this screen is dark.
        WindowInsetsControllerCompat bars =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        bars.setAppearanceLightStatusBars(false);
        bars.setAppearanceLightNavigationBars(false);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        prefs = getSharedPreferences("nexa_login", MODE_PRIVATE);

        // Fill in the remembered username, if there is one.
        String saved = prefs.getString("username", "");
        if (!TextUtils.isEmpty(saved)) {
            etUsername.setText(saved);
            cbRemember.setChecked(true);
        }

        findViewById(R.id.btnLogin).setOnClickListener(v -> login());
        findViewById(R.id.btnClear).setOnClickListener(v -> clear());
        findViewById(R.id.tvContact).setOnClickListener(v -> contactOwner());

        TextView tvShow = findViewById(R.id.tvShow);
        tvShow.setOnClickListener(v -> togglePassword(tvShow));
        if (state == null) animateIn();
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();
        boolean valid = true;

        if (TextUtils.isEmpty(username)) {
            etUsername.setError(getString(R.string.error_username));
            valid = false;
        }
        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password));
            valid = false;
        }
        if (!valid) {
            shake();
            return;
        }

        if (!username.equals("admin") || !password.equals("nexa123")) {
            Toast.makeText(this, R.string.error_login, Toast.LENGTH_SHORT).show();
            etPassword.setText("");
            shake();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        if (cbRemember.isChecked()) {
            editor.putString("username", username);
        } else {
            editor.remove("username");
        }
        editor.apply();

        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        finish(); // Back must not return to the login screen.
    }

    /** The logo pops in and the card slides up. */
    private void animateIn() {
        View logo = findViewById(R.id.ivLogo);
        logo.setScaleX(0f);
        logo.setScaleY(0f);
        logo.animate().scaleX(1f).scaleY(1f).setDuration(600).start();

        View card = findViewById(R.id.card);
        card.setAlpha(0f);
        card.setTranslationY(200f);
        card.animate().alpha(1f).translationY(0f).setStartDelay(200).setDuration(600).start();
    }

    /** Shakes the card when the login fails. */
    private void shake() {
        View card = findViewById(R.id.card);
        card.animate().cancel();
        card.setAlpha(1f);
        card.setTranslationY(0f);
        ObjectAnimator.ofFloat(card, "translationX", 0, 30, -30, 20, -20, 10, -10, 0)
                .setDuration(400).start();
    }

    private void togglePassword(TextView label) {
        boolean hidden = etPassword.getTransformationMethod() != null;
        etPassword.setTransformationMethod(hidden ? null : PasswordTransformationMethod.getInstance());
        etPassword.setSelection(etPassword.length());
        label.setText(hidden ? R.string.login_hide : R.string.login_show);
    }

    private void clear() {
        etUsername.setText("");
        etPassword.setText("");
        etUsername.setError(null);
        etPassword.setError(null);
        cbRemember.setChecked(false);
    }

    private void contactOwner() {
        Intent email = new Intent(Intent.ACTION_SENDTO,
                Uri.parse("mailto:owner@example.com"));
        try {
            startActivity(email);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.error_no_email, Toast.LENGTH_SHORT).show();
        }
    }
}
