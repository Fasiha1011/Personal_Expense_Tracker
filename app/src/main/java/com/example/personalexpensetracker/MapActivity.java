package com.example.personalexpensetracker;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MapActivity extends AppCompatActivity {

    private WebView mapWebView;
    private EditText locationSearchInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xFFF5F7FB);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);

        locationSearchInput = new EditText(this);
        locationSearchInput.setHint("Enter location (e.g. Supermarket, City)");
        locationSearchInput.setSingleLine(true);
        controls.addView(
                locationSearchInput,
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        Button searchButton = new Button(this);
        searchButton.setText("Search Map");
        controls.addView(searchButton);

        root.addView(controls);

        mapWebView = new WebView(this);
        mapWebView.getSettings().setJavaScriptEnabled(true);
        mapWebView.getSettings().setDomStorageEnabled(true);
        mapWebView.setWebViewClient(new WebViewClient());
        mapWebView.setWebChromeClient(new WebChromeClient());

        root.addView(
                mapWebView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        Button openExternalMapButton = new Button(this);
        openExternalMapButton.setText("Open in Google Maps App");
        root.addView(openExternalMapButton);

        Button backButton = new Button(this);
        backButton.setText("Back to Dashboard");
        root.addView(backButton);

        setContentView(root);

        // Load OpenStreetMap / Leaflet view centered on default or searched location
        loadMapLocation("New York");

        searchButton.setOnClickListener(v -> {
            String query = locationSearchInput.getText().toString().trim();
            if (!query.isEmpty()) {
                loadMapLocation(query);
            } else {
                Toast.makeText(this, "Please enter a location name", Toast.LENGTH_SHORT).show();
            }
        });

        openExternalMapButton.setOnClickListener(v -> {
            String query = locationSearchInput.getText().toString().trim();
            if (query.isEmpty()) {
                query = "Expense Location";
            }
            Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(query));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to browser if Google Maps app is not installed
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?q=" + Uri.encode(query)));
                startActivity(browserIntent);
            }
        });

        backButton.setOnClickListener(v -> finish());
    }

    private void loadMapLocation(String locationQuery) {
        String htmlContent = "<html>" +
                "<head>" +
                "<link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />" +
                "<script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>" +
                "<style>body, html { height: 100%; margin: 0; }</style>" +
                "</head>" +
                "<body>" +
                "<div id=\"map\" style=\"width: 100%; height: 100%;\"></div>" +
                "<script>" +
                "var map = L.map('map').setView([40.7128, -74.0060], 13);" +
                "L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {" +
                "maxZoom: 19," +
                "attribution: '&copy; OpenStreetMap contributors'" +
                "}).addTo(map);" +
                "fetch('https://nominatim.openstreetmap.org/search?format=json&q=' + encodeURIComponent('" + locationQuery + "'))" +
                ".then(response => response.json())" +
                ".then(data => {" +
                "if (data && data.length > 0) {" +
                "var lat = data[0].lat;" +
                "var lon = data[0].lon;" +
                "map.setView([lat, lon], 14);" +
                "L.marker([lat, lon]).addTo(map)" +
                ".bindPopup('<b>" + locationQuery + "</b><br>Expense Location').openPopup();" +
                "}" +
                "})" +
                ".catch(error => console.error('Error fetching location:', error));" +
                "</script>" +
                "</body>" +
                "</html>";

        mapWebView.loadDataWithBaseURL("https://openstreetmap.org", htmlContent, "text/html", "UTF-8", null);
    }
}
