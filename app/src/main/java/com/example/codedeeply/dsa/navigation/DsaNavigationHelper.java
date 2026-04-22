// DSA/DsaNavigationHelper.java
package com.example.codedeeply.dsa.navigation;

import android.content.Context;
import android.content.Intent;
import com.example.codedeeply.dsa.*;

public class DsaNavigationHelper {

    public static void openTopicActivity(Context context, String topicId, String topicName) {
        Intent intent = new Intent(context, DSATopicActivity.class);
        intent.putExtra("topicId", topicId);
        intent.putExtra("topicName", topicName);
        context.startActivity(intent);
    }

    public static void openProblemActivity(Context context, String problemId, String problemTitle) {
        Intent intent = new Intent(context, DSASpecificCompilerActivity.class);
        intent.putExtra("problemId", problemId);
        intent.putExtra("problemTitle", problemTitle);
        context.startActivity(intent);
    }

    public static void openPracticeActivity(Context context, String topicId, String topicName) {
        Intent intent = new Intent(context, DSAPracticeActivity.class);
        intent.putExtra("topicId", topicId);
        intent.putExtra("topicName", topicName);
        context.startActivity(intent);
    }

    public static void openVisualizerActivity(Context context, String dataType) {
        Intent intent = new Intent(context, VisualizerActivity.class);
        intent.putExtra("dataType", dataType);
        context.startActivity(intent);
    }
}
