package com.example.codedeeply.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

public class AppPreferences {

    private static AppPreferences instance;
    private SharedPreferences preferences;

    private AppPreferences(Context context) {
        preferences = PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static synchronized AppPreferences getInstance(Context context) {
        if (instance == null) {
            instance = new AppPreferences(context.getApplicationContext());
        }
        return instance;
    }

    // User Preferences
    public void setUserLoggedIn(boolean loggedIn) {
        preferences.edit().putBoolean("is_logged_in", loggedIn).apply();
    }

    public boolean isUserLoggedIn() {
        return preferences.getBoolean("is_logged_in", false);
    }



    public void setUserName(String userName) {
        preferences.edit().putString(Constants.PREF_USER_NAME, userName).apply();
    }

    public String getUserName() {
        return preferences.getString(Constants.PREF_USER_NAME, "Guest");
    }

    public void setUserEmail(String email) {
        preferences.edit().putString(Constants.PREF_USER_EMAIL, email).apply();
    }

    public String getUserEmail() {
        return preferences.getString(Constants.PREF_USER_EMAIL, "");
    }






    // Progress Tracking
    public void setLanguageProgress(String language, int progress) {
        preferences.edit().putInt("progress_" + language.toLowerCase(), progress).apply();
    }

    public int getLanguageProgress(String language) {
        return preferences.getInt("progress_" + language.toLowerCase(), 0);
    }

    public void setLastOpenedLanguage(String language) {
        preferences.edit().putString("last_language", language).apply();
    }

    public String getLastOpenedLanguage() {
        return preferences.getString("last_language", "python");
    }

    // Clear all preferences
    public void clearAll() {
        preferences.edit().clear().apply();
    }

    // Clear only user data
    public void clearUserData() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove("is_logged_in");

        editor.remove(Constants.PREF_USER_NAME);
        editor.remove(Constants.PREF_USER_EMAIL);
        editor.apply();
    }
}
