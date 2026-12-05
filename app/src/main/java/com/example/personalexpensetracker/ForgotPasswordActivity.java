
package com.example.personalexpensetracker;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class ForgotPasswordActivity extends Activity {

    private EditText recoveryEmailInput;
    private Button recoverButton;
    private Button backToLoginButton;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_forgot_password);

        recoveryEmailInput = findViewById(R.id.recoveryEmailInput);
        recoverButton = findViewById(R.id.recoverButton);
        backToLoginButton = findViewById(R.id.backToLoginButton);

        prefs = getSharedPreferences(
                "ExpenseMatePrefs",
                MODE_PRIVATE
        );

        // Recover Password Button
        recoverButton.setOnClickListener(v -> {

            String email = recoveryEmailInput.getText()
                    .toString()
                    .trim();

            if (email.isEmpty()) {

                showMessage("Please enter your email");

                recoveryEmailInput.setError("Email is required");
                recoveryEmailInput.requestFocus();

                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

                showMessage("Enter a valid email address");

                recoveryEmailInput.setError("Invalid email address");
                recoveryEmailInput.requestFocus();

                return;
            }

            String savedEmail = prefs.getString("email", "");

            if (savedEmail.isEmpty()) {

                showMessage("No registered account found");

                return;
            }

            if (email.equalsIgnoreCase(savedEmail)) {

                Intent intent = new Intent(
                        ForgotPasswordActivity.this,
                        ResetPasswordActivity.class
                );

                intent.putExtra("email", email);

                startActivity(intent);

            } else {

                showMessage(
                        "No registered account found for this email"
                );
            }
        });

        // Back to Login Button
        backToLoginButton.setOnClickListener(v -> finish());
    }

    // Display messages
    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
