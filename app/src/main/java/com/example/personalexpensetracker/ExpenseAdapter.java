
package com.example.personalexpensetracker;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;

public class ExpenseAdapter extends ArrayAdapter<Expense> {

    private final Context context;
    private final ArrayList<Expense> expenses;
    private final DatabaseHelper databaseHelper;
    private final Runnable onDataChanged;

    public ExpenseAdapter(Context context,
                          ArrayList<Expense> expenses,
                          Runnable onDataChanged) {

        super(context, 0, expenses);

        this.context = context;
        this.expenses = expenses;
        this.onDataChanged = onDataChanged;
        this.databaseHelper = new DatabaseHelper(context);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = convertView;

        if (view == null) {
            view = LayoutInflater.from(context)
                    .inflate(R.layout.item_expense, parent, false);
        }

        Expense expense = expenses.get(position);

        TextView title = view.findViewById(R.id.expenseTitle);
        TextView amount = view.findViewById(R.id.expenseAmount);
        TextView category = view.findViewById(R.id.expenseCategory);
        TextView date = view.findViewById(R.id.expenseDate);

        Button editButton = view.findViewById(R.id.editExpense);
        Button deleteButton = view.findViewById(R.id.deleteExpense);

        title.setText(expense.getTitle());
        amount.setText("Rs. " + expense.getAmount());
        category.setText("Category: " + expense.getCategory());
        date.setText("Date: " + expense.getDate());

        // EDIT BUTTON
        editButton.setOnClickListener(v -> showEditDialog(expense));

        // DELETE BUTTON
        deleteButton.setOnClickListener(v -> showDeleteDialog(expense));

        // POPUP MENU
        view.setOnClickListener(v -> showPopupMenu(v, expense));

        // Do not add a long-click listener here.
        // The Activity will handle the real Android Context Menu.

        return view;
    }

    // POPUP MENU

    private void showPopupMenu(View view, Expense expense) {

        PopupMenu popupMenu = new PopupMenu(context, view);

        popupMenu.getMenu().add("Edit Expense");
        popupMenu.getMenu().add("Delete Expense");

        popupMenu.setOnMenuItemClickListener(item -> {

            if (item.getTitle().equals("Edit Expense")) {
                showEditDialog(expense);
                return true;
            }

            if (item.getTitle().equals("Delete Expense")) {
                showDeleteDialog(expense);
                return true;
            }

            return false;
        });

        popupMenu.show();
    }

    // PUBLIC METHODS FOR CONTEXT MENU

    public void editSelectedExpense(Expense expense) {
        showEditDialog(expense);
    }

    public void deleteSelectedExpense(Expense expense) {
        showDeleteDialog(expense);
    }

    // EDIT EXPENSE

    private void showEditDialog(Expense expense) {

        EditText titleInput = new EditText(context);
        titleInput.setHint("Expense title");
        titleInput.setText(expense.getTitle());

        EditText amountInput = new EditText(context);
        amountInput.setHint("Amount");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL);
        amountInput.setText(String.valueOf(expense.getAmount()));

        EditText categoryInput = new EditText(context);
        categoryInput.setHint("Category");
        categoryInput.setText(expense.getCategory());

        EditText dateInput = new EditText(context);
        dateInput.setHint("Date");
        dateInput.setText(expense.getDate());

        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        layout.addView(titleInput);
        layout.addView(amountInput);
        layout.addView(categoryInput);
        layout.addView(dateInput);

        new AlertDialog.Builder(context)
                .setTitle("Edit Expense")
                .setView(layout)
                .setPositiveButton("Update", (dialog, which) -> {

                    String title = titleInput.getText().toString().trim();
                    String amountText = amountInput.getText().toString().trim();
                    String category = categoryInput.getText().toString().trim();
                    String date = dateInput.getText().toString().trim();

                    if (title.isEmpty() || amountText.isEmpty()
                            || category.isEmpty() || date.isEmpty()) {

                        Toast.makeText(context,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double amount = Double.parseDouble(amountText);

                        if (Double.isNaN(amount) ||
                                Double.isInfinite(amount) ||
                                amount <= 0) {

                            Toast.makeText(context,
                                    "Enter a valid amount",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean updated = databaseHelper.updateExpense(
                                expense.getId(),
                                title,
                                amount,
                                category,
                                date
                        );

                        if (updated) {
                            Toast.makeText(context,
                                    "Expense updated",
                                    Toast.LENGTH_SHORT).show();

                            onDataChanged.run();
                        } else {
                            Toast.makeText(context,
                                    "Update failed",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {
                        Toast.makeText(context,
                                "Enter a valid amount",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // DELETE EXPENSE

    private void showDeleteDialog(Expense expense) {

        new AlertDialog.Builder(context)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete "
                        + expense.getTitle() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted =
                            databaseHelper.deleteExpense(expense.getId());

                    if (deleted) {
                        Toast.makeText(context,
                                "Expense deleted",
                                Toast.LENGTH_SHORT).show();

                        onDataChanged.run();
                    } else {
                        Toast.makeText(context,
                                "Delete failed",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
