package com.example.personalexpensetracker;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class MiniBrowserActivity extends AppCompatActivity {

    private WebView webView;
    private EditText addressInput;

    private static final String EMBEDDED_HOME_HTML = 
        "<!DOCTYPE html>" +
        "<html><head><meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
        "<style>" +
        "body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #F5F7FB; color: #202020; margin: 0; padding: 20px; }" +
        ".card { background: white; padding: 20px; border-radius: 12px; box-shadow: 0 4px 10px rgba(0,0,0,0.08); margin-bottom: 16px; }" +
        "h1 { color: #243B64; font-size: 24px; margin-top: 0; }" +
        "h2 { color: #1E88E5; font-size: 18px; }" +
        "p { line-height: 1.6; font-size: 14px; color: #555555; }" +
        ".badge { display: inline-block; background: #E3F2FD; color: #1565C0; padding: 4px 12px; border-radius: 20px; font-weight: bold; font-size: 12px; }" +
        "ul { padding-left: 20px; }" +
        "li { margin-bottom: 8px; font-size: 14px; color: #444; }" +
        ".btn { display: inline-block; background: #243B64; color: white; padding: 10px 18px; border-radius: 6px; text-decoration: none; margin-top: 10px; font-weight: bold; }" +
        "</style></head><body>" +
        "<div class='card'>" +
        "<span class='badge'>Embedded Web Application</span>" +
        "<h1>ExpenseMate Web Portal</h1>" +
        "<p>Welcome to the embedded web module of <strong>Personal Expense Tracker</strong>. This WebView component demonstrates embedding web tools and cross-platform PWA concepts directly inside your Android app.</p>" +
        "</div>" +
        "<div class='card'>" +
        "<h2>Offline & Sync Capabilities</h2>" +
        "<ul>" +
        "<li><strong>SQLite & ContentProvider:</strong> Offline local storage for instant data availability.</li>" +
        "<li><strong>SharedPreferences:</strong> User session & sync preferences persistence.</li>" +
        "<li><strong>Cloud Sync REST API:</strong> JSON web service integration to synchronize expenses with external servers.</li>" +
        "</ul>" +
        "</div>" +
        "<div class='card'>" +
        "<h2>Mini Browser Features</h2>" +
        "<p>Use the address bar above to navigate to any external web page or Progressive Web App (PWA).</p>" +
        "</div>" +
        "</body></html>";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout controls = new LinearLayout(this);
        controls.setPadding(10, 10, 10, 10);
        controls.setBackgroundColor(0xFFE8EDF5);

        Button backButton = new Button(this);
        backButton.setText("Back");
        controls.addView(backButton);

        Button reloadButton = new Button(this);
        reloadButton.setText("Reload");
        controls.addView(reloadButton);

        addressInput = new EditText(this);
        addressInput.setSingleLine(true);
        addressInput.setHint("Enter website URL (e.g. google.com)");

        controls.addView(
                addressInput,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        Button goButton = new Button(this);
        goButton.setText("Go");
        controls.addView(goButton);

        root.addView(controls);

        webView = new WebView(this);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                if (url != null && !url.startsWith("data:")) {
                    addressInput.setText(url);
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
            }
        });
        webView.setWebChromeClient(new WebChromeClient());

        root.addView(
                webView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        Button homeButton = new Button(this);
        homeButton.setText("ExpenseMate Home Portal");
        root.addView(homeButton);

        setContentView(root);

        // Load Default Embedded ExpenseMate Webpage
        loadEmbeddedHome();

        // Button Click Listeners
        goButton.setOnClickListener(v -> openWebsite());

        reloadButton.setOnClickListener(v -> webView.reload());

        backButton.setOnClickListener(v -> {
            if (webView.canGoBack()) {
                webView.goBack();
            } else {
                Toast.makeText(this, "No back history in browser", Toast.LENGTH_SHORT).show();
            }
        });

        homeButton.setOnClickListener(v -> loadEmbeddedHome());

        // Android System Back Button Handling
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        if (webView != null && webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            finish();
                        }
                    }
                });
    }

    private void loadEmbeddedHome() {
        addressInput.setText("");
        webView.loadDataWithBaseURL(
                null,
                EMBEDDED_HOME_HTML,
                "text/html",
                "UTF-8",
                null
        );
    }

    private void openWebsite() {
        String address = addressInput.getText().toString().trim();

        if (address.isEmpty()) {
            addressInput.setError("Enter a website address");
            return;
        }

        if (!address.startsWith("https://") && !address.startsWith("http://")) {
            address = "https://" + address;
        }

        webView.loadUrl(address);
    }
}
