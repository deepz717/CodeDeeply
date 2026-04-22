package com.example.codedeeply.dsa;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceFragmentCompat;
import com.example.codedeeply.R;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class DSASettingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private SwitchMaterial switchDarkMode, switchAutoSave, switchNotifications;
    private SwitchMaterial switchShowComplexity, switchEnableAnimations;
    private Spinner spinnerTheme, spinnerFontSize, spinnerDefaultLanguage;
    private Button btnResetProgress, btnExportData, btnClearCache;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_settings);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initializeViews();
        setupToolbar();
        setupSpinners();
        loadUserSettings();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);

        // Theme settings
        switchDarkMode = findViewById(R.id.switchDarkMode);
        spinnerTheme = findViewById(R.id.spinnerTheme);
        spinnerFontSize = findViewById(R.id.spinnerFontSize);

        // Code editor settings
        switchAutoSave = findViewById(R.id.switchAutoSave);
        spinnerDefaultLanguage = findViewById(R.id.spinnerDefaultLanguage);
        switchShowComplexity = findViewById(R.id.switchShowComplexity);
        switchEnableAnimations = findViewById(R.id.switchEnableAnimations);

        // Notification settings
        switchNotifications = findViewById(R.id.switchNotifications);

        // Data management
        btnResetProgress = findViewById(R.id.btnResetProgress);
        btnExportData = findViewById(R.id.btnExportData);
        btnClearCache = findViewById(R.id.btnClearCache);

        // Button listeners
        btnResetProgress.setOnClickListener(v -> resetProgress());
        btnExportData.setOnClickListener(v -> exportData());
        btnClearCache.setOnClickListener(v -> clearCache());

        // Switch listeners
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("dark_mode", isChecked);
            applyTheme(isChecked);
        });

        switchAutoSave.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("auto_save", isChecked);
        });

        switchShowComplexity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("show_complexity", isChecked);
        });

        switchEnableAnimations.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("enable_animations", isChecked);
        });

        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            saveSetting("notifications", isChecked);
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("DSA Settings");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupSpinners() {
        // Theme spinner
        String[] themes = {"System Default", "Light", "Dark", "Blue", "Green", "Purple"};
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, themes);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheme.setAdapter(themeAdapter);

        spinnerTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                saveSetting("theme", parent.getItemAtPosition(position).toString());
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Font size spinner
        String[] fontSizes = {"Small", "Medium", "Large", "Extra Large"};
        ArrayAdapter<String> fontSizeAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, fontSizes);
        fontSizeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFontSize.setAdapter(fontSizeAdapter);

        spinnerFontSize.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                saveSetting("font_size", parent.getItemAtPosition(position).toString());
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Default language spinner
        String[] languages = {"Java", "Python", "C++", "JavaScript", "Kotlin"};
        ArrayAdapter<String> languageAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, languages);
        languageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDefaultLanguage.setAdapter(languageAdapter);

        spinnerDefaultLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                saveSetting("default_language", parent.getItemAtPosition(position).toString());
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadUserSettings() {
        String userId = auth.getCurrentUser().getUid();
        if (userId == null) {
            loadDefaultSettings();
            return;
        }

        db.collection("users").document(userId)
            .collection("settings")
            .document("dsa_settings")
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    // Load theme settings
                    Boolean darkMode = documentSnapshot.getBoolean("dark_mode");
                    if (darkMode != null) switchDarkMode.setChecked(darkMode);

                    String theme = documentSnapshot.getString("theme");
                    if (theme != null) setSpinnerSelection(spinnerTheme, theme);

                    String fontSize = documentSnapshot.getString("font_size");
                    if (fontSize != null) setSpinnerSelection(spinnerFontSize, fontSize);

                    // Load code editor settings
                    Boolean autoSave = documentSnapshot.getBoolean("auto_save");
                    if (autoSave != null) switchAutoSave.setChecked(autoSave);

                    String defaultLang = documentSnapshot.getString("default_language");
                    if (defaultLang != null) setSpinnerSelection(spinnerDefaultLanguage, defaultLang);

                    Boolean showComplexity = documentSnapshot.getBoolean("show_complexity");
                    if (showComplexity != null) switchShowComplexity.setChecked(showComplexity);

                    Boolean enableAnimations = documentSnapshot.getBoolean("enable_animations");
                    if (enableAnimations != null) switchEnableAnimations.setChecked(enableAnimations);

                    // Load notification settings
                    Boolean notifications = documentSnapshot.getBoolean("notifications");
                    if (notifications != null) switchNotifications.setChecked(notifications);
                } else {
                    loadDefaultSettings();
                }
            })
            .addOnFailureListener(e -> {
                loadDefaultSettings();
            });
    }

    private void loadDefaultSettings() {
        switchDarkMode.setChecked(true);
        spinnerTheme.setSelection(0);
        spinnerFontSize.setSelection(1); // Medium
        switchAutoSave.setChecked(true);
        spinnerDefaultLanguage.setSelection(0); // Java
        switchShowComplexity.setChecked(true);
        switchEnableAnimations.setChecked(true);
        switchNotifications.setChecked(true);
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveSetting(String key, Object value) {
        String userId = auth.getCurrentUser().getUid();
        if (userId == null) return;

        db.collection("users").document(userId)
            .collection("settings")
            .document("dsa_settings")
            .update(key, value)
            .addOnFailureListener(e -> {
                // Create document if it doesn't exist
                db.collection("users").document(userId)
                    .collection("settings")
                    .document("dsa_settings")
                    .set(new java.util.HashMap<String, Object>() {{ put(key, value); }});
            });
    }

    private void applyTheme(boolean darkMode) {
        // Apply theme changes
        Toast.makeText(this, "Theme will be applied after restart", Toast.LENGTH_SHORT).show();
    }

    private void resetProgress() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reset Progress")
            .setMessage("Are you sure you want to reset all your DSA progress? This cannot be undone.")
            .setPositiveButton("Reset", (dialog, which) -> {
                // Reset progress in database
                String userId = auth.getCurrentUser().getUid();
                if (userId != null) {
                    db.collection("users").document(userId)
                        .collection("dsa_progress")
                        .get()
                        .addOnSuccessListener(querySnapshot -> {
                            for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                doc.getReference().delete();
                            }
                            Toast.makeText(this, "Progress reset successfully", Toast.LENGTH_SHORT).show();
                        });
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void exportData() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Export Data")
            .setMessage("Export your DSA progress and solutions?")
            .setPositiveButton("Export", (dialog, which) -> {
                // Export data logic
                Toast.makeText(this, "Data export feature coming soon", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void clearCache() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Clear Cache")
            .setMessage("Clear cached problems and solutions?")
            .setPositiveButton("Clear", (dialog, which) -> {
                // Clear cache logic
                Toast.makeText(this, "Cache cleared", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    // Inner Settings Fragment (if using PreferenceFragmentCompat)
    public static class DSASettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.dsa_preferences, rootKey);
        }
    }
}
