package com.example.codedeeply.dsa.execution;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashSet;
import java.util.Set;

/** Device-local source of truth for solved state; cloud sync is an optional backup. */
public final class DsaProgressStore {
    private static final String SOLVED_PREFIX = "solved_";
    private static final String ATTEMPTS_PREFIX = "attempts_";
    private static final String SUCCESS_PREFIX = "successes_";

    private DsaProgressStore() {}

    public static void recordSubmission(Context context, String problemId, boolean accepted) {
        if (problemId == null || problemId.trim().isEmpty()) return;
        SharedPreferences preferences = preferences(context);
        SharedPreferences.Editor editor = preferences.edit();
        String attemptsKey = ATTEMPTS_PREFIX + problemId;
        editor.putInt(attemptsKey, preferences.getInt(attemptsKey, 0) + 1);
        if (accepted) {
            editor.putBoolean(SOLVED_PREFIX + problemId, true);
            String successesKey = SUCCESS_PREFIX + problemId;
            editor.putInt(successesKey, preferences.getInt(successesKey, 0) + 1);
        }
        editor.apply();
    }

    public static boolean isSolved(Context context, String problemId) {
        return problemId != null && preferences(context).getBoolean(SOLVED_PREFIX + problemId, false);
    }

    public static int getAttempts(Context context, String problemId) {
        return problemId == null ? 0 : preferences(context).getInt(ATTEMPTS_PREFIX + problemId, 0);
    }

    public static int getSuccessfulAttempts(Context context, String problemId) {
        if (problemId == null) return 0;
        SharedPreferences preferences = preferences(context);
        int recorded = preferences.getInt(SUCCESS_PREFIX + problemId, 0);
        // Migrate the original solved flag for users who completed problems before
        // successful-attempt counts were introduced.
        return recorded == 0 && preferences.getBoolean(SOLVED_PREFIX + problemId, false) ? 1 : recorded;
    }

    public static Set<String> getSolvedIds(Context context) {
        SharedPreferences preferences = preferences(context);
        Set<String> solved = new HashSet<>();
        for (String key : preferences.getAll().keySet()) {
            if (key.startsWith(SOLVED_PREFIX) && preferences.getBoolean(key, false)) {
                solved.add(key.substring(SOLVED_PREFIX.length()));
            }
        }
        return solved;
    }

    public static void clear(Context context) {
        preferences(context).edit().clear().apply();
    }

    private static SharedPreferences preferences(Context context) {
        String userId = FirebaseAuth.getInstance().getCurrentUser() == null
                ? "guest" : FirebaseAuth.getInstance().getCurrentUser().getUid();
        return context.getApplicationContext().getSharedPreferences("dsa_local_progress_" + userId, Context.MODE_PRIVATE);
    }
}
