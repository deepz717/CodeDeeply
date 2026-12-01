package com.example.codedeeply.navigation;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;

import com.example.codedeeply.R;
import com.example.codedeeply.auth.LoginActivity;
import com.example.codedeeply.compiler.CompilerActivity;
import com.example.codedeeply.util.AccountPreferences;
import com.example.codedeeply.dsa.DSAHomeActivity;
import com.example.codedeeply.dsa.DSAPracticeActivity;
import com.example.codedeeply.dsa.DSASpecificCompilerActivity;
import com.example.codedeeply.dsa.DSATopicActivity;
import com.example.codedeeply.dsa.VisualizerActivity;
import com.example.codedeeply.home.HomeActivity;
import com.example.codedeeply.home.LanguageDetailActivity;
import com.example.codedeeply.quiz.QuizActivity;
import com.example.codedeeply.webbuilder.ProjectManagerActivity;
import com.example.codedeeply.webbuilder.WebBuilderActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

/**
 * One place for screen routes and intent keys. Activities keep UI logic; this class
 * only decides which screen opens and what data it needs.
 */
public final class AppNavigator {
    public static final String EXTRA_LANGUAGE = "language";
    public static final String EXTRA_LANGUAGE_ICON = "language_icon";
    public static final String EXTRA_EXAMPLE_CODE = "example_code";
    public static final String EXTRA_PROBLEM_ID = "problemId";
    public static final String EXTRA_PROBLEM_TITLE = "problemTitle";
    public static final String EXTRA_PROBLEM_NAME = "problemName";
    public static final String EXTRA_SHOW_SOLUTION = "show_solution";
    public static final String EXTRA_TOPIC_ID = "topicId";
    public static final String EXTRA_TOPIC_NAME = "topicName";
    public static final String EXTRA_DATA_TYPE = "dataType";
    public static final String EXTRA_PROJECT_NAME = "project_name";
    public static final String EXTRA_PROJECT_URI = "project_uri";
    public static final String EXTRA_FORCE_WORKSPACE_SELECTION = "force_workspace_selection";
    public static final String EXTRA_DISPLAY_NAME = "display_name";

    private static final int MAIN_ROUTE_FLAGS = Intent.FLAG_ACTIVITY_CLEAR_TOP
            | Intent.FLAG_ACTIVITY_SINGLE_TOP;

    private AppNavigator() {}

    /** Connects the five primary destinations shared by the Home, DSA, and Projects screens. */
    public static void connectMainNavigation(
            Activity activity, BottomNavigationView navigation, int selectedItemId) {
        if (navigation == null) return;
        navigation.setSelectedItemId(selectedItemId);
        navigation.setOnItemSelectedListener(item ->
                openMainDestination(activity, item.getItemId(), selectedItemId));
    }

    private static boolean openMainDestination(Activity activity, int destinationId, int currentId) {
        if (destinationId == currentId) return true;

        Intent intent;
        if (destinationId == R.id.nav_home) {
            intent = new Intent(activity, HomeActivity.class);
        } else if (destinationId == R.id.nav_dsa_home) {
            intent = new Intent(activity, DSAHomeActivity.class);
        } else if (destinationId == R.id.nav_web_builder) {
            intent = new Intent(activity, WebBuilderActivity.class);
        } else if (destinationId == R.id.nav_practice) {
            intent = new Intent(activity, CompilerActivity.class);
            SharedPreferences settings = AccountPreferences.get(activity, "dsa_local_settings");
            intent.putExtra(EXTRA_LANGUAGE, settings.getString("default_language", "Java"));
        } else if (destinationId == R.id.nav_quiz) {
            intent = new Intent(activity, QuizActivity.class);
            intent.putExtra(EXTRA_LANGUAGE, "General");
        } else {
            return false;
        }

        intent.addFlags(MAIN_ROUTE_FLAGS);
        activity.startActivity(intent);
        return true;
    }

    public static void openHome(Context context) {
        openRoot(context, new Intent(context, HomeActivity.class));
    }

    public static void openLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    public static void openAuthenticatedHome(Activity activity, String displayName) {
        Intent intent = new Intent(activity, HomeActivity.class);
        if (displayName != null && !displayName.trim().isEmpty()) {
            intent.putExtra(EXTRA_DISPLAY_NAME, displayName);
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }

    public static void logout(Activity activity) {
        FirebaseAuth.getInstance().signOut();
        openLogin(activity);
    }

    public static void openDsaHome(Context context) {
        openRoot(context, new Intent(context, DSAHomeActivity.class));
    }

    public static void openWebBuilder(Context context) {
        openRoot(context, new Intent(context, WebBuilderActivity.class));
    }

    public static void openLanguageDetail(Context context, String language, int iconResource) {
        Intent intent = new Intent(context, LanguageDetailActivity.class);
        intent.putExtra(EXTRA_LANGUAGE, language);
        intent.putExtra(EXTRA_LANGUAGE_ICON, iconResource);
        context.startActivity(intent);
    }

    public static void openTutorial(Context context, String language) {
        Intent intent = new Intent(context, com.example.codedeeply.tutorial.TutorialActivity.class);
        intent.putExtra(EXTRA_LANGUAGE, language);
        context.startActivity(intent);
    }

    public static void openCompiler(Context context, String language, String exampleCode) {
        Intent intent = new Intent(context, CompilerActivity.class);
        if (language != null) intent.putExtra(EXTRA_LANGUAGE, language);
        if (exampleCode != null) intent.putExtra(EXTRA_EXAMPLE_CODE, exampleCode);
        context.startActivity(intent);
    }

    public static void openQuiz(Context context, String language) {
        Intent intent = new Intent(context, QuizActivity.class);
        intent.putExtra(EXTRA_LANGUAGE, language == null ? "General" : language);
        context.startActivity(intent);
    }

    public static void openDsaTopic(Context context, String topicId, String topicName) {
        Intent intent = new Intent(context, DSATopicActivity.class);
        intent.putExtra(EXTRA_TOPIC_ID, topicId);
        intent.putExtra(EXTRA_TOPIC_NAME, topicName);
        context.startActivity(intent);
    }

    public static void openDsaProblem(Context context, String problemId, String title) {
        openDsaProblem(context, problemId, title, false);
    }

    public static void openDsaProblem(Context context, String problemId, String title, boolean showSolution) {
        Intent intent = new Intent(context, DSASpecificCompilerActivity.class);
        intent.putExtra(EXTRA_PROBLEM_ID, problemId);
        intent.putExtra(EXTRA_PROBLEM_TITLE, title);
        intent.putExtra(EXTRA_SHOW_SOLUTION, showSolution);
        context.startActivity(intent);
    }

    public static void openDsaPractice(Context context, String topicId, String topicName) {
        Intent intent = new Intent(context, DSAPracticeActivity.class);
        intent.putExtra(EXTRA_TOPIC_ID, topicId);
        intent.putExtra(EXTRA_TOPIC_NAME, topicName);
        context.startActivity(intent);
    }

    public static void openVisualizer(Context context, String dataType) {
        Intent intent = new Intent(context, VisualizerActivity.class);
        intent.putExtra(EXTRA_DATA_TYPE, dataType);
        context.startActivity(intent);
    }

    public static void openWorkspaceSetup(Activity activity, boolean forceSelection) {
        Intent intent = new Intent(activity, com.example.codedeeply.webbuilder.WorkspaceSetupActivity.class);
        intent.putExtra(EXTRA_FORCE_WORKSPACE_SELECTION, forceSelection);
        activity.startActivity(intent);
    }

    public static void openProject(Context context, String name, String uri) {
        Intent intent = new Intent(context, ProjectManagerActivity.class);
        intent.putExtra(EXTRA_PROJECT_NAME, name);
        intent.putExtra(EXTRA_PROJECT_URI, uri);
        context.startActivity(intent);
    }

    private static void openRoot(Context context, Intent intent) {
        intent.addFlags(MAIN_ROUTE_FLAGS);
        context.startActivity(intent);
    }
}
