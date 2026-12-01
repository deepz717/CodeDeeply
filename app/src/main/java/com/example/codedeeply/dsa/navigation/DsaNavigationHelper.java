// DSA/DsaNavigationHelper.java
package com.example.codedeeply.dsa.navigation;

import android.content.Context;
import com.example.codedeeply.navigation.AppNavigator;

/** Compatibility facade for older DSA screens; new route logic lives in AppNavigator. */
public class DsaNavigationHelper {

    public static void openTopicActivity(Context context, String topicId, String topicName) {
        AppNavigator.openDsaTopic(context, topicId, topicName);
    }

    public static void openProblemActivity(Context context, String problemId, String problemTitle) {
        AppNavigator.openDsaProblem(context, problemId, problemTitle);
    }

    public static void openSolutionActivity(Context context, String problemId, String problemTitle) {
        AppNavigator.openDsaProblem(context, problemId, problemTitle, true);
    }

    public static void openPracticeActivity(Context context, String topicId, String topicName) {
        AppNavigator.openDsaPractice(context, topicId, topicName);
    }

    public static void openVisualizerActivity(Context context, String dataType) {
        AppNavigator.openVisualizer(context, dataType);
    }
}
