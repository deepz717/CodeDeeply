package com.example.codedeeply.dsa;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.codedeeply.dsa.navigation.DsaNavigationHelper;

/** Compatibility route that opens a problem's solution in the canonical DSA editor. */
public class DSASolutionActivity extends AppCompatActivity {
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
        DsaNavigationHelper.openSolutionActivity(this, problemId, title);
        finish();
    }
}
