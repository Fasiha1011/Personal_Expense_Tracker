
package com.example.personalexpensetracker;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {

    private TextView balanceText;
    private TextView startingBalanceText;
    private TextView totalExpensesText;

    private LinearLayout addExpenseCard;
    private LinearLayout transactionsCard;
    private LinearLayout categoriesCard;
    private LinearLayout profileCard;

    private Button setBalanceButton;
    private Button logoutButton;

    private DatabaseHelper db;
    private LinearLayout drawerPanel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new DatabaseHelper(this);

        balanceText = findViewById(R.id.balanceText);
        startingBalanceText = findViewById(R.id.startingBalanceText);
        totalExpensesText = findViewById(R.id.totalExpensesText);

        addExpenseCard = findViewById(R.id.addExpenseCard);
        transactionsCard = findViewById(R.id.transactionsCard);
        categoriesCard = findViewById(R.id.categoriesCard);
        profileCard = findViewById(R.id.profileCard);

        setBalanceButton = findViewById(R.id.setBalanceButton);
        logoutButton = findViewById(R.id.logoutButton);

        addExpenseCard.setOnClickListener(v ->
                startActivity(new Intent(this, AddExpenseActivity.class)));

        transactionsCard.setOnClickListener(v ->
                startActivity(new Intent(this, TransactionsActivity.class)));

        categoriesCard.setOnClickListener(v ->
                startActivity(new Intent(this, CategoriesActivity.class)));

        profileCard.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        setBalanceButton.setOnClickListener(v -> showBalanceDialog());

        logoutButton.setOnClickListener(v -> logout());

        addNavigation();

        updateBalance();
    }

    // TAB NAVIGATION AND SIDE DRAWER

    private void addNavigation() {

        ViewGroup activityRoot = findViewById(android.R.id.content);
        View oldLayout = activityRoot.getChildAt(0);

        activityRoot.removeView(oldLayout);

        FrameLayout mainFrame = new FrameLayout(this);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);

        // Top toolbar
        LinearLayout toolbar = new LinearLayout(this);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        toolbar.setPadding(dp(12), dp(8), dp(12), dp(8));
        toolbar.setBackgroundColor(0xFF243B64);

        Button menuButton = new Button(this);
        menuButton.setText("☰");
        menuButton.setTextSize(22);
        menuButton.setTextColor(0xFFFFFFFF);
        menuButton.setBackgroundColor(0xFF243B64);

        TextView appTitle = new TextView(this);
        appTitle.setText("Expense Mate");
        appTitle.setTextSize(20);
        appTitle.setTextColor(0xFFFFFFFF);
        appTitle.setPadding(dp(12), 0, 0, 0);

        toolbar.addView(menuButton);
        toolbar.addView(appTitle);

        // Tabs
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setGravity(Gravity.CENTER);
        tabs.setBackgroundColor(0xFFE8EDF5);

        addTab(tabs, "Dashboard", () -> {
            Toast.makeText(this, "Dashboard selected",
                    Toast.LENGTH_SHORT).show();
        });

        addTab(tabs, "Transactions", () ->
                startActivity(new Intent(this, TransactionsActivity.class)));

        addTab(tabs, "Categories", () ->
                startActivity(new Intent(this, CategoriesActivity.class)));

        // Existing dashboard layout
        mainLayout.addView(toolbar);

        mainLayout.addView(tabs,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        mainLayout.addView(oldLayout,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        mainFrame.addView(mainLayout);

        // Drawer background
        View scrim = new View(this);
        scrim.setBackgroundColor(0x66000000);
        scrim.setVisibility(View.GONE);

        FrameLayout.LayoutParams scrimParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);

        mainFrame.addView(scrim, scrimParams);

        // Drawer panel
        drawerPanel = new LinearLayout(this);
        drawerPanel.setOrientation(LinearLayout.VERTICAL);
        drawerPanel.setPadding(dp(16), dp(25), dp(16), dp(16));
        drawerPanel.setBackgroundColor(0xFFFFFFFF);
        drawerPanel.setElevation(dp(10));
        drawerPanel.setVisibility(View.GONE);

        TextView drawerTitle = new TextView(this);
        drawerTitle.setText("Expense Mate");
        drawerTitle.setTextSize(23);
        drawerTitle.setTextColor(0xFF243B64);
        drawerTitle.setPadding(0, dp(10), 0, dp(25));

        drawerPanel.addView(drawerTitle);

        // Dashboard
        addDrawerItem("Dashboard", () -> {
            closeDrawer(scrim);
        });

        // Add Expense
        addDrawerItem("Add Expense", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, AddExpenseActivity.class));
        });

        // Transactions
        addDrawerItem("Transactions", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, TransactionsActivity.class));
        });

        // Categories
        addDrawerItem("Categories", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, CategoriesActivity.class));
        });

        // My Profile
        addDrawerItem("My Profile", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, ProfileActivity.class));
        });

        // Mini Browser
        addDrawerItem("Mini Browser", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, MiniBrowserActivity.class));
        });

        // Cloud Sync
        addDrawerItem("Cloud Sync", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, CloudSyncActivity.class));
        });

        // AI Receipt Scanner (Advanced & Optional: Google ML Kit OCR)
        addDrawerItem("AI Receipt Scanner", () -> {
            closeDrawer(scrim);
            startActivity(new Intent(this, ReceiptScanActivity.class));
        });

        // Logout
        addDrawerItem("Logout", () -> {
            closeDrawer(scrim);
            logout();
        });

        FrameLayout.LayoutParams drawerParams =
                new FrameLayout.LayoutParams(
                        dp(280),
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.START);

        mainFrame.addView(drawerPanel, drawerParams);

        menuButton.setOnClickListener(v -> {
            drawerPanel.setVisibility(View.VISIBLE);
            scrim.setVisibility(View.VISIBLE);
        });

        scrim.setOnClickListener(v -> closeDrawer(scrim));

        activityRoot.addView(mainFrame);
    }

    private void addTab(LinearLayout tabs, String title, Runnable action) {

        Button button = new Button(this);
        button.setText(title);
        button.setTextSize(11);
        button.setAllCaps(false);

        tabs.addView(button,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        button.setOnClickListener(v -> action.run());
    }

    private void addDrawerItem(String title, Runnable action) {

        Button button = new Button(this);
        button.setText(title);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setBackgroundColor(0xFFFFFFFF);

        drawerPanel.addView(button,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(52)));

        button.setOnClickListener(v -> action.run());
    }

    private void closeDrawer(View scrim) {
        drawerPanel.setVisibility(View.GONE);
        scrim.setVisibility(View.GONE);
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    // OPTIONS MENU

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menu_dashboard) {
            return true;
        } else if (id == R.id.menu_add_expense) {
            startActivity(new Intent(this, AddExpenseActivity.class));
            return true;
        } else if (id == R.id.menu_transactions) {
            startActivity(new Intent(this, TransactionsActivity.class));
            return true;
        } else if (id == R.id.menu_categories) {
            startActivity(new Intent(this, CategoriesActivity.class));
            return true;
        } else if (id == R.id.menu_profile) {
            startActivity(new Intent(this, ProfileActivity.class));
            return true;
        } else if (id == R.id.menu_logout) {
            logout();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    // STARTING BALANCE

    private void showBalanceDialog() {

        EditText input = new EditText(this);
        input.setHint("Enter starting balance");
        input.setInputType(
                InputType.TYPE_CLASS_NUMBER |
                        InputType.TYPE_NUMBER_FLAG_DECIMAL);

        double currentBalance = db.getStartingBalance();

        if (currentBalance > 0) {
            input.setText(String.valueOf(currentBalance));
        }

        new AlertDialog.Builder(this)
                .setTitle("Set Starting Balance")
                .setMessage("Enter the amount you currently have:")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {

                    String value = input.getText().toString().trim();

                    if (value.isEmpty()) {
                        Toast.makeText(this, "Please enter an amount",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double amount = Double.parseDouble(value);

                        if (Double.isNaN(amount) ||
                                Double.isInfinite(amount) ||
                                amount < 0) {

                            Toast.makeText(this,
                                    "Enter a valid non-negative amount",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        db.saveStartingBalance(amount);
                        updateBalance();

                        Toast.makeText(this, "Starting balance saved!",
                                Toast.LENGTH_SHORT).show();

                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Please enter a valid amount",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // UPDATE BALANCE

    private void updateBalance() {

        double startingBalance = db.getStartingBalance();
        double totalExpenses = db.getTotalExpenses();
        double remainingBalance = startingBalance - totalExpenses;

        startingBalanceText.setText(
                String.format(Locale.getDefault(),
                        "Rs. %.2f", startingBalance));

        totalExpensesText.setText(
                String.format(Locale.getDefault(),
                        "Rs. %.2f", totalExpenses));

        balanceText.setText(
                String.format(Locale.getDefault(),
                        "Rs. %.2f", remainingBalance));
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (db != null) {
            updateBalance();
        }
    }

    // LOGOUT

    private void logout() {

        Intent intent = new Intent(this, LoginActivity.class);

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (db != null) {
            db.close();
        }
    }
}
