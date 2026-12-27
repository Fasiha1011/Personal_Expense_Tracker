package com.example.personalexpensetracker;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ReceiptScanActivity extends AppCompatActivity {

    private ImageView receiptImageView;
    private TextView extractedTextView;
    private EditText titleInput;
    private EditText amountInput;

    private DatabaseHelper databaseHelper;
    private TextRecognizer textRecognizer;
    private Uri selectedImageUri;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        databaseHelper = new DatabaseHelper(this);
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);
        layout.setBackgroundColor(0xFFF5F7FB);
        scrollView.addView(layout);

        TextView heading = new TextView(this);
        heading.setText("AI Receipt Scanner (OCR)");
        heading.setTextSize(24);
        heading.setTextColor(0xFF243B64);
        heading.setGravity(Gravity.CENTER);
        heading.setPadding(0, 10, 0, 16);
        layout.addView(heading);

        TextView subtitle = new TextView(this);
        subtitle.setText("Upload or select a receipt image to auto-extract expense details using Google ML Kit.");
        subtitle.setTextSize(14);
        subtitle.setTextColor(0xFF666666);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 20);
        layout.addView(subtitle);

        Button selectImageButton = new Button(this);
        selectImageButton.setText("Select Receipt Image");
        layout.addView(selectImageButton);

        receiptImageView = new ImageView(this);
        receiptImageView.setAdjustViewBounds(true);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 400
        );
        imgParams.setMargins(0, 16, 0, 16);
        receiptImageView.setLayoutParams(imgParams);
        layout.addView(receiptImageView);

        TextView extractedLabel = new TextView(this);
        extractedLabel.setText("Extracted OCR Text:");
        extractedLabel.setTextSize(16);
        extractedLabel.setTextColor(0xFF243B64);
        layout.addView(extractedLabel);

        extractedTextView = new TextView(this);
        extractedTextView.setText("No receipt analyzed yet.");
        extractedTextView.setTextSize(13);
        extractedTextView.setTextColor(0xFF333333);
        extractedTextView.setPadding(12, 12, 12, 12);
        extractedTextView.setBackgroundColor(0xFFE8EDF5);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 250
        );
        textParams.setMargins(0, 8, 0, 16);
        extractedTextView.setLayoutParams(textParams);
        layout.addView(extractedTextView);

        titleInput = new EditText(this);
        titleInput.setHint("Parsed Expense Title / Merchant");
        titleInput.setSingleLine(true);
        layout.addView(titleInput);

        amountInput = new EditText(this);
        amountInput.setHint("Parsed Amount (Rs.)");
        amountInput.setSingleLine(true);
        layout.addView(amountInput);

        Button saveExpenseButton = new Button(this);
        saveExpenseButton.setText("Save Extracted Expense");
        layout.addView(saveExpenseButton);

        Button backButton = new Button(this);
        backButton.setText("Back to Dashboard");
        layout.addView(backButton);

        setContentView(scrollView);

        // Initialize Image Picker Launcher
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        selectedImageUri = result.getData().getData();
                        try {
                            Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                            receiptImageView.setImageBitmap(bitmap);
                            processImageForText(selectedImageUri);
                        } catch (IOException e) {
                            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );

        selectImageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        saveExpenseButton.setOnClickListener(v -> saveExtractedExpense());
        backButton.setOnClickListener(v -> finish());
    }

    private void processImageForText(Uri imageUri) {
        try {
            InputImage image = InputImage.fromFilePath(this, imageUri);
            extractedTextView.setText("Analyzing receipt with Google ML Kit OCR...");

            textRecognizer.process(image)
                    .addOnSuccessListener(text -> {
                        String rawText = text.getText();
                        if (rawText.isEmpty()) {
                            extractedTextView.setText("No text found in receipt.");
                        } else {
                            extractedTextView.setText(rawText);
                            parseExpenseDetails(text);
                        }
                    })
                    .addOnFailureListener(e -> {
                        extractedTextView.setText("OCR Error: " + e.getMessage());
                        Toast.makeText(this, "Text recognition failed", Toast.LENGTH_SHORT).show();
                    });
        } catch (IOException e) {
            Toast.makeText(this, "Error processing image", Toast.LENGTH_SHORT).show();
        }
    }

    private void parseExpenseDetails(Text text) {
        String fullText = text.getText();
        String[] lines = fullText.split("\n");

        String detectedTitle = "";
        double detectedAmount = 0.0;

        // Try to find amount using regex for currency or decimals (e.g. 50.00, 1200)
        Pattern amountPattern = Pattern.compile("(\\d+\\.\\d{2}|\\d{2,})");

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            // First non-empty line can be candidate title if not purely numeric
            if (detectedTitle.isEmpty() && !line.matches(".*\\d{3,}.*")) {
                detectedTitle = line;
            }

            Matcher matcher = amountPattern.matcher(line);
            if (matcher.find()) {
                try {
                    double val = Double.parseDouble(matcher.group(1));
                    if (val > detectedAmount && val < 100000) { // plausible expense amount
                        detectedAmount = val;
                    }
                } catch (NumberFormatException ignored) {}
            }
        }

        if (detectedTitle.isEmpty()) {
            detectedTitle = "Scanned Receipt";
        }

        titleInput.setText(detectedTitle);
        if (detectedAmount > 0) {
            amountInput.setText(String.valueOf(detectedAmount));
        }
    }

    private void saveExtractedExpense() {
        String title = titleInput.getText().toString().trim();
        String amountStr = amountInput.getText().toString().trim();

        if (title.isEmpty() || amountStr.isEmpty()) {
            Toast.makeText(this, "Please ensure title and amount are populated", Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show();
            return;
        }

        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());

        boolean saved = databaseHelper.addExpense(title, amount, "Shopping", currentDate);

        if (saved) {
            Toast.makeText(this, "AI Extracted Expense Saved!", Toast.LENGTH_SHORT).show();

            // Trigger notification alert
            NotificationHelper.showNotification(
                    this,
                    "Receipt Scanned & Saved",
                    "Saved " + title + " (Rs. " + amount + ") via AI OCR"
            );

            finish();
        } else {
            Toast.makeText(this, "Failed to save expense", Toast.LENGTH_SHORT).show();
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
