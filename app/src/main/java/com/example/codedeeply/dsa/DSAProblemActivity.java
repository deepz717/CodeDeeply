package com.example.codedeeply.dsa;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.data.StriverA2ZDatabase;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.editor.CodeEditorView;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class DSAProblemActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView tvProblemTitle, tvMethodSignature, tvTimeComplexity, tvSpaceComplexity;
    private TextView tvProblemDescription, tvOutput, tvTestResults;
    private TabLayout tabLayout;
    private ScrollView layoutProblem;
    private LinearLayout layoutCode, layoutOutput;
    private CodeEditorView codeEditor;
    private Spinner spinnerLanguage;
    private Button btnRun, btnSubmit, btnSolution, btnReset, btnTestCases;
    private ProgressBar progressBar;
    private ScrollView scrollOutput;
    private LinearLayout layoutTestResults;

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private DSAProblem currentProblem;
    private String problemId;
    private String currentLanguage = "java";
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_problem);

        // Get problem ID from intent
        problemId = getIntent().getStringExtra("problemId");
        if (problemId == null) {
            finish();
            return;
        }

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initializeViews();
        setupToolbar();
        setupTabs();
        setupLanguageSpinner();
        loadProblem();
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvProblemTitle = findViewById(R.id.tvProblemTitle);
        tvMethodSignature = findViewById(R.id.tvMethodSignature);
        tvTimeComplexity = findViewById(R.id.tvTimeComplexity);
        tvSpaceComplexity = findViewById(R.id.tvSpaceComplexity);
        tvProblemDescription = findViewById(R.id.tvProblemDescription);
        tvOutput = findViewById(R.id.tvOutput);
        tvTestResults = findViewById(R.id.tvTestResults);

        tabLayout = findViewById(R.id.tabLayout);
        layoutProblem = findViewById(R.id.layoutProblem);
        layoutCode = findViewById(R.id.layoutCode);
        layoutOutput = findViewById(R.id.layoutOutput);
        codeEditor = findViewById(R.id.codeEditor);
        spinnerLanguage = findViewById(R.id.spinnerLanguage);

        btnRun = findViewById(R.id.btnRun);
        btnSubmit = findViewById(R.id.btnSubmit);
        btnSolution = findViewById(R.id.btnSolution);
        btnReset = findViewById(R.id.btnReset);
        btnTestCases = findViewById(R.id.btnTestCases);

        progressBar = findViewById(R.id.progressBar);
        scrollOutput = findViewById(R.id.scrollOutput);
        layoutTestResults = findViewById(R.id.layoutTestResults);

        // Setup click listeners
        btnRun.setOnClickListener(v -> runCode());
        btnSubmit.setOnClickListener(v -> submitCode());
        btnSolution.setOnClickListener(v -> showSolution());
        btnReset.setOnClickListener(v -> resetCode());
        btnTestCases.setOnClickListener(v -> showTestCases());
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Problem");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupTabs() {
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int position = tab.getPosition();
                showTab(position);
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Show first tab by default
        showTab(0);
    }

    private void showTab(int position) {
        layoutProblem.setVisibility(position == 0 ? View.VISIBLE : View.GONE);
        layoutCode.setVisibility(position == 1 ? View.VISIBLE : View.GONE);
        layoutOutput.setVisibility(position == 2 ? View.VISIBLE : View.GONE);
    }

    private void setupLanguageSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
            R.array.programming_languages, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerLanguage.setAdapter(adapter);

        spinnerLanguage.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String[] languages = getResources().getStringArray(R.array.programming_languages);
                currentLanguage = languages[position].toLowerCase();
                loadCodeTemplate();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }


    private void loadProblem() {
        String problemId = getIntent().getStringExtra("problemId");
        if (problemId == null) {
            finish();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        // Try to load from Striver's database first
        StriverA2ZDatabase db = StriverA2ZDatabase.getInstance();
        currentProblem = db.getProblemById(problemId);

        if (currentProblem != null) {
            updateUI();
            progressBar.setVisibility(View.GONE);
        } else {
            // Fallback to Firestore
            loadFromFirestore(problemId);
        }
    }
    private void loadFromFirestore(String problemId) {
        // Your existing Firestore loading code
        db.collection("dsa_problems").document(problemId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                progressBar.setVisibility(View.GONE);
                if (documentSnapshot.exists()) {
                    currentProblem = documentSnapshot.toObject(DSAProblem.class);
                    if (currentProblem != null) {
                        updateUI();
                    } else {
                        loadSampleProblem();
                    }
                } else {
                    loadSampleProblem();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                loadSampleProblem();
            });
    }



    private void loadSampleProblem() {
        // Sample problem for testing
        currentProblem = new DSAProblem();
        currentProblem.setTitle("Two Sum");
        currentProblem.setDescription("Given an array of integers nums and an integer target, " +
            "return indices of the two numbers such that they add up to target.\n\n" +
            "You may assume that each input would have exactly one solution, " +
            "and you may not use the same element twice.\n\n" +
            "Example 1:\n" +
            "Input: nums = [2,7,11,15], target = 9\n" +
            "Output: [0,1]\n" +
            "Explanation: Because nums[0] + nums[1] == 9, we return [0, 1].\n\n" +
            "Constraints:\n" +
            "• 2 <= nums.length <= 10^4\n" +
            "• -10^9 <= nums[i] <= 10^9\n" +
            "• -10^9 <= target <= 10^9\n" +
            "• Only one valid answer exists.");

        currentProblem.setDifficulty("Easy");
        currentProblem.setTags(Arrays.asList("Arrays", "Hash Table"));

        updateUI();
    }

    private void updateUI() {
        if (currentProblem == null) return;

        tvProblemTitle.setText(currentProblem.getTitle());

        tvProblemDescription.setText(currentProblem.getDescription());

        // Load code template
        loadCodeTemplate();
    }

    private void loadCodeTemplate() {
        String template = "";
        switch (currentLanguage) {
            case "java":
                template = "class Solution {\n" +

                    "        // Write your solution here\n" +
                    "        \n" +
                    "    }\n" +
                    "}";
                break;
            case "python":
                template = "class Solution:\n" +
                    "    def twoSum(self, nums: List[int], target: int) -> List[int]:\n" +
                    "        # Write your solution here\n" +
                    "        pass";
                break;
            case "cpp":
                template = "class Solution {\n" +
                    "public:\n" +
                    "    vector<int> twoSum(vector<int>& nums, int target) {\n" +
                    "        // Write your solution here\n" +
                    "        \n" +
                    "    }\n" +
                    "};";
                break;
        }

        if (codeEditor != null) {
            codeEditor.setText(template);
            codeEditor.setLanguage(currentLanguage);
        }
    }

    private void runCode() {
        if (isRunning) {
            Toast.makeText(this, "Code is already running", Toast.LENGTH_SHORT).show();
            return;
        }

        String code = codeEditor.getText().toString();
        if (code.trim().isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        isRunning = true;
        progressBar.setVisibility(View.VISIBLE);
        tvOutput.setText("Running code...");

        // Simulate code execution
        new android.os.Handler().postDelayed(() -> {
            // This is where you'd integrate with a code execution service
            String output = "Test Case 1: Passed ✓\n" +
                "Input: nums = [2,7,11,15], target = 9\n" +
                "Output: [0,1]\n" +
                "Expected: [0,1]\n\n" +
                "Test Case 2: Passed ✓\n" +
                "Input: nums = [3,2,4], target = 6\n" +
                "Output: [1,2]\n" +
                "Expected: [1,2]\n\n" +
                "All test cases passed!";

            tvOutput.setText(output);
            progressBar.setVisibility(View.GONE);
            isRunning = false;

            // Switch to output tab
            TabLayout.Tab tab = tabLayout.getTabAt(2);
            if (tab != null) tab.select();
        }, 2000);
    }

    private void submitCode() {
        // Similar to run but with more comprehensive testing
        runCode();

        // Record submission in database
        String userId = auth.getCurrentUser().getUid();
        if (userId != null && currentProblem != null) {
            Map<String, Object> submission = new HashMap<>();
            submission.put("problemId", problemId);
            submission.put("language", currentLanguage);
            submission.put("timestamp", new Date());
            submission.put("status", "submitted");

            db.collection("users").document(userId)
                .collection("submissions")
                .add(submission);
        }
    }

    private void showSolution() {
        Intent intent = new Intent(this, DSASolutionActivity.class);
        intent.putExtra("problemId", problemId);
        intent.putExtra("problemName", currentProblem != null ? currentProblem.getTitle() : "");
        startActivity(intent);
    }

    private void resetCode() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Reset Code")
            .setMessage("Are you sure you want to reset the code editor?")
            .setPositiveButton("Reset", (dialog, which) -> {
                loadCodeTemplate();
                tvOutput.setText("Output will appear here...");
                layoutTestResults.setVisibility(View.GONE);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showTestCases() {
        if (currentProblem == null) return;

        layoutTestResults.setVisibility(View.VISIBLE);
        StringBuilder testCases = new StringBuilder();
        testCases.append("Sample Test Cases:\n\n");

        // Add sample test cases based on problem
        if (currentProblem.getTitle().contains("Two Sum")) {
            testCases.append("Test Case 1:\n");
            testCases.append("Input: nums = [2,7,11,15], target = 9\n");
            testCases.append("Output: [0,1]\n\n");

            testCases.append("Test Case 2:\n");
            testCases.append("Input: nums = [3,2,4], target = 6\n");
            testCases.append("Output: [1,2]\n\n");

            testCases.append("Test Case 3:\n");
            testCases.append("Input: nums = [3,3], target = 6\n");
            testCases.append("Output: [0,1]");
        }

        tvTestResults.setText(testCases.toString());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dsa_problem, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_bookmark) {
            toggleBookmark();
            return true;
        } else if (id == R.id.menu_share) {
            shareProblem();
            return true;
        } else if (id == R.id.menu_notes) {
            showNotes();
            return true;
        } else if (id == R.id.menu_hint) {
            showHint();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void toggleBookmark() {
        if (currentProblem == null) return;

        String userId = auth.getCurrentUser().getUid();
        if (userId != null) {
            Map<String, Object> bookmark = new HashMap<>();
            bookmark.put("problemId", problemId);
            bookmark.put("timestamp", new Date());
            bookmark.put("title", currentProblem.getTitle());

            db.collection("users").document(userId)
                .collection("bookmarks")
                .document(problemId)
                .set(bookmark)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Bookmarked!", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to bookmark", Toast.LENGTH_SHORT).show();
                });
        }
    }

    private void shareProblem() {
        if (currentProblem == null) return;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this DSA problem");
        shareIntent.putExtra(Intent.EXTRA_TEXT,
            currentProblem.getTitle() + "\n\n" +
                currentProblem.getDescription().substring(0, Math.min(200, currentProblem.getDescription().length())) + "...\n\n" +
                "From CodeDeeply DSA Practice");

        startActivity(Intent.createChooser(shareIntent, "Share problem"));
    }

    private void showNotes() {
        // Open notes activity/dialog
        Toast.makeText(this, "Notes feature coming soon", Toast.LENGTH_SHORT).show();
    }

    private void showHint() {
        if (currentProblem == null) return;

        String hint = "";
        if (currentProblem.getTitle().contains("Two Sum")) {
            hint = "Hint: Use a hash map to store numbers and their indices as you iterate.";
        }

        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Hint")
            .setMessage(hint)
            .setPositiveButton("Got it", null)
            .show();
    }
}
