package com.example.codedeeply.dsa;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.codedeeply.dsa.navigation.DsaNavigationHelper;

/**
 * Legacy route kept for saved links and older callers. All DSA editing and judging now
 * happens in DSASpecificCompilerActivity so that every problem has the same behavior.
 */
public class DSAProblemActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String problemId = getIntent().getStringExtra("problemId");
        String title = getIntent().getStringExtra("problemTitle");
        if (problemId == null || problemId.trim().isEmpty()) {
            Toast.makeText(this, "Choose a DSA problem first", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        DsaNavigationHelper.openProblemActivity(this, problemId, title);
        finish();
    }
}
