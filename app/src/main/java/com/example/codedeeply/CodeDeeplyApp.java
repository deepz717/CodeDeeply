package com.example.codedeeply;

import android.app.Application;
import androidx.appcompat.app.AppCompatDelegate;
import com.example.codedeeply.util.AccountDataSync;
import com.example.codedeeply.util.AccountPreferences;
import com.google.firebase.FirebaseApp;

public class CodeDeeplyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        String theme = AccountPreferences.get(this, "dsa_local_settings")
                .getString("theme", "System Default");
        if ("Dark".equalsIgnoreCase(theme)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else if ("Light".equalsIgnoreCase(theme)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
        AccountDataSync.initialize(this);
    }
}
