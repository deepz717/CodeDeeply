package com.example.codedeeply.dsa;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.codedeeply.R;
import com.example.codedeeply.dsa.adapters.DSAProblemAdapter;
import com.example.codedeeply.dsa.data.StriverA2ZDatabase;
import com.example.codedeeply.dsa.models.DSAProblem;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class DSAPracticeActivity extends AppCompatActivity
        implements DSAProblemAdapter.ProblemClickListener {

    private RecyclerView rvProblems;
    private ProgressBar progressBar;

    // FIX: Changed from TextView to LinearLayout
    private LinearLayout tvEmpty;  // ← Changed here
    private TextView tvStats;      // ← This stays as TextView
    private TextView tvTimer;
    private com.google.android.material.button.MaterialButton btnStartPractice;
    private com.google.android.material.button.MaterialButton btnPausePractice;
    private com.google.android.material.button.MaterialButton btnRandomProblem;
    private com.google.android.material.button.MaterialButton btnStopPractice;

    private ChipGroup chipGroupTopics, chipGroupDifficulty;
    private Spinner spinnerSort;

    private final List<DSAProblem> allProblems = new ArrayList<>();
    private final List<DSAProblem> filteredProblems = new ArrayList<>();

    private DSAProblemAdapter adapter;
    private StriverA2ZDatabase localDB;

    // Firebase (SAFE)
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private boolean firestoreEnabled = false;

    private final Set<String> selectedTopics = new HashSet<>();
    private final Set<String> selectedDifficulties = new HashSet<>();
    private String currentSort = "difficulty";
    private final Handler practiceTimerHandler = new Handler(Looper.getMainLooper());
    private long elapsedPracticeMillis;
    private long practiceStartedAtMillis;
    private boolean practiceStarted;
    private boolean practiceRunning;
    private final Runnable practiceTimerTick = new Runnable() {
        @Override
        public void run() {
            if (!practiceRunning || isFinishing()) return;
            updatePracticeTimer();
            practiceTimerHandler.postDelayed(this, 250);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_practice);

        initFirebaseSafe();
        initViews();
        setupPracticeControls();
        setupToolbar();
        setupRecycler();
        setupFilters();
        loadProblems();
    }

    private void initFirebaseSafe() {
        try {
            firestore = FirebaseFirestore.getInstance();
            auth = FirebaseAuth.getInstance();
            firestoreEnabled = true;
        } catch (Exception e) {
            firestoreEnabled = false;
            Log.w("FIRESTORE", "Firestore disabled, running offline mode");
        }
    }

    private void initViews() {
        rvProblems = findViewById(R.id.rvProblems);
        progressBar = findViewById(R.id.progressBar);

        // FIX: Now this works because tvEmpty is LinearLayout in both XML and Java
        tvEmpty = findViewById(R.id.tvEmpty);  // ← Now works correctly
        tvStats = findViewById(R.id.tvStats);   // ← TextView
        tvTimer = findViewById(R.id.tvTimer);
        btnStartPractice = findViewById(R.id.btnStartPractice);
        btnPausePractice = findViewById(R.id.btnPausePractice);
        btnRandomProblem = findViewById(R.id.btnRandomProblem);
        btnStopPractice = findViewById(R.id.btnStopPractice);

        chipGroupTopics = findViewById(R.id.chipGroupTopics);
        chipGroupDifficulty = findViewById(R.id.chipGroupDifficulty);
        spinnerSort = findViewById(R.id.spinnerSort);
    }

    private void setupPracticeControls() {
        btnStartPractice.setOnClickListener(v -> startPracticeSession());
        btnPausePractice.setOnClickListener(v -> togglePracticePause());
        btnStopPractice.setOnClickListener(v -> stopPracticeSession());
        btnRandomProblem.setOnClickListener(v -> openRandomProblem());

        btnPausePractice.setEnabled(false);
        btnStopPractice.setEnabled(false);
        btnPausePractice.setText("Pause");
    }

    private void startPracticeSession() {
        if (practiceStarted) return;
        practiceStarted = true;
        practiceRunning = true;
        practiceStartedAtMillis = SystemClock.elapsedRealtime();
        btnStartPractice.setEnabled(false);
        btnPausePractice.setEnabled(true);
        btnStopPractice.setEnabled(true);
        btnPausePractice.setText("Pause");
        practiceTimerHandler.removeCallbacks(practiceTimerTick);
        practiceTimerHandler.post(practiceTimerTick);
    }

    private void togglePracticePause() {
        if (!practiceStarted) return;
        if (practiceRunning) {
            elapsedPracticeMillis += SystemClock.elapsedRealtime() - practiceStartedAtMillis;
            practiceRunning = false;
            practiceTimerHandler.removeCallbacks(practiceTimerTick);
            updatePracticeTimer();
            btnPausePractice.setText("Resume");
        } else {
            practiceRunning = true;
            practiceStartedAtMillis = SystemClock.elapsedRealtime();
            btnPausePractice.setText("Pause");
            practiceTimerHandler.post(practiceTimerTick);
        }
    }

    private void stopPracticeSession() {
        if (!practiceStarted) return;
        long completedMillis = elapsedPracticeMillis;
        if (practiceRunning) completedMillis += SystemClock.elapsedRealtime() - practiceStartedAtMillis;
        practiceTimerHandler.removeCallbacks(practiceTimerTick);
        practiceStarted = false;
        practiceRunning = false;
        elapsedPracticeMillis = 0L;
        updatePracticeTimer();
        btnStartPractice.setEnabled(true);
        btnPausePractice.setEnabled(false);
        btnPausePractice.setText("Pause");
        btnStopPractice.setEnabled(false);
        long seconds = completedMillis / 1000L;
        Toast.makeText(this, String.format(Locale.getDefault(),
                "Practice stopped · %02d:%02d", seconds / 60, seconds % 60), Toast.LENGTH_SHORT).show();
    }

    private void updatePracticeTimer() {
        long elapsedMillis = elapsedPracticeMillis;
        if (practiceRunning) elapsedMillis += SystemClock.elapsedRealtime() - practiceStartedAtMillis;
        long seconds = elapsedMillis / 1000L;
        tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", seconds / 60, seconds % 60));
    }

    private void openRandomProblem() {
        if (filteredProblems.isEmpty()) {
            Toast.makeText(this, "No problems match the selected filters", Toast.LENGTH_SHORT).show();
            return;
        }
        DSAProblem randomProblem = filteredProblems.get(new Random().nextInt(filteredProblems.size()));
        open(randomProblem);
    }

    @Override
    protected void onDestroy() {
        practiceTimerHandler.removeCallbacks(practiceTimerTick);
        super.onDestroy();
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("Practice Arena");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }

    private void setupRecycler() {
        rvProblems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DSAProblemAdapter(new ArrayList<>(), this);
        rvProblems.setAdapter(adapter);
    }

    private void setupFilters() {
        setupTopicChips();
        setupDifficultyChips();

        ArrayAdapter<String> sortAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                new String[]{"Difficulty", "Acceptance Rate", "Frequency", "Random"}
        );
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSort.setAdapter(sortAdapter);

        spinnerSort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int i, long l) {
                currentSort = p.getItemAtPosition(i).toString().toLowerCase();
                applyFilters();
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void setupTopicChips() {
        String[] topics = {
                "Arrays","Linked Lists","Trees","Graphs",
                "Dynamic Programming","Strings","Sorting",
                "Searching","Stacks & Queues","Recursion",
                "Greedy","Bit Manipulation"
        };

        chipGroupTopics.removeAllViews();

        for (String t : topics) {
            Chip chip = new Chip(this);
            chip.setText(t);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background_light);
            chip.setTextColor(getResources().getColor(R.color.text_primary));

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedTopics.add(t);
                    chip.setChipBackgroundColorResource(R.color.primary);
                    chip.setTextColor(getResources().getColor(android.R.color.white));
                } else {
                    selectedTopics.remove(t);
                    chip.setChipBackgroundColorResource(R.color.chip_background_light);
                    chip.setTextColor(getResources().getColor(R.color.text_primary));
                }
                applyFilters();
            });

            chipGroupTopics.addView(chip);
        }
    }

    private void setupDifficultyChips() {
        String[] diffs = {"Easy","Medium","Hard"};
        chipGroupDifficulty.removeAllViews();

        for (String d : diffs) {
            Chip chip = new Chip(this);
            chip.setText(d);
            chip.setCheckable(true);
            chip.setChipBackgroundColorResource(R.color.chip_background_light);
            chip.setTextColor(getResources().getColor(R.color.text_primary));

            // Set difficulty color
            int color = getDifficultyColor(d);
            chip.setChipStrokeColorResource(color);
            chip.setChipStrokeWidth(1f);

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedDifficulties.add(d);
                    chip.setChipBackgroundColorResource(color);
                    chip.setTextColor(getResources().getColor(android.R.color.white));
                } else {
                    selectedDifficulties.remove(d);
                    chip.setChipBackgroundColorResource(R.color.chip_background_light);
                    chip.setTextColor(getResources().getColor(R.color.text_primary));
                }
                applyFilters();
            });

            chipGroupDifficulty.addView(chip);
        }
    }

    private int getDifficultyColor(String difficulty) {
        switch (difficulty) {
            case "Easy": return R.color.success;
            case "Medium": return R.color.warning;
            case "Hard": return R.color.error;
            default: return R.color.primary;
        }
    }

    private void loadProblems() {
        progressBar.setVisibility(View.VISIBLE);

        localDB = StriverA2ZDatabase.getInstance();
        allProblems.clear();
        allProblems.addAll(localDB.getAllProblems());

        Log.e("LOAD", "Problems loaded = " + allProblems.size());

        selectedTopics.clear(); // show all by default
        applyFilters();

        progressBar.setVisibility(View.GONE);
    }

    private void applyFilters() {
        filteredProblems.clear();

        for (DSAProblem p : allProblems) {

            if (!selectedTopics.isEmpty()) {
                boolean match = false;
                for (String ui : selectedTopics) {
                    if (p.getTopicId().equals(mapTopic(ui))) {
                        match = true;
                        break;
                    }
                }
                if (!match) continue;
            }

            if (!selectedDifficulties.isEmpty()
                    && !selectedDifficulties.contains(p.getDifficulty()))
                continue;

            filteredProblems.add(p);
        }

        sortProblems();

        // CRITICAL FIX (COPY LIST)
        adapter.updateList(new ArrayList<>(filteredProblems));

        // FIX: Now tvEmpty is LinearLayout, but setVisibility works on both
        tvEmpty.setVisibility(filteredProblems.isEmpty() ? View.VISIBLE : View.GONE);
        updateStats();
    }

    private void sortProblems() {
        if ("random".equals(currentSort)) {
            Collections.shuffle(filteredProblems);
            return;
        }
        Collections.sort(filteredProblems, (a, b) -> {
            switch (currentSort) {
                case "acceptance rate":
                    return Double.compare(b.getAcceptanceRate(), a.getAcceptanceRate());
                case "frequency":
                    return Double.compare(b.getFrequency(), a.getFrequency());
                default:
                    return diffVal(a) - diffVal(b);
            }
        });
    }

    private int diffVal(DSAProblem p) {
        switch (p.getDifficulty().toLowerCase()) {
            case "easy": return 1;
            case "medium": return 2;
            case "hard": return 3;
        }
        return 0;
    }

    private void updateStats() {
        int e=0,m=0,h=0;
        for (DSAProblem p : filteredProblems) {
            switch (p.getDifficulty()) {
                case "Easy": e++; break;
                case "Medium": m++; break;
                case "Hard": h++; break;
            }
        }
        tvStats.setText("📊 Total: " + filteredProblems.size()
                + "  🟢 E:" + e + "  🟡 M:" + m + "  🔴 H:" + h);
    }

    private String mapTopic(String ui) {
        switch (ui) {
            case "Arrays": return "arrays";
            case "Linked Lists": return "linkedlists";
            case "Dynamic Programming": return "dp";
            case "Stacks & Queues": return "stacks";
            case "Bit Manipulation": return "bit";
            default: return ui.toLowerCase().replace(" ", "");
        }
    }

    @Override
    public void onProblemClick(DSAProblem p) {
        open(p);
    }

    @Override
    public void onSolveClick(DSAProblem p) {
        open(p);
    }

    @Override
    public void onBookmarkClick(DSAProblem p, boolean b) {
        if (!firestoreEnabled || auth.getCurrentUser() == null) {
            Toast.makeText(this, "Sign in to sync bookmarks", Toast.LENGTH_SHORT).show();
            return;
        }
        String userId = auth.getCurrentUser().getUid();
        com.google.firebase.firestore.DocumentReference reference = firestore.collection("users")
                .document(userId).collection("bookmarks").document(p.getId());
        if (b) {
            Map<String, Object> bookmark = new HashMap<>();
            bookmark.put("problemId", p.getId());
            bookmark.put("topicId", p.getTopicId() == null ? "" : p.getTopicId());
            bookmark.put("title", p.getTitle());
            bookmark.put("bookmarked", true);
            bookmark.put("timestamp", new Date());
            reference.set(bookmark).addOnFailureListener(error -> {
                adapter.setBookmarkState(p.getId(), false);
                Toast.makeText(this, "Could not save bookmark", Toast.LENGTH_SHORT).show();
            });
        } else {
            reference.delete().addOnFailureListener(error -> {
                adapter.setBookmarkState(p.getId(), true);
                Toast.makeText(this, "Could not remove bookmark", Toast.LENGTH_SHORT).show();
            });
        }
    }

    @Override
    public void onSolutionClick(DSAProblem p) {}

    private void open(DSAProblem p) {
        Intent i = new Intent(this, DSASpecificCompilerActivity.class);
        i.putExtra("problemId", p.getId());
        startActivity(i);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
