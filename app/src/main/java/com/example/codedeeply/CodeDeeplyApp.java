package com.example.codedeeply;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.firebase.FirebaseApp;

public class CodeDeeplyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        String theme = getSharedPreferences("dsa_local_settings", MODE_PRIVATE)
                .getString("theme", "System Default");
        if ("Dark".equalsIgnoreCase(theme)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if ("Light".equalsIgnoreCase(theme)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
    }
}
