package com.example.codedeeply.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Syncs private app preferences and DSA drafts to the signed-in user's Firestore path. */
public final class AccountDataSync {
    private static final String TAG = "AccountDataSync";
    private static final String[] ACCOUNT_PREFERENCE_FILES = {
            "app_preferences",
            "dsa_local_settings",
            "dsa_progress",
            "dsa_prefs",
            "language_favorites"
    };

    private static AccountDataSync instance;

    private final Context appContext;
    private final FirebaseAuth auth;
    private final FirebaseFirestore firestore;
    private final Map<String, SharedPreferences> preferenceFiles = new LinkedHashMap<>();
    private final Map<String, SharedPreferences.OnSharedPreferenceChangeListener> listeners = new HashMap<>();
    private final Set<String> loadingFiles = new LinkedHashSet<>();
    private final Set<String> readyFiles = new LinkedHashSet<>();
    private SharedPreferences codeDraftPreferences;
    private SharedPreferences.OnSharedPreferenceChangeListener codeDraftListener;
    private boolean codeDraftsLoading;
    private boolean codeDraftsReady;
    private String activeUid;

    private final FirebaseAuth.AuthStateListener authStateListener = firebaseAuth -> {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) stopForSignedOutUser();
        else startForUser(user.getUid());
    };

    private AccountDataSync(Context context) {
        appContext = context.getApplicationContext();
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
    }

    public static synchronized void initialize(Context context) {
        if (instance == null) {
            instance = new AccountDataSync(context);
            instance.auth.addAuthStateListener(instance.authStateListener);
        } else {
            instance.startForCurrentUser();
        }
    }

    /** Retry any first-load reads that could not finish while the device was offline. */
    public static synchronized void syncNow(Context context) {
        initialize(context);
        if (instance != null) instance.startForCurrentUser();
    }

    private synchronized void startForCurrentUser() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            stopForSignedOutUser();
            return;
        }
        startForUser(user.getUid());
    }

    private synchronized void startForUser(String uid) {
        if (uid == null || uid.trim().isEmpty()) return;
        if (!uid.equals(activeUid)) {
            unbindPreferences();
            activeUid = uid;
            for (String baseName : ACCOUNT_PREFERENCE_FILES) {
                String scopedName = AccountPreferences.scopedName(appContext, baseName);
                bindPreference("pref_" + baseName, AccountPreferences.get(appContext, baseName),
                        scopedName);
            }

            String progressFile = "dsa_local_progress_" + uid;
            bindPreference("pref_dsa_local_progress", appContext.getSharedPreferences(
                    progressFile, Context.MODE_PRIVATE), progressFile);

            codeDraftPreferences = AccountPreferences.get(appContext, "dsa_code_drafts");
            codeDraftListener = (preferences, key) -> {
                if (codeDraftsReady) syncCodeDraftChange(key);
            };
            codeDraftPreferences.registerOnSharedPreferenceChangeListener(codeDraftListener);
        }

        for (String preferenceId : preferenceFiles.keySet()) {
            if (!readyFiles.contains(preferenceId) && !loadingFiles.contains(preferenceId)) {
                loadPreferenceFromCloud(preferenceId);
            } else if (readyFiles.contains(preferenceId)) {
                writePreferenceToCloud(preferenceId);
            }
        }
        if (!codeDraftsReady && !codeDraftsLoading) loadCodeDraftsFromCloud();
    }

    private void bindPreference(String preferenceId, SharedPreferences preferences, String documentId) {
        preferenceFiles.put(preferenceId, preferences);
        SharedPreferences.OnSharedPreferenceChangeListener listener =
                (changedPreferences, key) -> {
                    if (readyFiles.contains(preferenceId)) writePreferenceToCloud(preferenceId);
                };
        listeners.put(preferenceId, listener);
        preferences.registerOnSharedPreferenceChangeListener(listener);
        documentIds.put(preferenceId, documentId);
    }

    private final Map<String, String> documentIds = new HashMap<>();

    private DocumentReference stateDocument(String preferenceId) {
        return stateDocumentFor(activeUid, preferenceId);
    }

    private DocumentReference stateDocumentFor(String uid, String preferenceId) {
        return firestore.collection("users").document(uid)
                .collection("app_state").document(documentIds.get(preferenceId));
    }

    private void loadPreferenceFromCloud(String preferenceId) {
        if (activeUid == null) return;
        String loadingUid = activeUid;
        DocumentReference stateDoc = stateDocumentFor(loadingUid, preferenceId);
        loadingFiles.add(preferenceId);
        SharedPreferences preferences = preferenceFiles.get(preferenceId);
        stateDoc.get().addOnCompleteListener(task -> {
            if (!loadingUid.equals(activeUid)) return;
            if (!task.isSuccessful() || task.getResult() == null) {
                loadingFiles.remove(preferenceId);
                Log.w(TAG, "Could not load " + preferenceId + " from Firestore", task.getException());
                return;
            }

            Map<String, Object> local = encodePreferences(preferences.getAll());
            Map<String, Object> merged = new LinkedHashMap<>();
            DocumentSnapshot remote = task.getResult();
            Object remoteValues = remote.get("values");
            if (remoteValues instanceof Map) {
                for (Map.Entry<?, ?> entry : ((Map<?, ?>) remoteValues).entrySet()) {
                    if (entry.getKey() instanceof String && entry.getValue() instanceof Map) {
                        merged.put((String) entry.getKey(), entry.getValue());
                    }
                }
            }
            // Keep this device's unsynced edits and restore cloud-only values onto a new device.
            merged.putAll(local);
            applyPreferences(preferences, merged);

            Map<String, Object> payload = new HashMap<>();
            payload.put("values", merged);
            payload.put("updatedAt", FieldValue.serverTimestamp());
            stateDoc.set(payload, SetOptions.mergeFields("values", "updatedAt"))
                    .addOnCompleteListener(write -> {
                        if (!loadingUid.equals(activeUid)) return;
                        loadingFiles.remove(preferenceId);
                        readyFiles.add(preferenceId);
                        if (!write.isSuccessful()) {
                            Log.w(TAG, "Could not save " + preferenceId + " to Firestore", write.getException());
                        }
                    });
        });
    }

    private void writePreferenceToCloud(String preferenceId) {
        if (activeUid == null || !readyFiles.contains(preferenceId)) return;
        String uid = activeUid;
        Map<String, Object> document = new HashMap<>();
        document.put("values", encodePreferences(preferenceFiles.get(preferenceId).getAll()));
        document.put("updatedAt", FieldValue.serverTimestamp());
        stateDocumentFor(uid, preferenceId).set(document, SetOptions.mergeFields("values", "updatedAt"))
                .addOnFailureListener(error -> Log.w(TAG, "Could not save " + preferenceId + " to Firestore", error));
    }

    private void loadCodeDraftsFromCloud() {
        if (activeUid == null || codeDraftPreferences == null) return;
        String loadingUid = activeUid;
        SharedPreferences loadingPreferences = codeDraftPreferences;
        codeDraftsLoading = true;
        firestore.collection("users").document(loadingUid).collection("dsa_code_drafts")
                .get().addOnCompleteListener(task -> {
                    if (!loadingUid.equals(activeUid) || loadingPreferences != codeDraftPreferences) return;
                    codeDraftsLoading = false;
                    if (!task.isSuccessful() || task.getResult() == null) {
                        Log.w(TAG, "Could not load DSA drafts from Firestore", task.getException());
                        return;
                    }

                    Map<String, String> merged = new LinkedHashMap<>();
                    Map<String, String> remoteCodes = new HashMap<>();
                    for (DocumentSnapshot document : task.getResult().getDocuments()) {
                        String key = document.getString("key");
                        String code = document.getString("code");
                        if (key != null && code != null) {
                            remoteCodes.put(key, code);
                            merged.put(key, code);
                        }
                    }
                    Map<String, ?> local = loadingPreferences.getAll();
                    for (Map.Entry<String, ?> entry : local.entrySet()) {
                        if (entry.getValue() instanceof String) {
                            merged.put(entry.getKey(), (String) entry.getValue());
                        }
                    }
                    applyCodeDrafts(loadingPreferences, merged);
                    codeDraftsReady = true;
                    syncCodeDraftSnapshot(loadingUid, merged, remoteCodes);
                });
    }

    private void applyCodeDrafts(SharedPreferences preferences, Map<String, String> drafts) {
        SharedPreferences.Editor editor = preferences.edit().clear();
        for (Map.Entry<String, String> entry : drafts.entrySet()) {
            editor.putString(entry.getKey(), entry.getValue());
        }
        editor.apply();
    }

    private void syncCodeDraftSnapshot(String uid, Map<String, String> merged, Map<String, String> remoteCodes) {
        List<Map.Entry<String, String>> changed = new ArrayList<>();
        for (Map.Entry<String, String> entry : merged.entrySet()) {
            if (!entry.getValue().equals(remoteCodes.get(entry.getKey()))) changed.add(entry);
        }
        writeDraftBatch(uid, changed, 0);
    }

    private void writeDraftBatch(String uid, List<Map.Entry<String, String>> changes, int start) {
        if (start >= changes.size()) return;
        int end = Math.min(start + 450, changes.size());
        WriteBatch batch = firestore.batch();
        for (int i = start; i < end; i++) {
            Map.Entry<String, String> draft = changes.get(i);
            Map<String, Object> data = new HashMap<>();
            data.put("key", draft.getKey());
            data.put("code", draft.getValue());
            data.put("updatedAt", FieldValue.serverTimestamp());
            batch.set(codeDraftDocument(uid, draft.getKey()), data, SetOptions.merge());
        }
        batch.commit().addOnSuccessListener(unused -> writeDraftBatch(uid, changes, end))
                .addOnFailureListener(error -> Log.w(TAG, "Could not sync DSA draft batch", error));
    }

    private void syncCodeDraftChange(String key) {
        if (activeUid == null || codeDraftPreferences == null) return;
        String uid = activeUid;
        if (key == null) {
            firestore.collection("users").document(uid).collection("dsa_code_drafts")
                    .get().addOnSuccessListener(snapshot -> {
                        WriteBatch batch = firestore.batch();
                        for (DocumentSnapshot document : snapshot.getDocuments()) batch.delete(document.getReference());
                        batch.commit().addOnFailureListener(error -> Log.w(TAG, "Could not clear DSA drafts", error));
                    }).addOnFailureListener(error -> Log.w(TAG, "Could not load DSA drafts for clearing", error));
            return;
        }
        Object value = codeDraftPreferences.getAll().get(key);
        DocumentReference draft = codeDraftDocument(uid, key);
        if (!(value instanceof String)) {
            draft.delete().addOnFailureListener(error -> Log.w(TAG, "Could not delete DSA draft", error));
            return;
        }
        Map<String, Object> data = new HashMap<>();
        data.put("key", key);
        data.put("code", value);
        data.put("updatedAt", FieldValue.serverTimestamp());
        draft.set(data, SetOptions.merge())
                .addOnFailureListener(error -> Log.w(TAG, "Could not save DSA draft", error));
    }

    private DocumentReference codeDraftDocument(String uid, String key) {
        String documentId = Base64.encodeToString(key.getBytes(StandardCharsets.UTF_8),
                Base64.URL_SAFE | Base64.NO_PADDING | Base64.NO_WRAP);
        return firestore.collection("users").document(uid)
                .collection("dsa_code_drafts").document(documentId);
    }

    private static Map<String, Object> encodePreferences(Map<String, ?> values) {
        Map<String, Object> encoded = new LinkedHashMap<>();
        for (Map.Entry<String, ?> entry : values.entrySet()) {
            Object value = encodeValue(entry.getValue());
            if (value != null) encoded.put(entry.getKey(), value);
        }
        return encoded;
    }

    private static Object encodeValue(Object value) {
        if (value instanceof String) return typedValue("string", value);
        if (value instanceof Boolean) return typedValue("boolean", value);
        if (value instanceof Integer) return typedValue("int", ((Integer) value).longValue());
        if (value instanceof Long) return typedValue("long", value);
        if (value instanceof Float) return typedValue("float", ((Float) value).doubleValue());
        if (value instanceof Set) {
            List<String> strings = new ArrayList<>();
            for (Object item : (Set<?>) value) if (item instanceof String) strings.add((String) item);
            Collections.sort(strings);
            return typedValue("string_set", strings);
        }
        return null;
    }

    private static Map<String, Object> typedValue(String type, Object value) {
        Map<String, Object> typed = new HashMap<>();
        typed.put("type", type);
        typed.put("value", value);
        return typed;
    }

    private static void applyPreferences(SharedPreferences preferences, Map<String, Object> values) {
        SharedPreferences.Editor editor = preferences.edit().clear();
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            if (!(entry.getValue() instanceof Map)) continue;
            Map<?, ?> typed = (Map<?, ?>) entry.getValue();
            Object typeValue = typed.get("type");
            Object value = typed.get("value");
            if (!(typeValue instanceof String) || value == null) continue;
            switch ((String) typeValue) {
                case "string":
                    if (value instanceof String) editor.putString(entry.getKey(), (String) value);
                    break;
                case "boolean":
                    if (value instanceof Boolean) editor.putBoolean(entry.getKey(), (Boolean) value);
                    break;
                case "int":
                    if (value instanceof Number) editor.putInt(entry.getKey(), ((Number) value).intValue());
                    break;
                case "long":
                    if (value instanceof Number) editor.putLong(entry.getKey(), ((Number) value).longValue());
                    break;
                case "float":
                    if (value instanceof Number) editor.putFloat(entry.getKey(), ((Number) value).floatValue());
                    break;
                case "string_set":
                    if (value instanceof List) {
                        Set<String> strings = new LinkedHashSet<>();
                        for (Object item : (List<?>) value) if (item instanceof String) strings.add((String) item);
                        editor.putStringSet(entry.getKey(), strings);
                    }
                    break;
            }
        }
        editor.apply();
    }

    private synchronized void stopForSignedOutUser() {
        unbindPreferences();
        activeUid = null;
    }

    private void unbindPreferences() {
        for (Map.Entry<String, SharedPreferences.OnSharedPreferenceChangeListener> entry : listeners.entrySet()) {
            SharedPreferences preferences = preferenceFiles.get(entry.getKey());
            if (preferences != null) preferences.unregisterOnSharedPreferenceChangeListener(entry.getValue());
        }
        if (codeDraftPreferences != null && codeDraftListener != null) {
            codeDraftPreferences.unregisterOnSharedPreferenceChangeListener(codeDraftListener);
        }
        preferenceFiles.clear();
        listeners.clear();
        documentIds.clear();
        loadingFiles.clear();
        readyFiles.clear();
        codeDraftPreferences = null;
        codeDraftListener = null;
        codeDraftsLoading = false;
        codeDraftsReady = false;
    }
}
