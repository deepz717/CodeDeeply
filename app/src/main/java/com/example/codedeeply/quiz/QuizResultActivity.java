package com.example.codedeeply.quiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.compiler.CompilerActivity;
import com.example.codedeeply.home.HomeActivity;
import com.example.codedeeply.util.AppPreferences;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class QuizResultActivity extends AppCompatActivity {

    private TextView tvScore, tvMessage, tvDetails;
    private Button btnFinish, btnRetry, btnCompiler;
    private int score = 0, total = 0;
    private String language = "Programming";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz_result);

        // Get data from intent
        Intent intent = getIntent();
        if (intent != null) {
            score = intent.getIntExtra("score", 0);
            total = intent.getIntExtra("total", 1);
            language = intent.getStringExtra("language");
            if (language == null) {
                language = "Programming";
            }
        }

        initializeViews();
        displayResults();
        setupClickListeners();
        if (savedInstanceState == null) saveQuizResult();
    }

    private void initializeViews() {
        tvScore = findViewById(R.id.tvScore);
        tvMessage = findViewById(R.id.tvMessage);
        tvDetails = findViewById(R.id.tvDetails);
        btnFinish = findViewById(R.id.btnFinish);
        btnRetry = findViewById(R.id.btnRetry);
        btnCompiler = findViewById(R.id.btnCompiler);

        // Set title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quiz Results");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }

    private void displayResults() {
        if (total == 0) total = 1; // Avoid division by zero

        AppPreferences.getInstance(this).setQuizCompleted(language, true);
        double percentage = (score * 100.0) / total;

        // Display score
        tvScore.setText(String.format("%d/%d", score, total));

        // Display percentage
        tvDetails.setText(String.format("Score: %.1f%%", percentage));

        // Display motivational message
        String message;
        if (percentage >= 90) {
            message = "Excellent! 🎉 You're a " + language + " expert!";
        } else if (percentage >= 70) {
            message = "Great job! 👍 You have good " + language + " knowledge.";
        } else if (percentage >= 50) {
            message = "Good effort! 💪 Keep practicing " + language + ".";
        } else {
            message = "Keep learning! 📚 Review the " + language + " basics and try again.";
        }
        tvMessage.setText(message);

        // Add performance details
        String details = "\n\nPerformance Analysis:\n";
        details += "• Questions Answered: " + total + "\n";
        details += "• Correct Answers: " + score + "\n";
        details += "• Wrong Answers: " + (total - score) + "\n";
        details += "• Accuracy: " + String.format("%.1f%%", percentage) + "\n";

        if (percentage < 70) {
            details += "\n💡 Tip: Try the " + language + " tutorial for better understanding.";
        }

        tvDetails.append(details);
    }

    private void saveQuizResult() {
        if (total <= 0) return;
        com.google.firebase.auth.FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> result = new HashMap<>();
        result.put("language", language);
        result.put("score", Math.max(0, Math.min(score, total)));
        result.put("total", total);
        result.put("completedAt", FieldValue.serverTimestamp());

        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .collection("quiz_results").document(UUID.randomUUID().toString())
                .set(result)
                .addOnFailureListener(error -> android.util.Log.w("QuizResultActivity",
                        "Could not save quiz result to the signed-in account", error));
    }

    private void setupClickListeners() {
        btnFinish.setOnClickListener(v -> navigateToHome());

        btnRetry.setOnClickListener(v -> {
            // Go back to quiz with same language
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("language", language);
            startActivity(intent);
            finish();
        });

        btnCompiler.setOnClickListener(v -> {
            // Go to compiler with the language
            Intent intent = new Intent(this, CompilerActivity.class);
            intent.putExtra("language", language);
            startActivity(intent);
            finish();
        });
    }

    private void navigateToHome() {
        Intent intent = new Intent(this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        navigateToHome();
        return true;
    }
}
