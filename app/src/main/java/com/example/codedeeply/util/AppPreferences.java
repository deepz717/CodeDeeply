package com.example.codedeeply.util;

import android.content.Context;
import android.content.SharedPreferences;

public class AppPreferences {

    private static AppPreferences instance;
    private SharedPreferences preferences;

    private AppPreferences(Context context) {
        preferences = AccountPreferences.get(context, "app_preferences");
    }

    public static synchronized AppPreferences getInstance(Context context) {
        // Resolve the active UID on every access so signing out and switching
        // accounts cannot keep a stale preferences object alive.
        instance = new AppPreferences(context.getApplicationContext());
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
        preferences.edit().putInt("progress_" + normalizeLanguage(language), progress).apply();
    }

    public int getLanguageProgress(String language) {
        return preferences.getInt("progress_" + normalizeLanguage(language), 0);
    }

    public void setTutorialCompleted(String language, boolean completed) {
        preferences.edit().putBoolean("tutorial_completed_" + normalizeLanguage(language), completed).apply();
        refreshLanguageProgress(language);
    }

    public boolean isTutorialCompleted(String language) {
        return preferences.getBoolean("tutorial_completed_" + normalizeLanguage(language), false);
    }

    public void setQuizCompleted(String language, boolean completed) {
        preferences.edit().putBoolean("quiz_completed_" + normalizeLanguage(language), completed).apply();
        refreshLanguageProgress(language);
    }

    public boolean isQuizCompleted(String language) {
        return preferences.getBoolean("quiz_completed_" + normalizeLanguage(language), false);
    }

    private void refreshLanguageProgress(String language) {
        int completedModules = (isTutorialCompleted(language) ? 1 : 0)
                + (isQuizCompleted(language) ? 1 : 0);
        setLanguageProgress(language, completedModules * 50);
    }

    private String normalizeLanguage(String language) {
        return language == null ? "general" : language.trim().toLowerCase(java.util.Locale.ROOT);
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
