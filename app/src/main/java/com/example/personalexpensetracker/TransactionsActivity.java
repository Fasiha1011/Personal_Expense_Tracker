
package com.example.personalexpensetracker;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class TransactionsActivity extends Activity {

    private DatabaseHelper databaseHelper;
    private ArrayList<Expense> expenseList;
    private ExpenseAdapter adapter;

    private TextView totalText;
    private TextView countText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        expenseList = new ArrayList<>();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFFF5F7FB);

        TextView heading = new TextView(this);
        heading.setText("Transaction History");
        heading.setTextSize(26);
        heading.setTextColor(0xFF243B64);
        heading.setPadding(0, 0, 0, 10);
        root.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage your expenses");
        subtitle.setTextSize(15);
        subtitle.setTextColor(0xFF666666);
        subtitle.setPadding(0, 0, 0, 16);
        root.addView(subtitle);

        ListView listView = new ListView(this);

        adapter = new ExpenseAdapter(
                this,
                expenseList,
                this::loadExpenses
        );

        listView.setAdapter(adapter);

        // REGISTER REAL ANDROID CONTEXT MENU
        registerForContextMenu(listView);

        root.addView(listView,
                new LinearLayout.LayoutParams(-1, 0, 1));

        totalText = new TextView(this);
        totalText.setTextSize(20);
        totalText.setTextColor(0xFFC0392B);
        totalText.setPadding(8, 12, 8, 8);
        root.addView(totalText);

        countText = new TextView(this);
        countText.setTextSize(16);
        countText.setTextColor(0xFF555555);
        countText.setPadding(8, 4, 8, 12);
        root.addView(countText);

        Button backButton = new Button(this);
        backButton.setText("Back to Dashboard");
        backButton.setOnClickListener(v -> finish());
        root.addView(backButton);

        setContentView(root);

        loadExpenses();
    }

    // CREATE CONTEXT MENU

    @Override
    public void onCreateContextMenu(
            ContextMenu menu,
            View view,
            ContextMenu.ContextMenuInfo menuInfo) {

        super.onCreateContextMenu(menu, view, menuInfo);

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) menuInfo;

        Expense expense = expenseList.get(info.position);

        menu.setHeaderTitle(expense.getTitle());

        menu.add(0, 1, 0, "Edit Expense");
        menu.add(0, 2, 1, "Delete Expense");
    }

    // HANDLE CONTEXT MENU SELECTION

    @Override
    public boolean onContextItemSelected(MenuItem item) {

        if (item.getItemId() == 1 || item.getItemId() == 2) {

            AdapterView.AdapterContextMenuInfo info =
                    (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();

            if (info == null || info.position < 0 ||
                    info.position >= expenseList.size()) {
                return true;
            }

            Expense selectedExpense = expenseList.get(info.position);

            if (item.getItemId() == 1) {
                adapter.editSelectedExpense(selectedExpense);
                return true;
            }

            if (item.getItemId() == 2) {
                adapter.deleteSelectedExpense(selectedExpense);
                return true;
            }
        }

        return super.onContextItemSelected(item);
    }

    // LOAD EXPENSES

    private void loadExpenses() {

        expenseList.clear();

        Cursor cursor = databaseHelper.getAllExpenses();

        double total = 0;
        int count = 0;

        try {
            if (cursor.moveToFirst()) {

                do {
                    int id = cursor.getInt(0);
                    String title = cursor.getString(1);
                    double amount = cursor.getDouble(2);
                    String category = cursor.getString(3);
                    String date = cursor.getString(4);

                    Expense expense = new Expense(
                            id, title, amount, category, date
                    );

                    expenseList.add(expense);

                    total += amount;
                    count++;

                } while (cursor.moveToNext());

                totalText.setText(
                        String.format(Locale.US,
                                "Total Expenses: Rs. %.2f", total)
                );

                countText.setText(
                        "Total Transactions: " + count
                );

            } else {
                totalText.setText("Total Expenses: Rs. 0.00");
                countText.setText("No transactions available.");
            }

        } finally {
            cursor.close();
        }

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && adapter != null) {
            loadExpenses();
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
