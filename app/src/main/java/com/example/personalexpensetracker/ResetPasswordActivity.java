
package com.example.personalexpensetracker;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ResetPasswordActivity extends Activity {

    private EditText newPasswordInput;
    private EditText confirmNewPasswordInput;

    private Button resetButton;
    private Button backToLoginButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_reset_password);

        newPasswordInput = findViewById(R.id.newPasswordInput);
        confirmNewPasswordInput = findViewById(R.id.confirmNewPasswordInput);

        resetButton = findViewById(R.id.resetButton);
        backToLoginButton = findViewById(R.id.backToLoginButton);

        resetButton.setOnClickListener(v -> resetPassword());

        backToLoginButton.setOnClickListener(v -> openLogin());
    }

    private void resetPassword() {

        String newPassword =
                newPasswordInput.getText().toString();

        String confirmPassword =
                confirmNewPasswordInput.getText().toString();

        if (newPassword.isEmpty() || confirmPassword.isEmpty()) {

            showMessage("Fill in both password fields");
            return;
        }

        if (newPassword.length() < 6) {

            showMessage("Password must be at least 6 characters");
            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            showMessage("Passwords do not match");
            return;
        }

        String email = getIntent().getStringExtra("email");

        SharedPreferences prefs = getSharedPreferences(
                "ExpenseMatePrefs",
                MODE_PRIVATE
        );

        String savedEmail = prefs.getString("email", "");

        if (email == null ||
                !email.equalsIgnoreCase(savedEmail) ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            showMessage("Please restart password recovery");
            finish();
            return;
        }

        prefs.edit()
                .putString("password", newPassword)
                .apply();

        showMessage("Password reset successfully!");

        openLogin();
    }

    private void openLogin() {

        Intent intent = new Intent(
                ResetPasswordActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
