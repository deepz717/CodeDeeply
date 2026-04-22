package com.example.codedeeply.dsa;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.*;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.adapters.DSATopicAdapter;
import com.example.codedeeply.dsa.models.DSATopic;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class DSAHomeActivity extends AppCompatActivity implements DSATopicAdapter.TopicClickListener {

    // UI Components
    private RecyclerView recyclerView;
    private DSATopicAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvEmpty, tvProgress, tvTotalTopics, tvSolvedProblems;
    private EditText etSearch;
    private ChipGroup chipGroupCategories;
    private LinearProgressIndicator linearProgressIndicator;
    private ImageView ivStats, ivFilter;
    private BottomNavigationView bottomNavigationView; // Added

    // Data
    private List<DSATopic> topics = new ArrayList<>();
    private List<DSATopic> filteredTopics = new ArrayList<>();
    private String currentCategory = "All";
    private String searchQuery = "";

    // Firebase
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_home);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        initializeViews();
        setupToolbar();
        setupRecyclerView();
        setupFilters();
        setupSearch();
        setupBottomNavigation(); // Added this
        loadTopics();
        loadUserProgress();
    }

    private void initializeViews() {
        // RecyclerView and loading
        recyclerView = findViewById(R.id.rvTopics);
        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Progress card text views
        tvProgress = findViewById(R.id.tvProgress);
        tvTotalTopics = findViewById(R.id.tvTotalTopics);
        tvSolvedProblems = findViewById(R.id.tvSolvedProblems);

        // Search and filter
        etSearch = findViewById(R.id.etSearch);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        ivFilter = findViewById(R.id.ivFilter);

        // Progress indicator
        linearProgressIndicator = findViewById(R.id.linearProgressIndicator);

        // Toolbar stats icon
        ivStats = findViewById(R.id.ivStats);

        // Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Progress card click
        View cardProgress = findViewById(R.id.cardProgress);
        if (cardProgress != null) {
            cardProgress.setOnClickListener(v -> showProgressDetails());
        } else {
            tvProgress.setOnClickListener(v -> showProgressDetails());
        }

        // Stats icon click
        if (ivStats != null) {
            ivStats.setOnClickListener(v -> showStatistics());
        }

        // Quick actions buttons
        Button btnPracticeAll = findViewById(R.id.btnPracticeAll);
        Button btnBookmarks = findViewById(R.id.btnBookmarks);
        Button btnRandom = findViewById(R.id.btnRandom);

        if (btnPracticeAll != null) {
            btnPracticeAll.setOnClickListener(v -> openPracticeAll());
        }
        if (btnBookmarks != null) {
            btnBookmarks.setOnClickListener(v -> openBookmarks());
        }
        if (btnRandom != null) {
            btnRandom.setOnClickListener(v -> openRandomTopic());
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));

        adapter = new DSATopicAdapter(filteredTopics, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFilters() {
        chipGroupCategories.removeAllViews();

        String[] categories = {
            "All", "Arrays", "Linked Lists", "Stacks & Queues",
            "Trees", "Graphs", "Dynamic Programming", "Sorting",
            "Searching", "Hashing", "Strings", "Recursion"
        };

        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background);
            chip.setTextColor(getResources().getColor(R.color.text_primary));

            chip.setOnClickListener(v -> {
                currentCategory = category;
                applyFilters();
            });

            chipGroupCategories.addView(chip);
        }

        if (chipGroupCategories.getChildCount() > 0) {
            Chip firstChip = (Chip) chipGroupCategories.getChildAt(0);
            firstChip.setChecked(true);
        }
    }

    private void setupSearch() {
        if (etSearch != null) {
            etSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

                @Override
                public void afterTextChanged(android.text.Editable s) {
                    searchQuery = s.toString().toLowerCase().trim();
                    applyFilters();
                }
            });

            etSearch.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH) {
                    InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    return true;
                }
                return false;
            });
        }

        if (ivFilter != null) {
            ivFilter.setOnClickListener(v -> showFilterDialog());
        }
    }

    // ADD THIS METHOD - Bottom Navigation Setup
    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        int id = item.getItemId();

                        if (id == R.id.nav_home) {
                            // Already on DSA home, just highlight
                            return true;
                        } else if (id == R.id.nav_dsa_home) {
                            // Already on DSA home
                            return true;
                        } else if (id == R.id.nav_practice) {
                            openPracticeAll();
                            return true;
                        } else if (id == R.id.nav_quiz) {
                            openQuizzes();
                            return true;
                        } else if (id == R.id.nav_profile) {
                            showProfile();
                            return true;
                        }
                        return false;
                    }
                });

            // Highlight the DSA item since we're on DSA home
            bottomNavigationView.setSelectedItemId(R.id.nav_dsa_home);
        }
    }

    // Add these methods for bottom navigation
    private void openQuizzes() {
        // Open quiz activity
        Toast.makeText(this, "Opening Quizzes...", Toast.LENGTH_SHORT).show();
        // Uncomment when you have QuizActivity
        // Intent intent = new Intent(this, QuizActivity.class);
        // startActivity(intent);
    }
    @Override
    public void onTopicClick(DSATopic topic) {
        // Map the display topic name to Striver's database topic ID
        String topicId = mapTopicNameToId(topic.getTitle());

        Intent intent = new Intent(this, DSATopicActivity.class);
        intent.putExtra("topicId", topicId); // Pass the ID Striver's DB expects
        intent.putExtra("topicName", topic.getTitle());
        startActivity(intent);
    }

    private String mapTopicNameToId(String topicName) {
        switch (topicName.toLowerCase()) {
            case "arrays": return "arrays";
            case "linked lists": return "linkedlists";
            case "trees": return "trees";
            case "graphs": return "graphs";
            case "dynamic programming": return "dp";
            case "strings": return "strings";
            case "stacks & queues": return "stacks";
            case "sorting": return "sorting";
            case "searching": return "searching";
            case "recursion": return "recursion";
            case "greedy": return "greedy";
            case "bit manipulation": return "bit";
            default: return topicName.toLowerCase().replace(" ", "");
        }
    }
    private void showProfile() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            String email = auth.getCurrentUser().getEmail();
            String message = "Profile Information\n\n" +
                "Email: " + email + "\n" +
                "User ID: " + auth.getCurrentUser().getUid().substring(0, 8) + "...";

            new MaterialAlertDialogBuilder(this)
                .setTitle("Profile")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .setNeutralButton("Logout", (dialog, which) -> {
                    auth.signOut();
                    // Navigate to login or home
                    Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
                })
                .show();
        } else {
            Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void showFilterDialog() {
        String[] sortOptions = {"Difficulty: Easy to Hard", "Difficulty: Hard to Easy",
            "Progress: Low to High", "Progress: High to Low",
            "Alphabetical A-Z", "Alphabetical Z-A"};

        new MaterialAlertDialogBuilder(this)
            .setTitle("Sort Topics By")
            .setItems(sortOptions, (dialog, which) -> {
                sortTopics(which);
                dialog.dismiss();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void sortTopics(int sortOption) {
        Collections.sort(filteredTopics, (t1, t2) -> {
            switch (sortOption) {
                case 0: return getDifficultyValue(t1.getDifficulty()) - getDifficultyValue(t2.getDifficulty());
                case 1: return getDifficultyValue(t2.getDifficulty()) - getDifficultyValue(t1.getDifficulty());
                case 2: return Double.compare(t1.getCompletionRate(), t2.getCompletionRate());
                case 3: return Double.compare(t2.getCompletionRate(), t1.getCompletionRate());
                case 4: return t1.getTitle().compareToIgnoreCase(t2.getTitle());
                case 5: return t2.getTitle().compareToIgnoreCase(t1.getTitle());
                default: return 0;
            }
        });
        adapter.updateTopics(filteredTopics);
    }

    private int getDifficultyValue(String difficulty) {
        if (difficulty == null) return 0;
        switch (difficulty.toLowerCase()) {
            case "beginner": return 1;
            case "intermediate": return 2;
            case "advanced": return 3;
            default: return 0;
        }
    }

    private void loadTopics() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);

        // Check if we're online, otherwise load from local database
        if (isNetworkAvailable()) {
            loadTopicsFromFirebase();
        } else {
            loadTopicsFromLocal();
        }
    }
    private void loadTopicsFromLocal() {
        topics.clear();

        // Add Striver's A2Z Topics
        addStriverTopics();

        applyFilters();
        progressBar.setVisibility(View.GONE);
    }
    private void addStriverTopics() {
        // Arrays Topic
        DSATopic arrays = new DSATopic("arrays", "Arrays",
            "Master array manipulation techniques", "Arrays",
            R.drawable.ic_array, "Beginner");
        arrays.setProblemCount(15);
        arrays.setTimeEstimate("10-12 hours");
        arrays.addKeyConcept("Two Pointers");
        arrays.addKeyConcept("Sliding Window");
        arrays.addKeyConcept("Prefix Sum");
        arrays.addKeyConcept("Binary Search");
        topics.add(arrays);

        // Linked Lists Topic
        DSATopic linkedLists = new DSATopic("linkedlists", "Linked Lists",
            "Master pointer manipulation", "Linked Lists",
            R.drawable.ic_linked_list, "Beginner");
        linkedLists.setProblemCount(12);
        linkedLists.setTimeEstimate("8-10 hours");
        linkedLists.addKeyConcept("Fast & Slow Pointers");
        linkedLists.addKeyConcept("Reversal");
        linkedLists.addKeyConcept("Cycle Detection");
        topics.add(linkedLists);

        // Trees Topic
        DSATopic trees = new DSATopic("trees", "Trees",
            "Master tree traversal and manipulation", "Trees",
            R.drawable.ic_tree, "Intermediate");
        trees.setProblemCount(18);
        trees.setTimeEstimate("12-15 hours");
        trees.addKeyConcept("DFS/BFS");
        trees.addKeyConcept("BST");
        trees.addKeyConcept("Tree DP");
        topics.add(trees);

        // Graphs Topic
        DSATopic graphs = new DSATopic("graphs", "Graphs",
            "Master graph algorithms", "Graphs",
            R.drawable.ic_graph, "Advanced");
        graphs.setProblemCount(20);
        graphs.setTimeEstimate("15-18 hours");
        graphs.addKeyConcept("BFS/DFS");
        graphs.addKeyConcept("Shortest Path");
        graphs.addKeyConcept("Topological Sort");
        topics.add(graphs);

        // Dynamic Programming Topic
        DSATopic dp = new DSATopic("dp", "Dynamic Programming",
            "Master optimization techniques", "Dynamic Programming",
            R.drawable.ic_dp, "Advanced");
        dp.setProblemCount(25);
        dp.setTimeEstimate("18-20 hours");
        dp.addKeyConcept("Memoization");
        dp.addKeyConcept("Tabulation");
        dp.addKeyConcept("State Transition");
        topics.add(dp);

        // Strings Topic
        DSATopic strings = new DSATopic("strings", "Strings",
            "Master string manipulation", "Strings",
            R.drawable.ic_string, "Intermediate");
        strings.setProblemCount(12);
        strings.setTimeEstimate("8-10 hours");
        strings.addKeyConcept("Pattern Matching");
        strings.addKeyConcept("Palindrome");
        strings.addKeyConcept("Substrings");
        topics.add(strings);

        // Stacks & Queues Topic
        DSATopic stacks = new DSATopic("stacks", "Stacks & Queues",
            "Master LIFO and FIFO structures", "Stacks & Queues",
            R.drawable.ic_stack, "Beginner");
        stacks.setProblemCount(10);
        stacks.setTimeEstimate("6-8 hours");
        stacks.addKeyConcept("Monotonic Stack");
        stacks.addKeyConcept("Queue Implementation");
        stacks.addKeyConcept("Deque");
        topics.add(stacks);

        // Sorting & Searching Topic
        DSATopic sorting = new DSATopic("sorting", "Sorting & Searching",
            "Master sorting algorithms", "Sorting",
            R.drawable.ic_sort, "Intermediate");
        sorting.setProblemCount(8);
        sorting.setTimeEstimate("5-6 hours");
        sorting.addKeyConcept("Quick Sort");
        sorting.addKeyConcept("Merge Sort");
        sorting.addKeyConcept("Binary Search");
        topics.add(sorting);
    }
    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager =
            (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
        return networkInfo != null && networkInfo.isConnected();
    }

    private void loadTopicsFromFirebase() {
        db.collection("dsa_topics")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                topics.clear();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    DSATopic topic = doc.toObject(DSATopic.class);
                    if (topic != null) {
                        topic.setId(doc.getId());
                        topics.add(topic);
                    }
                }

                if (topics.isEmpty()) {
                    // Fallback to local data
                    loadTopicsFromLocal();
                } else {
                    applyFilters();
                    progressBar.setVisibility(View.GONE);
                }
            })
            .addOnFailureListener(e -> {
                // Fallback to local data
                loadTopicsFromLocal();
            });
    }
    private void addSampleTopics() {
        topics.clear();

        // Sample topics
        DSATopic arrays = new DSATopic("arrays", "Arrays",
            "Contiguous memory data structure", "Arrays",
            R.drawable.ic_array, "Beginner");
        arrays.setProblemCount(15);
        arrays.setSolvedCount(5);
        arrays.setTimeEstimate("2-3 hours");
        arrays.addKeyConcept("Indexing");
        arrays.addKeyConcept("Traversal");
        arrays.addKeyConcept("Two Pointers");
        arrays.addKeyConcept("Sliding Window");
        arrays.updateProgress();
        topics.add(arrays);

        DSATopic linkedLists = new DSATopic("linkedlists", "Linked Lists",
            "Linear data structure with pointers", "Linked Lists",
            R.drawable.ic_linked_list, "Beginner");
        linkedLists.setProblemCount(12);
        linkedLists.setSolvedCount(3);
        linkedLists.setTimeEstimate("3-4 hours");
        linkedLists.addKeyConcept("Nodes & Pointers");
        linkedLists.addKeyConcept("Traversal");
        linkedLists.addKeyConcept("Reversal");
        linkedLists.addKeyConcept("Two Pointers");
        linkedLists.updateProgress();
        topics.add(linkedLists);

        DSATopic trees = new DSATopic("trees", "Trees",
            "Hierarchical data structure", "Trees",
            R.drawable.ic_tree, "Intermediate");
        trees.setProblemCount(20);
        trees.setSolvedCount(8);
        trees.setTimeEstimate("4-5 hours");
        trees.addKeyConcept("Binary Trees");
        trees.addKeyConcept("BST");
        trees.addKeyConcept("Traversals");
        trees.addKeyConcept("DFS/BFS");
        trees.updateProgress();
        topics.add(trees);

        DSATopic graphs = new DSATopic("graphs", "Graphs",
            "Network data structure", "Graphs",
            R.drawable.ic_graph, "Advanced");
        graphs.setProblemCount(18);
        graphs.setSolvedCount(4);
        graphs.setTimeEstimate("5-6 hours");
        graphs.addKeyConcept("Representation");
        graphs.addKeyConcept("BFS/DFS");
        graphs.addKeyConcept("Shortest Path");
        graphs.addKeyConcept("Topological Sort");
        graphs.updateProgress();
        topics.add(graphs);

        DSATopic dp = new DSATopic("dp", "Dynamic Programming",
            "Optimization technique", "Dynamic Programming",
            R.drawable.ic_dp, "Advanced");
        dp.setProblemCount(25);
        dp.setSolvedCount(6);
        dp.setTimeEstimate("6-8 hours");
        dp.addKeyConcept("Memoization");
        dp.addKeyConcept("Tabulation");
        dp.addKeyConcept("State Transition");
        dp.addKeyConcept("Optimization");
        dp.updateProgress();
        topics.add(dp);
    }

    private void applyFilters() {
        filteredTopics.clear();

        for (DSATopic topic : topics) {
            if (!currentCategory.equals("All") && !topic.getCategory().equals(currentCategory)) {
                continue;
            }

            if (!searchQuery.isEmpty()) {
                boolean matches = topic.getTitle().toLowerCase().contains(searchQuery) ||
                    topic.getDescription().toLowerCase().contains(searchQuery) ||
                    topic.getCategory().toLowerCase().contains(searchQuery);
                if (!matches) continue;
            }

            filteredTopics.add(topic);
        }

        adapter.updateTopics(filteredTopics);
        updateEmptyState();
        updateProgressSummary();
    }

    private void updateEmptyState() {
        if (filteredTopics.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            tvEmpty.setText("No topics found. Try a different search.");
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void loadUserProgress() {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId == null) {
            updateProgressSummary();
            return;
        }

        db.collection("users").document(userId)
            .collection("dsa_progress")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    String topicId = doc.getId();
                    for (DSATopic topic : topics) {
                        if (topic.getId().equals(topicId)) {
                            Long solved = doc.getLong("solved");
                            Long total = doc.getLong("total");
                            if (solved != null && total != null) {
                                topic.setSolvedCount(solved.intValue());
                                topic.setProblemCount(total.intValue());
                                topic.updateProgress();
                            }
                            break;
                        }
                    }
                }
                updateProgressSummary();
            })
            .addOnFailureListener(e -> updateProgressSummary());
    }

    private void updateProgressSummary() {
        int totalTopics = topics.size();
        int completedTopics = 0;
        int totalProblems = 0;
        int solvedProblems = 0;

        for (DSATopic topic : topics) {
            if (topic.isCompleted()) completedTopics++;
            totalProblems += topic.getProblemCount();
            solvedProblems += topic.getSolvedCount();
        }

        tvTotalTopics.setText(completedTopics + "/" + totalTopics);
        tvSolvedProblems.setText(solvedProblems + "/" + totalProblems);

        double overallProgress = totalTopics > 0 ? (completedTopics * 100.0 / totalTopics) : 0;
        tvProgress.setText(String.format("%.0f%%", overallProgress));

        if (linearProgressIndicator != null) {
            linearProgressIndicator.setProgress((int) overallProgress);
        }
    }

    private void showProgressDetails() {
        int totalTopics = topics.size();
        int completedTopics = 0;
        int totalProblems = 0;
        int solvedProblems = 0;

        for (DSATopic topic : topics) {
            if (topic.isCompleted()) completedTopics++;
            totalProblems += topic.getProblemCount();
            solvedProblems += topic.getSolvedCount();
        }

        StringBuilder details = new StringBuilder();
        details.append("📊 DSA Learning Progress\n\n");
        details.append("Overall Progress: ").append(String.format("%.1f%%",
            totalTopics > 0 ? (completedTopics * 100.0 / totalTopics) : 0)).append("\n");
        details.append("Topics Completed: ").append(completedTopics).append("/").append(totalTopics).append("\n");
        details.append("Problems Solved: ").append(solvedProblems).append("/").append(totalProblems).append("\n\n");

        new MaterialAlertDialogBuilder(this)
            .setTitle("Learning Progress")
            .setMessage(details.toString())
            .setPositiveButton("OK", null)
            .setNeutralButton("Reset Progress", (dialog, which) -> resetProgress())
            .show();
    }

    private void showStatistics() {
        showProgressDetails();
    }

    private void resetProgress() {
        new MaterialAlertDialogBuilder(this)
            .setTitle("Reset Progress")
            .setMessage("Are you sure you want to reset all your DSA progress?")
            .setPositiveButton("Reset", (dialog, which) -> {
                for (DSATopic topic : topics) {
                    topic.setSolvedCount(0);
                    topic.updateProgress();
                }
                applyFilters();
                updateProgressSummary();
                Toast.makeText(this, "Progress reset", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void openPracticeAll() {
        Intent intent = new Intent(this, DSAPracticeActivity.class);
        startActivity(intent);
    }

    private void openBookmarks() {
        Toast.makeText(this, "Bookmarks feature coming soon!", Toast.LENGTH_SHORT).show();
    }

    private void openRandomTopic() {
        if (!filteredTopics.isEmpty()) {
            Random random = new Random();
            DSATopic randomTopic = filteredTopics.get(random.nextInt(filteredTopics.size()));
            onTopicClick(randomTopic);
        } else {
            Toast.makeText(this, "No topics available", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onTopicBookmarkClick(DSATopic topic, boolean isBookmarked) {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId != null) {
            Map<String, Object> bookmark = new HashMap<>();
            bookmark.put("bookmarked", isBookmarked);
            bookmark.put("timestamp", new Date());

            db.collection("users").document(userId)
                .collection("bookmarks")
                .document(topic.getId())
                .set(bookmark)
                .addOnSuccessListener(aVoid -> {
                    String message = isBookmarked ? "Bookmarked!" : "Removed from bookmarks";
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to update bookmark", Toast.LENGTH_SHORT).show();
                });
        } else {
            Toast.makeText(this, "Please login to use bookmarks", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTopicPracticeClick(DSATopic topic) {
        Intent intent = new Intent(this, DSAPracticeActivity.class);
        intent.putExtra("topicId", topic.getId());
        intent.putExtra("topicName", topic.getTitle());
        startActivity(intent);
    }

    // MENU IMPLEMENTATION
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dsa_home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menu_visualizer) {
            openVisualizer();
            return true;
        } else if (id == R.id.menu_complexity) {
            openComplexityGuide();
            return true;
        } else if (id == R.id.menu_stats) {
            showStatistics();
            return true;
        } else if (id == R.id.menu_settings) {
            openDSASettings();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void openVisualizer() {
        Intent intent = new Intent(this, VisualizerActivity.class);
        startActivity(intent);
    }

    private void openComplexityGuide() {
        Intent intent = new Intent(this, ComplexityActivity.class);
        startActivity(intent);
    }

    private void openDSASettings() {
        Intent intent = new Intent(this, DSASettingsActivity.class);
        startActivity(intent);
    }

    // Grid spacing item decoration
    public static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private int spanCount, spacing;
        private boolean includeEdge;

        public GridSpacingItemDecoration(int spanCount, int spacing, boolean includeEdge) {
            this.spanCount = spanCount;
            this.spacing = spacing;
            this.includeEdge = includeEdge;
        }

        @Override
        public void getItemOffsets(android.graphics.Rect outRect, View view,
                                   RecyclerView parent, RecyclerView.State state) {
            int position = parent.getChildAdapterPosition(view);
            int column = position % spanCount;

            if (includeEdge) {
                outRect.left = spacing - column * spacing / spanCount;
                outRect.right = (column + 1) * spacing / spanCount;
                if (position < spanCount) outRect.top = spacing;
                outRect.bottom = spacing;
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) outRect.top = spacing;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserProgress();
    }
}
