package com.example.nexapos;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * First screen of Nexa POS. Checks the staff login and then opens the Dashboard.
 */
public class LoginActivity extends AppCompatActivity {

    /** Key used to pass the username to DashboardActivity with putExtra(). */
    public static final String EXTRA_USERNAME = "username";

    // Owner account (fixed for now, as the assignment says).
    private static final String OWNER_USERNAME = "admin";
    private static final String OWNER_PASSWORD = "nexa123";
    private static final int MIN_PASSWORD_LENGTH = 6;

    // SharedPreferences file and keys for "Remember me".
    private static final String PREFS_NAME = "nexa_login_prefs";
    private static final String KEY_USERNAME = "saved_username";
    private static final String KEY_REMEMBER = "remember_me";

    private EditText etUsername;
    private EditText etPassword;
    private CheckBox cbRemember;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        getWindow().setStatusBarColor(getColor(R.color.nexa_forest_dark));

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        cbRemember = findViewById(R.id.cbRemember);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnClear = findViewById(R.id.btnLoginClear);
        TextView tvContactOwner = findViewById(R.id.tvContactOwner);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        loadRememberedUsername();

        btnLogin.setOnClickListener(v -> attemptLogin());
        btnClear.setOnClickListener(v -> clearForm());
        tvContactOwner.setOnClickListener(v -> contactOwner());
    }

    // If "Remember me" was ticked last time, fill the username in again.
    private void loadRememberedUsername() {
        if (prefs.getBoolean(KEY_REMEMBER, false)) {
            etUsername.setText(prefs.getString(KEY_USERNAME, ""));
            cbRemember.setChecked(true);
        }
    }

    private void attemptLogin() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // 1) Validate. Each problem is shown on its own box; both can show together.
        boolean valid = true;
        if (TextUtils.isEmpty(username)) {
            etUsername.setError(getString(R.string.login_error_username_empty));
            valid = false;
        }
        if (password.length() < MIN_PASSWORD_LENGTH) {
            etPassword.setError(getString(R.string.login_error_password_short));
            valid = false;
        }
        if (!valid) return; // stop here

        // 2) Check against the owner account.
        if (username.equals(OWNER_USERNAME) && password.equals(OWNER_PASSWORD)) {
            saveRememberChoice(username);

            // Explicit Intent: we name the target class ourselves.
            Intent intent = new Intent(this, DashboardActivity.class);
            intent.putExtra(EXTRA_USERNAME, username);
            startActivity(intent);
            finish(); // remove the login screen so Back does not return to it
        } else {
            Toast.makeText(this, R.string.login_wrong_credentials, Toast.LENGTH_SHORT).show();
            etPassword.setText(""); // clear only the password box
        }
    }

    // Save the username only when the box is ticked; otherwise forget it.
    private void saveRememberChoice(String username) {
        SharedPreferences.Editor editor = prefs.edit();
        if (cbRemember.isChecked()) {
            editor.putString(KEY_USERNAME, username);
            editor.putBoolean(KEY_REMEMBER, true);
        } else {
            editor.remove(KEY_USERNAME);
            editor.putBoolean(KEY_REMEMBER, false);
        }
        editor.apply();
    }

    // Clear empties both boxes and removes the check mark.
    private void clearForm() {
        etUsername.setText("");
        etPassword.setText("");
        etUsername.setError(null);
        etPassword.setError(null);
        cbRemember.setChecked(false);
        etUsername.requestFocus();
    }

    // Implicit Intent: we only say WHAT we want (send mail) and Android picks the app.
    private void contactOwner() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + getString(R.string.owner_email)));
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.owner_email_subject));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show();
        }
    }
}
