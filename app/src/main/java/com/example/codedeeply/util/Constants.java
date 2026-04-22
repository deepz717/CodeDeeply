package com.example.codedeeply.util;

public class Constants {
    public static final String BASE_URL = "https://emkc.org/api/v2/piston/";

    // Intent extras
    public static final String EXTRA_LANGUAGE = "language";
    public static final String EXTRA_LANGUAGE_ICON = "language_icon";
    public static final String EXTRA_QUIZ_SCORE = "score";
    public static final String EXTRA_QUIZ_TOTAL = "total";

    // Shared Preferences
    public static final String PREF_NAME = "CodeDeeplyPrefs";
    public static final String PREF_USER_LOGGED_IN = "is_logged_in";
    public static final String PREF_USER_EMAIL = "user_email";
    public static final String PREF_USER_NAME = "user_name";

    // API Timeouts
    public static final int API_TIMEOUT = 30; // seconds

    // Supported languages
    public static final String[] SUPPORTED_LANGUAGES = {
        "python", "java", "javascript", "c", "c++", "html", "css"
    };
}
