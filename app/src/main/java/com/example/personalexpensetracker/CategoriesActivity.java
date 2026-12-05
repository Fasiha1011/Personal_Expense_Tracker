
package com.example.personalexpensetracker;

import android.app.Activity;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class CategoriesActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private LinearLayout categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFFF5F7FB);

        TextView heading = new TextView(this);
        heading.setText("Expense Categories");
        heading.setTextSize(26);
        heading.setTextColor(0xFF243B64);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setPadding(0, 0, 0, 20);
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("See where your money goes");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF666666);
        subtitle.setPadding(0, 0, 0, 20);
        root.addView(subtitle);

        ScrollView scrollView = new ScrollView(this);

        categoryList = new LinearLayout(this);
        categoryList.setOrientation(LinearLayout.VERTICAL);

        scrollView.addView(categoryList);

        root.addView(scrollView,
                new LinearLayout.LayoutParams(-1, 0, 1));

        Button backButton = new Button(this);
        backButton.setText("Back to Dashboard");
        backButton.setOnClickListener(v -> finish());

        root.addView(backButton);

        setContentView(root);

        loadCategories();
    }

    private void loadCategories() {

        categoryList.removeAllViews();

        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT category, SUM(amount), COUNT(*) " +
                        "FROM expenses GROUP BY category ORDER BY category",
                null
        );

        double grandTotal = 0;

        try {

            if (cursor.moveToFirst()) {

                do {
                    grandTotal += cursor.getDouble(1);
                } while (cursor.moveToNext());

                cursor.moveToFirst();

                TextView totalHeading = new TextView(this);
                totalHeading.setText(
                        String.format(Locale.US,
                                "Total Expenses: Rs. %.2f", grandTotal)
                );
                totalHeading.setTextSize(20);
                totalHeading.setTextColor(0xFF243B64);
                totalHeading.setPadding(0, 10, 0, 20);

                categoryList.addView(totalHeading);

                do {

                    String category = cursor.getString(0);
                    double total = cursor.getDouble(1);
                    int count = cursor.getInt(2);

                    double percentage = 0;

                    if (grandTotal > 0) {
                        percentage = (total / grandTotal) * 100;
                    }

                    // Category Card
                    LinearLayout card = new LinearLayout(this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setPadding(20, 20, 20, 20);
                    card.setBackgroundColor(0xFFFFFFFF);

                    LinearLayout.LayoutParams cardParams =
                            new LinearLayout.LayoutParams(
                                    -1, -2);

                    cardParams.setMargins(0, 0, 0, 16);

                    card.setLayoutParams(cardParams);

                    // Category Name
                    TextView nameText = new TextView(this);
                    nameText.setText(category);
                    nameText.setTextSize(20);
                    nameText.setTextColor(0xFF243B64);
                    nameText.setTypeface(null, 1);

                    card.addView(nameText);

                    // Total Amount
                    TextView amountText = new TextView(this);
                    amountText.setText(
                            String.format(Locale.US,
                                    "Rs. %.2f", total)
                    );
                    amountText.setTextSize(22);
                    amountText.setTextColor(0xFFC0392B);
                    amountText.setPadding(0, 10, 0, 5);

                    card.addView(amountText);

                    // Transaction Count
                    TextView countText = new TextView(this);
                    countText.setText(
                            "Transactions: " + count
                    );
                    countText.setTextSize(15);
                    countText.setTextColor(0xFF666666);

                    card.addView(countText);

                    // Percentage
                    TextView percentageText = new TextView(this);
                    percentageText.setText(
                            String.format(Locale.US,
                                    "%.1f%% of total expenses",
                                    percentage)
                    );
                    percentageText.setTextSize(14);
                    percentageText.setTextColor(0xFF4778C7);
                    percentageText.setPadding(0, 10, 0, 8);

                    card.addView(percentageText);

                    // Progress Bar
                    android.widget.ProgressBar progressBar =
                            new android.widget.ProgressBar(
                                    this,
                                    null,
                                    android.R.attr.progressBarStyleHorizontal
                            );

                    progressBar.setMax(100);
                    progressBar.setProgress(
                            (int) Math.round(percentage)
                    );

                    LinearLayout.LayoutParams progressParams =
                            new LinearLayout.LayoutParams(
                                    -1, 16);

                    card.addView(progressBar, progressParams);

                    categoryList.addView(card);

                } while (cursor.moveToNext());

            } else {

                TextView empty = new TextView(this);
                empty.setText("No expenses saved yet.");
                empty.setTextSize(18);
                empty.setTextColor(0xFF666666);
                empty.setPadding(8, 20, 8, 20);

                categoryList.addView(empty);
            }

        } finally {
            cursor.close();
            db.close();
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
