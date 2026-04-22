package com.example.codedeeply;

import android.app.Application;
import com.google.firebase.FirebaseApp;

public class CodeDeeplyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Initialize Firebase
        FirebaseApp.initializeApp(this);
    }
}
