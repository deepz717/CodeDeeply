package com.example.codedeeply.home;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Help & Support");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView helpText = findViewById(R.id.tvHelpContent);
        helpText.setText(getHelpContent());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private String getHelpContent() {
        return "CodeDeeply - Help & Support\n\n" +
            "1. Getting Started:\n" +
            "   • Select a programming language from the home screen\n" +
            "   • Use the tutorial to learn basics\n" +
            "   • Practice in the compiler\n" +
            "   • Test your knowledge with quizzes\n\n" +
            "2. Features:\n" +
            "   • Code Compiler: Write and execute code in multiple languages\n" +
            "   • Interactive Tutorials: Step-by-step learning\n" +
            "   • Quizzes: Test your knowledge\n" +
            "   • Progress Tracking: Monitor your learning journey\n\n" +
            "3. Troubleshooting:\n" +
            "   • Code not running? Check internet connection\n" +
            "   • Quiz not loading? Restart the app\n" +
            "   • Account issues? Contact support\n\n" +
            "Contact Support: support@codedeeply.com";
    }
}
