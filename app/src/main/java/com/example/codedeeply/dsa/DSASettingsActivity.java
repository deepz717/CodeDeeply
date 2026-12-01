package com.example.codedeeply.dsa;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.preference.PreferenceFragmentCompat;
import com.example.codedeeply.R;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.codedeeply.util.AccountPreferences;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.SetOptions;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class DSASettingsActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private SwitchMaterial switchDarkMode, switchAutoSave, switchNotifications;
    private SwitchMaterial switchShowComplexity, switchEnableAnimations;
    private Spinner spinnerTheme, spinnerFontSize, spinnerDefaultLanguage;
    private Button btnResetProgress, btnExportData, btnClearCache;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private boolean applyingSettings;
    private final ActivityResultLauncher<String> exportDocumentLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("application/json"),
                    uri -> { if (uri != null) exportUserData(uri); });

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
            if (applyingSettings) return;
            applyingSettings = true;
            spinnerTheme.setSelection(isChecked ? 2 : 1);
            applyingSettings = false;
            saveSetting("theme", isChecked ? "Dark" : "Light");
            saveSetting("dark_mode", isChecked);
            applyTheme(isChecked ? "Dark" : "Light");
        });

        switchAutoSave.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!applyingSettings) saveSetting("auto_save", isChecked);
        });

        switchShowComplexity.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!applyingSettings) saveSetting("show_complexity", isChecked);
        });

        switchEnableAnimations.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!applyingSettings) saveSetting("enable_animations", isChecked);
        });

        switchNotifications.setChecked(false);
        switchNotifications.setEnabled(false);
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
        String[] themes = {"System Default", "Light", "Dark"};
        ArrayAdapter<String> themeAdapter = new ArrayAdapter<>(this,
            android.R.layout.simple_spinner_item, themes);
        themeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheme.setAdapter(themeAdapter);

        spinnerTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String theme = parent.getItemAtPosition(position).toString();
                if (!applyingSettings) {
                    saveSetting("theme", theme);
                    saveSetting("dark_mode", "Dark".equals(theme));
                    applyingSettings = true;
                    switchDarkMode.setChecked("Dark".equals(theme));
                    applyingSettings = false;
                    applyTheme(theme);
                }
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
                if (!applyingSettings) saveSetting("font_size", parent.getItemAtPosition(position).toString());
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
                if (!applyingSettings) saveSetting("default_language", parent.getItemAtPosition(position).toString());
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void loadUserSettings() {
        loadDefaultSettings();
        com.google.firebase.auth.FirebaseUser user = auth.getCurrentUser();
        String userId = user == null ? null : user.getUid();
        if (userId == null) return;
        setSettingsControlsEnabled(false);

        db.collection("users").document(userId)
            .collection("settings")
            .document("dsa_settings")
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                applyingSettings = true;
                if (documentSnapshot.exists()) {
                    Map<String, Object> storedSettings = documentSnapshot.getData();
                    if (storedSettings != null) {
                        for (Map.Entry<String, Object> setting : storedSettings.entrySet()) {
                            storeLocalSetting(setting.getKey(), setting.getValue());
                        }
                    }
                    // Load theme settings
                    Boolean darkMode = documentSnapshot.getBoolean("dark_mode");
                    String theme = documentSnapshot.getString("theme");
                    if (theme != null) {
                        setSpinnerSelection(spinnerTheme, theme);
                        switchDarkMode.setChecked("Dark".equals(theme));
                        applyTheme(theme);
                    } else if (darkMode != null) {
                        switchDarkMode.setChecked(darkMode);
                        applyTheme(darkMode ? "Dark" : "Light");
                    }

                    String fontSize = documentSnapshot.getString("font_size");
                    if (fontSize != null) setSpinnerSelection(spinnerFontSize, fontSize);

                    // Load code editor settings
                    Boolean autoSave = documentSnapshot.getBoolean("auto_save");
                    if (autoSave != null) switchAutoSave.setChecked(autoSave);

                    String defaultLang = documentSnapshot.getString("default_language");
                    if (defaultLang != null) setSpinnerSelection(spinnerDefaultLanguage, defaultLang);

                    Boolean showComplexity = documentSnapshot.getBoolean("show_complexity");
                    if (showComplexity != null) switchShowComplexity.setChecked(showComplexity);
                    else switchShowComplexity.setChecked(true);

                    Boolean enableAnimations = documentSnapshot.getBoolean("enable_animations");
                    if (enableAnimations != null) switchEnableAnimations.setChecked(enableAnimations);

                }
                applyingSettings = false;
                setSettingsControlsEnabled(true);
            })
            .addOnFailureListener(e -> {
                applyingSettings = false;
                setSettingsControlsEnabled(true);
            });
    }

    private void setSettingsControlsEnabled(boolean enabled) {
        switchDarkMode.setEnabled(enabled);
        switchAutoSave.setEnabled(enabled);
        switchShowComplexity.setEnabled(enabled);
        switchEnableAnimations.setEnabled(enabled);
        spinnerTheme.setEnabled(enabled);
        spinnerFontSize.setEnabled(enabled);
        spinnerDefaultLanguage.setEnabled(enabled);
    }

    private void loadDefaultSettings() {
        android.content.SharedPreferences local = AccountPreferences.get(this, "dsa_local_settings");
        applyingSettings = true;
        String theme = local.getString("theme", "System Default");
        setSpinnerSelection(spinnerTheme, theme);
        switchDarkMode.setChecked("Dark".equals(theme));
        setSpinnerSelection(spinnerFontSize, local.getString("font_size", "Medium"));
        switchAutoSave.setChecked(local.getBoolean("auto_save", true));
        setSpinnerSelection(spinnerDefaultLanguage, local.getString("default_language", "Java"));
        switchShowComplexity.setChecked(local.getBoolean("show_complexity", true));
        switchEnableAnimations.setChecked(local.getBoolean("enable_animations", true));
        switchNotifications.setChecked(false);
        applyTheme(theme);
        applyingSettings = false;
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
        storeLocalSetting(key, value);
        String userId = auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
        if (userId == null) return;
        Map<String, Object> update = new HashMap<>();
        update.put(key, value);
        db.collection("users").document(userId).collection("settings")
                .document("dsa_settings").set(update, SetOptions.merge());
    }

    private void storeLocalSetting(String key, Object value) {
        android.content.SharedPreferences.Editor local = AccountPreferences.get(this, "dsa_local_settings").edit();
        if (value instanceof Boolean) local.putBoolean(key, (Boolean) value);
        else local.putString(key, String.valueOf(value));
        local.apply();
    }

    private void applyTheme(String theme) {
        String normalized = theme == null ? "system default" : theme.toLowerCase(java.util.Locale.ROOT);
        int mode = "dark".equals(normalized) ? AppCompatDelegate.MODE_NIGHT_YES
                : "light".equals(normalized) ? AppCompatDelegate.MODE_NIGHT_NO
                : AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;
        AccountPreferences.get(this, "dsa_local_settings").edit().putString("theme", theme).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private void resetProgress() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reset Progress")
            .setMessage("Are you sure you want to reset all your DSA progress? This cannot be undone.")
            .setPositiveButton("Reset", (dialog, which) -> {
                // Reset progress in database
                String userId = auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
                if (userId == null) {
                    Toast.makeText(this, "Sign in to reset cloud progress", Toast.LENGTH_SHORT).show();
                    return;
                }
                db.collection("users").document(userId).collection("dsa_progress").get()
                        .addOnSuccessListener(progress -> db.collection("users").document(userId)
                                .collection("dsa_submissions").get()
                                .addOnSuccessListener(submissions -> deleteProgressDocuments(progress, submissions))
                                .addOnFailureListener(error -> Toast.makeText(this,
                                        "Could not load submissions: " + error.getMessage(), Toast.LENGTH_LONG).show()))
                        .addOnFailureListener(error -> Toast.makeText(this,
                                "Could not load progress: " + error.getMessage(), Toast.LENGTH_LONG).show());
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteProgressDocuments(QuerySnapshot progress, QuerySnapshot submissions) {
        java.util.List<com.google.firebase.firestore.DocumentReference> references = new java.util.ArrayList<>();
        for (com.google.firebase.firestore.DocumentSnapshot document : progress.getDocuments()) {
            references.add(document.getReference());
        }
        for (com.google.firebase.firestore.DocumentSnapshot document : submissions.getDocuments()) {
            references.add(document.getReference());
        }
        deleteProgressBatch(references, 0);
    }

    private void deleteProgressBatch(java.util.List<com.google.firebase.firestore.DocumentReference> references,
                                     int startIndex) {
        if (startIndex >= references.size()) {
            Toast.makeText(this, "Progress and submission history reset", Toast.LENGTH_SHORT).show();
            return;
        }
        int endIndex = Math.min(startIndex + 450, references.size());
        com.google.firebase.firestore.WriteBatch batch = db.batch();
        for (int i = startIndex; i < endIndex; i++) batch.delete(references.get(i));
        batch.commit().addOnSuccessListener(unused -> deleteProgressBatch(references, endIndex))
                .addOnFailureListener(error -> Toast.makeText(this,
                        "Could not reset data: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void exportData() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Export Data")
            .setMessage("Save a JSON copy of your DSA progress, submissions, and bookmarks?")
            .setPositiveButton("Export", (dialog, which) -> {
                if (auth.getCurrentUser() == null) {
                    Toast.makeText(this, "Sign in to export your cloud data", Toast.LENGTH_SHORT).show();
                    return;
                }
                exportDocumentLauncher.launch("CodeDeeply-DSA-Export.json");
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void exportUserData(Uri destination) {
        String userId = auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
        if (userId == null) return;
        com.google.firebase.firestore.CollectionReference user = db.collection("users").document(userId).collection("dsa_progress");
        user.get().addOnSuccessListener(progress -> db.collection("users").document(userId)
                .collection("dsa_submissions").get()
                .addOnSuccessListener(submissions -> db.collection("users").document(userId)
                        .collection("bookmarks").get()
                        .addOnSuccessListener(bookmarks -> db.collection("users").document(userId)
                                .collection("problem_notes").get()
                                .addOnSuccessListener(notes -> writeExportFile(destination, userId,
                                        progress, submissions, bookmarks, notes))
                                .addOnFailureListener(error -> showExportError(error.getMessage())))
                        .addOnFailureListener(error -> showExportError(error.getMessage())))
                .addOnFailureListener(error -> showExportError(error.getMessage())))
                .addOnFailureListener(error -> showExportError(error.getMessage()));
    }

    private void writeExportFile(Uri destination, String userId, QuerySnapshot progress,
                                 QuerySnapshot submissions, QuerySnapshot bookmarks, QuerySnapshot notesSnapshot) {
        try {
            JSONObject export = new JSONObject();
            export.put("userId", userId);
            export.put("exportedAt", new java.util.Date().toString());
            export.put("dsa_progress", snapshotToJson(progress));
            export.put("dsa_submissions", snapshotToJson(submissions));
            export.put("bookmarks", snapshotToJson(bookmarks));
            export.put("problem_notes", snapshotToJson(notesSnapshot));
            try (OutputStream stream = getContentResolver().openOutputStream(destination, "wt")) {
                if (stream == null) throw new java.io.IOException("Could not open the selected file");
                stream.write(export.toString(2).getBytes(StandardCharsets.UTF_8));
            }
            Toast.makeText(this, "DSA data exported", Toast.LENGTH_SHORT).show();
        } catch (Exception error) {
            showExportError(error.getMessage());
        }
    }

    private JSONArray snapshotToJson(QuerySnapshot snapshot) throws org.json.JSONException {
        JSONArray rows = new JSONArray();
        for (com.google.firebase.firestore.DocumentSnapshot document : snapshot.getDocuments()) {
            JSONObject row = new JSONObject(document.getData() == null
                    ? Collections.emptyMap() : document.getData());
            row.put("_id", document.getId());
            rows.put(row);
        }
        return rows;
    }

    private void showExportError(String message) {
        Toast.makeText(this, "Export failed: " + message, Toast.LENGTH_LONG).show();
    }

    private void clearCache() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Clear Cache")
            .setMessage("Clear cached problems and solutions?")
            .setPositiveButton("Clear", (dialog, which) -> {
                boolean cleared = clearDirectoryContents(getCacheDir());
                Toast.makeText(this, cleared ? "App cache cleared" : "Some cache files could not be cleared",
                        cleared ? Toast.LENGTH_SHORT : Toast.LENGTH_LONG).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private boolean clearDirectoryContents(java.io.File directory) {
        java.io.File[] children = directory.listFiles();
        if (children == null) return true;
        boolean success = true;
        for (java.io.File child : children) {
            if (child.isDirectory() && !clearDirectoryContents(child)) success = false;
            if (!child.delete()) success = false;
        }
        return success;
    }

    // Inner Settings Fragment (if using PreferenceFragmentCompat)
    public static class DSASettingsFragment extends PreferenceFragmentCompat {
        @Override
        public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
            setPreferencesFromResource(R.xml.dsa_preferences, rootKey);
        }
    }
}
