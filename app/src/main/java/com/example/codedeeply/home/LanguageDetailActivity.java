package com.example.codedeeply.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.compiler.CompilerActivity;
import com.example.codedeeply.quiz.QuizActivity;
import com.example.codedeeply.tutorial.TutorialActivity;
import com.example.codedeeply.util.AppPreferences;
import com.google.firebase.firestore.FirebaseFirestore;

public class LanguageDetailActivity extends AppCompatActivity {

    private String languageName;
    private int languageIcon;
    private FirebaseFirestore db;
    private TextView titleTextView;
    private ImageView iconImageView;
    private TextView descriptionTextView;
    private TextView difficultyTextView;
    private TextView applicationsTextView;
    private ProgressBar progressBar;
    private Button tutorialButton;
    private Button compilerButton;
    private Button quizButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_language_detail);

        // Get language data from intent
        Intent intent = getIntent();
        languageName = intent.getStringExtra("language");
        languageIcon = intent.getIntExtra("language_icon", R.drawable.ic_code_generic);

        if (languageName == null) {
            finish();
            return;
        }

        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupToolbar();
        loadLanguageDetails();
        setupButtonListeners();
    }

    private void initializeViews() {
        titleTextView = findViewById(R.id.tvLanguageTitle);
        iconImageView = findViewById(R.id.ivLanguageIcon);
        descriptionTextView = findViewById(R.id.tvDescription);
        difficultyTextView = findViewById(R.id.tvDifficulty);
        applicationsTextView = findViewById(R.id.tvApplications);
        progressBar = findViewById(R.id.progressBar);
        tutorialButton = findViewById(R.id.btnTutorial);
        compilerButton = findViewById(R.id.btnCompiler);
        quizButton = findViewById(R.id.btnQuiz);

        // Set initial values
        titleTextView.setText(languageName);
        iconImageView.setImageResource(languageIcon);
    }

    private void setupToolbar() {
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(languageName);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setSubtitle("Learn & Practice");
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadLanguageDetails() {
        // Set language-specific details
        LanguageDetails details = getLanguageDetails(languageName);

        descriptionTextView.setText(details.description);
        difficultyTextView.setText("Difficulty: " + details.difficulty);
        applicationsTextView.setText("Applications: " + details.applications);

        // Load user progress from Firestore
        loadUserProgress();
    }

    private LanguageDetails getLanguageDetails(String language) {
        switch (language.toLowerCase()) {
            case "python":
                return new LanguageDetails(
                    "Python is a high-level, interpreted programming language known for its simplicity and readability.",
                    "Easy ★☆☆☆☆",
                    "Web Development, Data Science, AI/ML, Automation, Scripting"
                );
            case "java":
                return new LanguageDetails(
                    "Java is a class-based, object-oriented programming language designed to have as few implementation dependencies as possible.",
                    "Medium ★★☆☆☆",
                    "Android Apps, Enterprise Software, Web Applications, Big Data"
                );
            case "javascript":
                return new LanguageDetails(
                    "JavaScript is a scripting language that enables you to create dynamically updating content, control multimedia, animate images, and much more.",
                    "Medium ★★☆☆☆",
                    "Web Development, Frontend/Backend, Mobile Apps, Games"
                );
            case "c++":
                return new LanguageDetails(
                    "C++ is a general-purpose programming language created as an extension of the C programming language.",
                    "Hard ★★★☆☆",
                    "Game Development, Systems Programming, Embedded Systems, High-Performance Apps"
                );
            case "c":
                return new LanguageDetails(
                    "C is a general-purpose computer programming language supporting structured programming, lexical variable scope, and recursion.",
                    "Hard ★★★☆☆",
                    "Operating Systems, Embedded Systems, Compilers, System Software"
                );
            case "sql":
                return new LanguageDetails(
                    "SQL is the language used to define, query, and update relational databases. Practice runs in a temporary SQLite database on this device.",
                    "Easy ★☆☆☆☆",
                    "Data analysis, application backends, reporting, and database administration"
                );
            default:
                return new LanguageDetails(
                    "Programming language for various applications and use cases.",
                    "Varies",
                    "Multiple applications"
                );
        }
    }

    private void loadUserProgress() {
        int progress = AppPreferences.getInstance(this).getLanguageProgress(languageName);
        progressBar.setProgress(progress);

        TextView progressText = findViewById(R.id.tvProgress);
        progressText.setText("Your Progress: " + progress + "%");
    }

    private void setupButtonListeners() {
        tutorialButton.setOnClickListener(v -> openTutorial());
        compilerButton.setOnClickListener(v -> openCompiler());
        quizButton.setOnClickListener(v -> openQuiz());
    }

    private void openTutorial() {
        Intent intent = new Intent(this, TutorialActivity.class);
        intent.putExtra("language", languageName);
        startActivity(intent);
    }

    private void openCompiler() {
        Intent intent = new Intent(this, CompilerActivity.class);
        intent.putExtra("language", languageName);
        startActivity(intent);
    }

    private void openQuiz() {
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra("language", languageName);
        startActivity(intent);
    }

    // Helper class for language details
    static class LanguageDetails {
        String description;
        String difficulty;
        String applications;

        LanguageDetails(String description, String difficulty, String applications) {
            this.description = description;
            this.difficulty = difficulty;
            this.applications = applications;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh progress when returning to this activity
        loadUserProgress();
    }
}
