package com.example.codedeeply.dsa;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.*;
import com.example.codedeeply.R;
import com.example.codedeeply.dsa.adapters.DSATopicAdapter;
import com.example.codedeeply.dsa.data.StriverA2ZDatabase;
import com.example.codedeeply.dsa.execution.DsaProgressStore;
import com.example.codedeeply.util.AccountPreferences;
import com.example.codedeeply.dsa.models.DSATopic;
import com.example.codedeeply.navigation.AppNavigator;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class DSAHomeActivity extends AppCompatActivity implements DSATopicAdapter.TopicClickListener {

    // UI Components
    private RecyclerView recyclerView;
    private DSATopicAdapter adapter;
    private ProgressBar progressBar;

    // FIX: Changed from TextView to LinearLayout
    private LinearLayout tvEmpty;  // ← Changed here

    private TextView tvProgress, tvTotalTopics, tvSolvedProblems, tvStreak;
    private EditText etSearch;
    private ChipGroup chipGroupCategories;
    private LinearProgressIndicator linearProgressIndicator;
    private ImageView ivStats, ivProfile, ivFilter;
    private BottomNavigationView bottomNavigationView;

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
        setupBottomNavigation();
        loadTopics();
        loadUserProgress();
        loadStreak();
    }

    private void initializeViews() {
        // RecyclerView and loading
        recyclerView = findViewById(R.id.rvTopics);
        progressBar = findViewById(R.id.progressBar);

        // FIX: Now this works because tvEmpty is LinearLayout in both XML and Java
        tvEmpty = findViewById(R.id.tvEmpty);

        // Progress card text views
        tvProgress = findViewById(R.id.tvProgress);
        tvTotalTopics = findViewById(R.id.tvTotalTopics);
        tvSolvedProblems = findViewById(R.id.tvSolvedProblems);
        tvStreak = findViewById(R.id.tvStreak);

        // Search and filter
        etSearch = findViewById(R.id.etSearch);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);
        ivFilter = findViewById(R.id.ivFilter);

        // Progress indicator
        linearProgressIndicator = findViewById(R.id.linearProgressIndicator);

        // Toolbar stats icon
        ivStats = findViewById(R.id.ivStats);
        ivProfile = findViewById(R.id.ivProfile);

        // Bottom Navigation
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // Progress card click
        View cardProgress = findViewById(R.id.cardProgress);
        if (cardProgress != null) {
            cardProgress.setOnClickListener(v -> showProgressDetails());
        }

        // Stats icon click
        if (ivStats != null) {
            ivStats.setOnClickListener(v -> showStatistics());
        }
        if (ivProfile != null) {
            ivProfile.setOnClickListener(v -> showProfile());
        }

        // Quick actions buttons
        Button btnPracticeAll = findViewById(R.id.btnPracticeAll);
        Button btnBookmarks = findViewById(R.id.btnBookmarks);
        Button btnRandom = findViewById(R.id.btnRandom);
        View btnVisualizer = findViewById(R.id.btnOpenVisualizer);

        if (btnPracticeAll != null) {
            btnPracticeAll.setOnClickListener(v -> openPracticeAll());
        }
        if (btnBookmarks != null) {
            btnBookmarks.setOnClickListener(v -> openBookmarks());
        }
        if (btnRandom != null) {
            btnRandom.setOnClickListener(v -> openRandomTopic());
        }
        if (btnVisualizer != null) {
            btnVisualizer.setOnClickListener(v -> openVisualizer());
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
        int columnCount = getResources().getConfiguration().smallestScreenWidthDp >= 600 ? 2 : 1;
        recyclerView.setLayoutManager(new GridLayoutManager(this, columnCount));

        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(columnCount, spacingInPixels, true));

        adapter = new DSATopicAdapter(filteredTopics, this);
        recyclerView.setAdapter(adapter);
    }

    private void setupFilters() {
        chipGroupCategories.removeAllViews();

        String[] categories = {
                "All", "Arrays", "Linked Lists", "Stacks & Queues",
                "Trees", "Graphs", "Dynamic Programming", "Sorting",
                "Searching", "Strings", "Recursion", "Greedy", "Bit Manipulation"
        };

        for (String category : categories) {
            Chip chip = new Chip(this);
            chip.setText(category);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background_light);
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

    private void setupBottomNavigation() {
        AppNavigator.connectMainNavigation(this, bottomNavigationView, R.id.nav_dsa_home);
    }

    private void loadStreak() {
        if (tvStreak != null) {
            SharedPreferences prefs = AccountPreferences.get(this, "dsa_prefs");
            int streak = prefs.getInt("streak", 0);
            tvStreak.setText(streak == 1 ? "1 day" : streak + " days");
        }
    }

    private void updateStreak() {
        SharedPreferences prefs = AccountPreferences.get(this, "dsa_prefs");
        String lastPractice = prefs.getString("last_practice", "");
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        int streak = prefs.getInt("streak", 0);

        if (lastPractice.equals(today)) {
            return;
        }

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date lastDate = sdf.parse(lastPractice);
            Date currentDate = sdf.parse(today);

            long diff = currentDate.getTime() - lastDate.getTime();
            long daysDiff = diff / (24 * 60 * 60 * 1000);

            if (daysDiff == 1) {
                streak++;
            } else if (daysDiff > 1) {
                streak = 1;
            } else {
                streak = 1;
            }
        } catch (Exception e) {
            streak = 1;
        }

        prefs.edit()
                .putInt("streak", streak)
                .putString("last_practice", today)
                .apply();

        if (tvStreak != null) {
            tvStreak.setText(streak == 1 ? "1 day" : streak + " days");
        }
    }

    private void openQuizzes() {
        AppNavigator.openQuiz(this, "General");
    }

    private void showProfile() {
        if (auth.getCurrentUser() != null) {
            String email = auth.getCurrentUser().getEmail();
            String message = "Email: " + email;

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Profile")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .setNeutralButton("Logout", (dialog, which) -> {
                        AppNavigator.logout(this);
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
        // The bundled Striver catalog is the source of truth. Keep DSA available offline
        // and avoid showing stale or partial topic counts from an optional Firestore setup.
        loadTopicsFromLocal();
    }

    private void loadTopicsFromLocal() {
        topics.clear();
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
        sorting.setProblemCount(2);
        sorting.setTimeEstimate("5-6 hours");
        sorting.addKeyConcept("Quick Sort");
        sorting.addKeyConcept("Merge Sort");
        sorting.addKeyConcept("Binary Search");
        topics.add(sorting);

        DSATopic recursion = new DSATopic("recursion", "Recursion & Backtracking",
                "Explore recursive search and backtracking", "Recursion",
                R.drawable.ic_recursion, "Intermediate");
        recursion.setTimeEstimate("3-4 hours");
        recursion.addKeyConcept("Backtracking");
        recursion.addKeyConcept("Permutations");
        topics.add(recursion);

        DSATopic greedy = new DSATopic("greedy", "Greedy Algorithms",
                "Choose locally optimal steps to reach a global solution", "Greedy",
                R.drawable.ic_algorithm, "Intermediate");
        greedy.setTimeEstimate("2-3 hours");
        greedy.addKeyConcept("Reachability");
        topics.add(greedy);

        DSATopic searching = new DSATopic("searching", "Searching",
                "Find values efficiently in ordered data", "Searching",
                R.drawable.ic_search, "Beginner");
        searching.setTimeEstimate("2-3 hours");
        searching.addKeyConcept("Binary Search");
        topics.add(searching);

        DSATopic bit = new DSATopic("bit", "Bit Manipulation",
                "Work directly with binary representations", "Bit Manipulation",
                R.drawable.ic_data, "Beginner");
        bit.setTimeEstimate("1-2 hours");
        bit.addKeyConcept("Bit Counting");
        topics.add(bit);

        StriverA2ZDatabase catalog = StriverA2ZDatabase.getInstance();
        for (DSATopic topic : topics) {
            topic.setProblemCount(catalog.getProblemsByTopic(topic.getId()).size());
            topic.updateProgress();
        }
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
                        loadTopicsFromLocal();
                    } else {
                        applyFilters();
                        progressBar.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    loadTopicsFromLocal();
                });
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
        // FIX: Using LinearLayout now
        if (filteredTopics.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private void loadUserProgress() {
        Set<String> solvedIds = DsaProgressStore.getSolvedIds(this);
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId == null) {
            applySolvedProgress(solvedIds);
            return;
        }

        db.collection("users").document(userId)
                .collection("dsa_progress")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Boolean solved = doc.getBoolean("solved");
                        if (Boolean.TRUE.equals(solved)) {
                            String id = doc.getString("problemId");
                            solvedIds.add(id == null ? doc.getId() : id);
                        }
                    }
                    applySolvedProgress(solvedIds);
                })
                .addOnFailureListener(e -> applySolvedProgress(solvedIds));
    }

    private void applySolvedProgress(Set<String> solvedIds) {
        StriverA2ZDatabase catalog = StriverA2ZDatabase.getInstance();
        for (DSATopic topic : topics) {
            int solvedCount = 0;
            for (com.example.codedeeply.dsa.models.DSAProblem problem
                    : catalog.getProblemsByTopic(topic.getId())) {
                if (solvedIds.contains(problem.getId())) solvedCount++;
            }
            topic.setSolvedCount(solvedCount);
            topic.setProblemCount(catalog.getProblemsByTopic(topic.getId()).size());
            topic.updateProgress();
        }
        if (adapter != null) adapter.notifyDataSetChanged();
        updateProgressSummary();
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

        double overallProgress = totalProblems > 0 ? (solvedProblems * 100.0 / totalProblems) : 0;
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
                totalProblems > 0 ? (solvedProblems * 100.0 / totalProblems) : 0)).append("\n");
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
                    DsaProgressStore.clear(this);
                    applySolvedProgress(Collections.emptySet());
                    String userId = auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
                    if (userId == null) {
                        Toast.makeText(this, "Local progress reset", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    db.collection("users").document(userId).collection("dsa_progress")
                            .get().addOnSuccessListener(snapshot -> {
                                com.google.firebase.firestore.WriteBatch batch = db.batch();
                                for (DocumentSnapshot document : snapshot.getDocuments()) {
                                    batch.delete(document.getReference());
                                }
                                batch.commit().addOnSuccessListener(unused -> {
                                    Toast.makeText(this, "Local and cloud progress reset", Toast.LENGTH_SHORT).show();
                                }).addOnFailureListener(error -> Toast.makeText(this,
                                        "Local progress reset; cloud reset failed: " + error.getMessage(), Toast.LENGTH_LONG).show());
                            }).addOnFailureListener(error -> Toast.makeText(this,
                                    "Local progress reset; cloud progress is unavailable.", Toast.LENGTH_LONG).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openPracticeAll() {
        AppNavigator.openDsaPractice(this, null, null);
    }

    private void openBookmarks() {
        String userId = auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid();
        if (userId == null) {
            Toast.makeText(this, "Sign in to view bookmarks", Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection("users").document(userId).collection("bookmarks").get()
                .addOnSuccessListener(snapshot -> {
                    List<DocumentSnapshot> bookmarks = new ArrayList<>();
                    List<String> labels = new ArrayList<>();
                    for (DocumentSnapshot document : snapshot.getDocuments()) {
                        if (Boolean.FALSE.equals(document.getBoolean("bookmarked"))) continue;
                        bookmarks.add(document);
                        String title = document.getString("title");
                        if (title == null || title.trim().isEmpty()) title = document.getId();
                        labels.add(title);
                    }
                    if (bookmarks.isEmpty()) {
                        new MaterialAlertDialogBuilder(this).setTitle("Bookmarks")
                                .setMessage("Saved topics and problems will appear here.")
                                .setPositiveButton("OK", null).show();
                        return;
                    }
                    new MaterialAlertDialogBuilder(this).setTitle("Bookmarks")
                            .setItems(labels.toArray(new String[0]), (dialog, which) -> {
                                DocumentSnapshot selected = bookmarks.get(which);
                                String id = selected.getString("topicId");
                                if (id == null) id = selected.getString("problemId");
                                if (id == null) id = selected.getId();
                                DSATopic topic = findTopic(id);
                                if (topic != null) {
                                    onTopicClick(topic);
                                } else {
                                    String title = selected.getString("title");
                                    com.example.codedeeply.dsa.navigation.DsaNavigationHelper
                                            .openProblemActivity(this, id, title == null ? id : title);
                                }
                            }).setNegativeButton("Close", null).show();
                })
                .addOnFailureListener(error -> Toast.makeText(this,
                        "Could not load bookmarks: " + error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private DSATopic findTopic(String id) {
        for (DSATopic topic : topics) if (topic.getId().equals(id)) return topic;
        return null;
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
    public void onTopicClick(DSATopic topic) {
        String topicId = mapTopicNameToId(topic.getTitle());
        AppNavigator.openDsaTopic(this, topicId, topic.getTitle());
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

    @Override
    public void onTopicBookmarkClick(DSATopic topic, boolean isBookmarked) {
        String userId = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
        if (userId != null) {
            com.google.firebase.firestore.DocumentReference reference = db.collection("users").document(userId)
                    .collection("bookmarks").document(topic.getId());
            (isBookmarked ? reference.set(new HashMap<String, Object>() {{
                put("topicId", topic.getId());
                put("title", topic.getTitle());
                put("bookmarked", true);
                put("timestamp", new Date());
            }}) : reference.delete())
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
        } else if (id == R.id.menu_settings) {
            openDSASettings();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void openVisualizer() {
        AppNavigator.openVisualizer(this, null);
    }

    private void openComplexityGuide() {
        startActivity(new Intent(this, ComplexityActivity.class));
    }

    private void openDSASettings() {
        startActivity(new Intent(this, DSASettingsActivity.class));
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
        updateStreak();
    }
}
