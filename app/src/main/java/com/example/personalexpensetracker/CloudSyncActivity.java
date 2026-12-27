
package com.example.personalexpensetracker;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudSyncActivity extends Activity {

    private EditText apiUrlInput;
    private EditText apiKeyInput;
    private TextView statusText;
    private Button syncButton;

    private DatabaseHelper databaseHelper;
    private ExecutorService executor = Executors.newSingleThreadExecutor();

    private SharedPreferences preferences;
    private String deviceId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);

        preferences = getSharedPreferences(
                "ExpenseMateSync",
                MODE_PRIVATE
        );

        deviceId = preferences.getString("device_id", null);

        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString();

            preferences.edit()
                    .putString("device_id", deviceId)
                    .apply();
        }

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 35, 35, 35);
        layout.setBackgroundColor(0xFFF5F7FB);

        TextView heading = new TextView(this);
        heading.setText("Cloud Sync");
        heading.setTextSize(26);
        heading.setTextColor(0xFF202020);
        heading.setPadding(0, 10, 0, 20);
        layout.addView(heading);

        TextView description = new TextView(this);
        description.setText(
                "Connect ExpenseMate to your server to upload your saved expenses."
        );
        description.setTextSize(15);
        description.setTextColor(0xFF555555);
        description.setPadding(0, 0, 0, 20);
        layout.addView(description);

        apiUrlInput = new EditText(this);
        apiUrlInput.setHint("Enter API URL");
        apiUrlInput.setSingleLine(true);
        apiUrlInput.setText(
                preferences.getString("api_url", "")
        );
        layout.addView(apiUrlInput);

        apiKeyInput = new EditText(this);
        apiKeyInput.setHint("Enter API Key");
        apiKeyInput.setSingleLine(true);
        apiKeyInput.setText(
                preferences.getString("api_key", "")
        );
        layout.addView(apiKeyInput);

        syncButton = new Button(this);
        syncButton.setText("Sync Expenses");
        layout.addView(syncButton);

        statusText = new TextView(this);
        statusText.setText("Ready to sync.");
        statusText.setTextSize(15);
        statusText.setTextColor(0xFF333333);
        statusText.setPadding(0, 20, 0, 20);
        layout.addView(statusText);

        Button backButton = new Button(this);
        backButton.setText("Back");
        layout.addView(backButton);

        setContentView(layout);

        syncButton.setOnClickListener(v -> {
            String apiUrl = apiUrlInput.getText().toString().trim();
            String apiKey = apiKeyInput.getText().toString().trim();

            if (apiUrl.isEmpty()) {
                apiUrlInput.setError("Enter API URL");
                return;
            }

            if (!apiUrl.startsWith("http://")
                    && !apiUrl.startsWith("https://")) {
                apiUrlInput.setError(
                        "URL must start with http:// or https://"
                );
                return;
            }

            if (apiKey.isEmpty()) {
                apiKeyInput.setError("Enter API Key");
                return;
            }

            preferences.edit()
                    .putString("api_url", apiUrl)
                    .putString("api_key", apiKey)
                    .apply();

            startSync(apiUrl, apiKey, deviceId);
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void startSync(String apiUrl, String apiKey, String deviceId) {

        syncButton.setEnabled(false);
        statusText.setText("Connecting to server...");

        executor.execute(() -> {

            HttpURLConnection connection = null;

            try {
                JSONArray expensesArray = new JSONArray();

                Cursor cursor = getContentResolver().query(
                        ExpenseContentProvider.CONTENT_URI,
                        null, null, null, null
                );

                if (cursor == null) {
                    cursor = databaseHelper.getAllExpenses();
                }

                if (cursor == null) {
                    throw new Exception("Could not read local expenses.");
                }

                try {
                    int idIndex = findColumn(cursor,
                            "id", "_id", "expense_id");

                    int titleIndex = findColumn(cursor,
                            "title", "expense_title", "name");

                    int amountIndex = findColumn(cursor,
                            "amount", "expense_amount");

                    int categoryIndex = findColumn(cursor,
                            "category", "expense_category");

                    int dateIndex = findColumn(cursor,
                            "expense_date", "date", "created_at");

                    if (titleIndex == -1
                            || amountIndex == -1
                            || categoryIndex == -1) {
                        throw new Exception(
                                "Your expenses table must contain title, amount and category columns."
                        );
                    }

                    while (cursor.moveToNext()) {

                        JSONObject expense = new JSONObject();

                        if (idIndex != -1) {
                            expense.put(
                                    "local_id",
                                    cursor.getString(idIndex)
                            );
                        }

                        expense.put(
                                "title",
                                cursor.getString(titleIndex)
                        );

                        expense.put(
                                "amount",
                                cursor.getString(amountIndex)
                        );

                        expense.put(
                                "category",
                                cursor.getString(categoryIndex)
                        );

                        if (dateIndex != -1) {
                            expense.put(
                                    "expense_date",
                                    cursor.getString(dateIndex)
                            );
                        } else {
                            expense.put("expense_date", "");
                        }

                        expensesArray.put(expense);
                    }

                } finally {
                    cursor.close();
                }

                if (expensesArray.length() == 0) {
                    throw new Exception(
                            "There are no expenses to upload."
                    );
                }

                String separator = apiUrl.contains("?") ? "&" : "?";

                String finalUrl = apiUrl
                        + separator
                        + "action=sync&device_id="
                        + deviceId;

                URL url = new URL(finalUrl);

                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(15000);
                connection.setDoOutput(true);

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json; charset=UTF-8"
                );

                connection.setRequestProperty(
                        "Accept",
                        "application/json"
                );

                connection.setRequestProperty(
                        "X-API-Key",
                        apiKey
                );

                byte[] requestData = expensesArray.toString()
                        .getBytes(StandardCharsets.UTF_8);

                OutputStream outputStream = connection.getOutputStream();

                outputStream.write(requestData);
                outputStream.flush();
                outputStream.close();

                int responseCode = connection.getResponseCode();

                InputStream responseStream;

                if (responseCode >= 200 && responseCode < 300) {
                    responseStream = connection.getInputStream();
                } else {
                    responseStream = connection.getErrorStream();
                }

                String response = readResponse(responseStream);

                if (responseCode < 200 || responseCode >= 300) {
                    throw new Exception(
                            "Server error " + responseCode + ": " + response
                    );
                }

                JSONObject responseObject = new JSONObject(response);

                if (!responseObject.has("synced")) {
                    throw new Exception(
                            "The server response does not contain 'synced'."
                    );
                }

                int synced = responseObject.getInt("synced");

                runOnUiThread(() -> {
                    statusText.setText(
                            "Sync successful! "
                                    + synced
                                    + " expenses uploaded."
                    );

                    Toast.makeText(
                            CloudSyncActivity.this,
                            "Cloud sync successful!",
                            Toast.LENGTH_LONG
                    ).show();
                });

            } catch (Exception e) {

                String errorMessage = e.getMessage();

                if (errorMessage == null) {
                    errorMessage = "Unknown error occurred.";
                }

                final String finalError = errorMessage;

                runOnUiThread(() -> {
                    statusText.setText(
                            "Sync failed: " + finalError
                                    + "\n\nYour local expenses are still saved."
                    );

                    Toast.makeText(
                            CloudSyncActivity.this,
                            "Sync failed",
                            Toast.LENGTH_LONG
                    ).show();
                });

            } finally {

                if (connection != null) {
                    connection.disconnect();
                }

                runOnUiThread(() -> syncButton.setEnabled(true));
            }
        });
    }

    private int findColumn(Cursor cursor, String... possibleNames) {

        for (String name : possibleNames) {
            int index = cursor.getColumnIndex(name);

            if (index != -1) {
                return index;
            }
        }

        return -1;
    }

    private String readResponse(InputStream inputStream)
            throws Exception {

        if (inputStream == null) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                        inputStream,
                        StandardCharsets.UTF_8
                )
        );

        String line;

        while ((line = reader.readLine()) != null) {
            result.append(line);
        }

        reader.close();

        return result.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        executor.shutdownNow();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
