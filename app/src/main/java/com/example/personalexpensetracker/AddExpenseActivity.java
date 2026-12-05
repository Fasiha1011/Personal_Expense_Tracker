
package com.example.personalexpensetracker;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.text.InputType;

import java.util.Locale;

public class AddExpenseActivity extends Activity {

    private EditText titleInput;
    private EditText amountInput;
    private Spinner categorySpinner;
    private DatePicker datePicker;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(0xFFF5F7FB);

        scrollView.addView(layout);

        TextView heading = new TextView(this);
        heading.setText("Add New Expense");
        heading.setTextSize(28);
        heading.setTextColor(0xFF243B64);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, 10, 0, 16);
        layout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Enter the details of your spending");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF666666);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 20);
        layout.addView(subtitle);

        titleInput = new EditText(this);
        titleInput.setHint("Expense title (e.g. Lunch)");
        titleInput.setSingleLine(true);
        layout.addView(titleInput);

        amountInput = new EditText(this);
        amountInput.setHint("Amount in Rs.");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL
        );
        amountInput.setSingleLine(true);
        layout.addView(amountInput);

        TextView categoryLabel = new TextView(this);
        categoryLabel.setText("Select Category");
        categoryLabel.setTextSize(16);
        categoryLabel.setTextColor(0xFF243B64);
        categoryLabel.setPadding(0, 16, 0, 8);
        layout.addView(categoryLabel);

        categorySpinner = new Spinner(this);

        String[] categories = {
                "Food", "Transport", "Shopping",
                "Bills", "Education", "Health", "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categorySpinner.setAdapter(adapter);
        layout.addView(categorySpinner);

        TextView dateLabel = new TextView(this);
        dateLabel.setText("Select Date");
        dateLabel.setTextSize(16);
        dateLabel.setTextColor(0xFF243B64);
        dateLabel.setPadding(0, 16, 0, 8);
        layout.addView(dateLabel);

        datePicker = new DatePicker(this);
        datePicker.setCalendarViewShown(false);

        layout.addView(
                datePicker,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
        );

        Button saveButton = new Button(this);
        saveButton.setText("Save Expense");
        layout.addView(saveButton);

        Button backButton = new Button(this);
        backButton.setText("Back to Dashboard");
        layout.addView(backButton);

        saveButton.setOnClickListener(v -> saveExpense());
        backButton.setOnClickListener(v -> finish());

        setContentView(scrollView);
    }

    private void saveExpense() {

        String title = titleInput.getText().toString().trim();
        String amountText = amountInput.getText().toString().trim();

        if (title.isEmpty() || amountText.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please enter title and amount",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            Toast.makeText(
                    this,
                    "Please enter a valid amount",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (Double.isNaN(amount) ||
                Double.isInfinite(amount) || amount <= 0) {
            Toast.makeText(
                    this,
                    "Amount must be greater than zero",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        int year = datePicker.getYear();
        int month = datePicker.getMonth() + 1;
        int day = datePicker.getDayOfMonth();

        String date = String.format(
                Locale.US,
                "%04d-%02d-%02d",
                year, month, day
        );

        String category =
                categorySpinner.getSelectedItem().toString();

        boolean saved = databaseHelper.addExpense(
                title, amount, category, date
        );

        if (saved) {
            Toast.makeText(
                    this,
                    "Expense saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        } else {
            Toast.makeText(
                    this,
                    "Could not save expense",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
