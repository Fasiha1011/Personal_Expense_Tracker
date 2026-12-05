# Expense Mate – Personal Expense Tracker

## Project Overview
Expense Mate is an Android application developed using Java and XML in Android Studio. It helps users manage their personal expenses, track spending, monitor their balance, and organize transactions by category.

This project extends Assignment 2 by implementing adapters, SQLite database integration, menus, and navigation components as part of Assignment 3.

## Features

### Assignment 2 Features
- User Registration and Login
- Forgot Password and Reset Password
- Splash Screen
- Dashboard with Starting Balance, Total Expenses, and Remaining Balance
- Add New Expense
- User Profile Management
- Expense Categories

### Assignment 3 Features
- **Custom Adapter:** ExpenseAdapter using ArrayAdapter to display expense records.
- **SQLite Database Integration:** Stores and manages expense information.
- **Data Display:** Retrieves and displays transaction history and category-wise expenses.
- **Options Menu:** Provides navigation and application actions.
- **Context Menu:** Allows users to edit and delete expenses.
- **Popup Menu:** Provides additional actions for individual expense items.
- **Tab Navigation:** Provides access to Dashboard, Transactions, and Categories.
- **Navigation Drawer:** Provides access to the main application screens.
- **Click Event Handling:** Handles user interactions with buttons, menus, and navigation components.

## Data Source – SQLite Database

The application uses SQLite as its local database.

The database is managed through `DatabaseHelper.java`.

It stores:
- Expense ID
- Expense Title
- Expense Amount
- Expense Category
- Expense Date
- Starting Balance

Expense records are retrieved from the database and displayed in the Transactions and Categories screens.

## Adapter Implementation

The application uses a custom `ExpenseAdapter.java` class that extends `ArrayAdapter<Expense>`.

It displays:
- Expense title
- Expense amount
- Expense category
- Expense date

It also supports editing and deleting expense records.

## Navigation Flow

1. The user opens the application through the Splash Screen.
2. The user can log in or create an account.
3. After successful login, the Dashboard appears.
4. The Dashboard provides access to Add Expense, Transactions, Categories, and Profile.
5. Tab-style navigation allows users to move between Dashboard, Transactions, and Categories.
6. The Navigation Drawer provides access to different application screens.
7. Options Menu, Context Menu, and Popup Menu provide additional functionality.

## Technologies Used
- Java
- XML
- Android Studio
- SQLite Database
- ListView
- Custom ArrayAdapter
- Android Menus and Navigation Components

## Project Structure

- `MainActivity.java` – Dashboard and navigation
- `RegisterActivity.java` – User registration
- `LoginActivity.java` – User login
- `ForgotPasswordActivity.java` – Password recovery
- `ResetPasswordActivity.java` – Password reset
- `ProfileActivity.java` – User profile
- `AddExpenseActivity.java` – Add new expenses
- `TransactionsActivity.java` – Display transaction history
- `CategoriesActivity.java` – Display category-wise expenses
- `DatabaseHelper.java` – SQLite database operations
- `Expense.java` – Expense data model
- `ExpenseAdapter.java` – Custom adapter for displaying expenses

## GitHub Repository

[Expense Mate – Personal Expense Tracker](https://github.com/Fasiha1011/Personal_Expense_Tracker)

## Conclusion

Expense Mate provides a simple way to manage personal expenses. By extending Assignment 2 with Assignment 3 features, the application now includes custom data display, SQLite integration, menus, and navigation components.
