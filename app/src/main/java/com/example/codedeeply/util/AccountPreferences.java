package com.example.codedeeply.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import com.google.firebase.auth.FirebaseAuth;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/** SharedPreferences kept in a separate namespace for each signed-in account. */
public final class AccountPreferences {
    private static final String MIGRATION_FILE = "account_preference_migration";
    private static final String MIGRATION_OWNER = "legacy_data_owner_uid";

    private AccountPreferences() {}

    public static SharedPreferences get(Context context, String baseName) {
        Context app = context.getApplicationContext();
        String uid = currentUid();
        String scopedName = scopedName(baseName, uid);
        SharedPreferences scoped = app.getSharedPreferences(scopedName, Context.MODE_PRIVATE);
        if (uid != null) migrateLegacyForFirstAccount(app, baseName, uid, scoped);
        return scoped;
    }

    public static String scopedName(Context context, String baseName) {
        return scopedName(baseName, currentUid());
    }

    private static String scopedName(String baseName, String uid) {
        String account = uid == null ? "signed_out" : uid.replaceAll("[^A-Za-z0-9_-]", "_");
        return baseName + "_account_" + account;
    }

    private static String currentUid() {
        try {
            return FirebaseAuth.getInstance().getCurrentUser() == null
                    ? null : FirebaseAuth.getInstance().getCurrentUser().getUid();
        } catch (IllegalStateException notInitialized) {
            return null;
        }
    }

    private static synchronized void migrateLegacyForFirstAccount(
            Context context, String baseName, String uid, SharedPreferences scoped) {
        SharedPreferences migration = context.getSharedPreferences(MIGRATION_FILE, Context.MODE_PRIVATE);
        String owner = migration.getString(MIGRATION_OWNER, null);
        if (owner != null && !owner.equals(uid)) return;

        SharedPreferences legacy = legacyPreferences(context, baseName);
        Map<String, ?> values = legacy.getAll();
        if (values.isEmpty()) return;

        Map<String, ?> currentValues = scoped.getAll();
        SharedPreferences.Editor editor = scoped.edit();
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            if (!currentValues.containsKey(entry.getKey())) {
                putValue(editor, entry.getKey(), entry.getValue());
            }
        }
        editor.apply();

        if (owner == null) migration.edit().putString(MIGRATION_OWNER, uid).apply();
        // Remove the unscoped copy so a later account on this device cannot inherit it.
        legacy.edit().clear().apply();
    }

    private static SharedPreferences legacyPreferences(Context context, String baseName) {
        if ("app_preferences".equals(baseName)) {
            return PreferenceManager.getDefaultSharedPreferences(context);
        }
        return context.getSharedPreferences(baseName, Context.MODE_PRIVATE);
    }

    @SuppressWarnings("unchecked")
    private static void putValue(SharedPreferences.Editor editor, String key, Object value) {
        if (value instanceof String) editor.putString(key, (String) value);
        else if (value instanceof Boolean) editor.putBoolean(key, (Boolean) value);
        else if (value instanceof Integer) editor.putInt(key, (Integer) value);
        else if (value instanceof Long) editor.putLong(key, (Long) value);
        else if (value instanceof Float) editor.putFloat(key, (Float) value);
        else if (value instanceof Set) {
            Set<String> strings = new HashSet<>();
            for (Object item : (Set<?>) value) if (item instanceof String) strings.add((String) item);
            editor.putStringSet(key, strings);
        }
    }
}
