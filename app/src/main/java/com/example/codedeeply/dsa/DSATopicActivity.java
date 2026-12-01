package com.example.codedeeply.dsa;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.*;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.adapters.DSAProblemAdapter;
import com.example.codedeeply.dsa.data.DsaDataRepository;
import com.example.codedeeply.dsa.data.StriverA2ZDatabase;
import com.example.codedeeply.dsa.execution.DsaProgressStore;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.example.codedeeply.dsa.models.DSATopic;
import com.example.codedeeply.dsa.navigation.DsaNavigationHelper;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class DSATopicActivity extends AppCompatActivity implements DSAProblemAdapter.ProblemClickListener {

    private Toolbar toolbar;
    private TextView tvTitle, tvDescription, tvProgressText, tvProblemCount;
    private CircularProgressIndicator progressIndicator;
    private TabLayout tabLayout;
    private RecyclerView rvProblems;
    private ProgressBar progressBar;
    private TextView tvEmpty;

    private DsaDataRepository dataRepo;
    private DSATopic currentTopic;
    private List<DSAProblem> problems = new ArrayList<>();
    private DSAProblemAdapter problemAdapter;
    private FirebaseAuth auth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_topic);

        String topicId = getIntent().getStringExtra("topicId");
        if (topicId == null) {
            finish();
            return;
        }

        dataRepo = DsaDataRepository.getInstance();
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        initializeViews();
        setupToolbar();
        setupRecyclerView();
        loadTopicData(topicId);
    }

    private void initializeViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTitle = findViewById(R.id.tvTitle);
        tvDescription = findViewById(R.id.tvDescription);
        tvProgressText = findViewById(R.id.tvProgressText);
        tvProblemCount = findViewById(R.id.tvProblemCount);
        progressIndicator = findViewById(R.id.progressIndicator);
        rvProblems = findViewById(R.id.rvProblems);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        findViewById(R.id.btnPractice).setOnClickListener(v -> openPracticeMode());
        findViewById(R.id.btnVisualize).setOnClickListener(v -> openVisualizer());
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getIntent().getStringExtra("topicName"));
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupRecyclerView() {
        rvProblems.setLayoutManager(new LinearLayoutManager(this));
        problemAdapter = new DSAProblemAdapter(problems, this);
        rvProblems.setAdapter(problemAdapter);
        rvProblems.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
    }

    private void loadTopicData(String topicId) {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        // Use Striver's database instead of Firestore
        StriverA2ZDatabase striverDB = StriverA2ZDatabase.getInstance();

        // Load problems directly from Striver's database
        List<DSAProblem> problemsList = striverDB.getProblemsByTopic(topicId);

        if (problemsList != null && !problemsList.isEmpty()) {
            problems.clear();
            problems.addAll(problemsList);
            int solvedCount = 0;
            for (DSAProblem problem : problems) {
                problem.setSolved(DsaProgressStore.isSolved(this, problem.getId()));
                if (problem.isSolved()) solvedCount++;
            }
            problemAdapter.updateList(problems);

            // Update UI with topic info
            if (currentTopic == null) {
                currentTopic = new DSATopic(topicId,
                    getTopicDisplayName(topicId),
                    getTopicDescription(topicId),
                    getTopicCategory(topicId),
                    getTopicIcon(topicId),
                    "Beginner");
                currentTopic.setProblemCount(problems.size());
            }
            currentTopic.setProblemCount(problems.size());
            currentTopic.setSolvedCount(solvedCount);
            currentTopic.updateProgress();

            updateTopicUI();
            updateEmptyState();
        } else {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("No problems available for this topic");
            Toast.makeText(this, "No problems found for " + topicId, Toast.LENGTH_SHORT).show();
        }

        progressBar.setVisibility(View.GONE);
    }

    private String getTopicDisplayName(String topicId) {
        switch (topicId) {
            case "arrays": return "Arrays";
            case "linkedlists": return "Linked Lists";
            case "trees": return "Trees";
            case "graphs": return "Graphs";
            case "dp": return "Dynamic Programming";
            case "strings": return "Strings";
            case "stacks": return "Stacks & Queues";
            case "sorting": return "Sorting";
            case "searching": return "Searching";
            case "recursion": return "Recursion";
            case "greedy": return "Greedy";
            case "bit": return "Bit Manipulation";
            default: return topicId;
        }
    }

    private String getTopicDescription(String topicId) {
        switch (topicId) {
            case "arrays": return "Master array manipulation techniques";
            case "linkedlists": return "Master pointer manipulation";
            case "trees": return "Master tree traversal and manipulation";
            case "graphs": return "Master graph algorithms";
            case "dp": return "Master optimization techniques";
            case "recursion": return "Explore recursive search and backtracking";
            case "greedy": return "Choose locally optimal steps to reach a global solution";
            case "searching": return "Find values efficiently in ordered data";
            case "bit": return "Work directly with binary representations";
            default: return "Practice problems for " + topicId;
        }
    }

    private String getTopicCategory(String topicId) {
        switch (topicId) {
            case "arrays":
            case "linkedlists":
            case "stacks": return "Data Structures";
            case "trees":
            case "graphs": return "Advanced Data Structures";
            case "dp":
            case "greedy":
            case "recursion": return "Algorithm Techniques";
            case "strings": return "String Algorithms";
            case "sorting":
            case "searching": return "Sorting & Searching";
            case "bit": return "Algorithms";
            default: return "Algorithms";
        }
    }

    private int getTopicIcon(String topicId) {
        switch (topicId) {
            case "arrays": return R.drawable.ic_array;
            case "linkedlists": return R.drawable.ic_linked_list;
            case "trees": return R.drawable.ic_tree;
            case "graphs": return R.drawable.ic_graph;
            case "dp": return R.drawable.ic_dp;
            case "strings": return R.drawable.ic_string;
            case "stacks": return R.drawable.ic_stack;
            case "sorting": return R.drawable.ic_sort;
            case "searching": return R.drawable.ic_search;
            case "recursion": return R.drawable.ic_recursion;
            case "greedy": return R.drawable.ic_algorithm;
            case "bit": return R.drawable.ic_data;
            default: return R.drawable.ic_dsa;
        }
    }



    private void updateTopicUI() {
        if (currentTopic == null) return;

        tvTitle.setText(currentTopic.getTitle());
        tvDescription.setText(currentTopic.getDescription());

        int progress = (int) (currentTopic.getCompletionRate() * 100);
        progressIndicator.setProgress(progress);
        tvProgressText.setText(currentTopic.getFormattedCompletion());
        tvProblemCount.setText(currentTopic.getProblemCount() + " problems");

        // Setup concept chips
        ChipGroup chipGroupConcepts = findViewById(R.id.chipGroupConcepts);
        chipGroupConcepts.removeAllViews();
        for (String concept : currentTopic.getKeyConcepts()) {
            Chip chip = new Chip(this);
            chip.setText(concept);
            chip.setChipBackgroundColorResource(R.color.chip_background);
            chipGroupConcepts.addView(chip);
        }
    }

    private void updateEmptyState() {
        tvEmpty.setVisibility(problems.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openPracticeMode() {
        if (currentTopic != null) {
            DsaNavigationHelper.openPracticeActivity(this,
                currentTopic.getId(),
                currentTopic.getTitle());
        }
    }

    private void openVisualizer() {
        if (currentTopic != null) {
            DsaNavigationHelper.openVisualizerActivity(this, currentTopic.getCategory());
        }
    }

    // Implement ProblemClickListener
    @Override
    public void onProblemClick(DSAProblem problem) {
        DsaNavigationHelper.openProblemActivity(this, problem.getId(), problem.getTitle());
    }

    @Override
    public void onSolveClick(DSAProblem problem) {
        DsaNavigationHelper.openProblemActivity(this, problem.getId(), problem.getTitle());
    }

    @Override
    public void onBookmarkClick(DSAProblem problem, boolean isBookmarked) {
        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Sign in to sync bookmarks", Toast.LENGTH_SHORT).show();
            return;
        }
        com.google.firebase.firestore.DocumentReference ref = firestore.collection("users")
                .document(auth.getCurrentUser().getUid()).collection("bookmarks").document(problem.getId());
        if (isBookmarked) {
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("problemId", problem.getId());
            data.put("topicId", currentTopic == null ? "" : currentTopic.getId());
            data.put("title", problem.getTitle());
            data.put("bookmarked", true);
            data.put("timestamp", new java.util.Date());
            ref.set(data).addOnSuccessListener(unused -> Toast.makeText(this,
                    "Bookmarked", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(error -> {
                        problemAdapter.setBookmarkState(problem.getId(), false);
                        Toast.makeText(this, "Could not save bookmark: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    });
        } else {
            ref.delete().addOnSuccessListener(unused -> Toast.makeText(this,
                    "Bookmark removed", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(error -> {
                        problemAdapter.setBookmarkState(problem.getId(), true);
                        Toast.makeText(this, "Could not remove bookmark: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }

    @Override
    public void onSolutionClick(DSAProblem problem) {
        com.example.codedeeply.dsa.navigation.DsaNavigationHelper
                .openSolutionActivity(this, problem.getId(), problem.getTitle());
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentTopic == null || problemAdapter == null) return;
        int solvedCount = 0;
        for (DSAProblem problem : problems) {
            problem.setSolved(DsaProgressStore.isSolved(this, problem.getId()));
            if (problem.isSolved()) solvedCount++;
        }
        currentTopic.setSolvedCount(solvedCount);
        currentTopic.updateProgress();
        updateTopicUI();
        problemAdapter.notifyDataSetChanged();
    }
}
