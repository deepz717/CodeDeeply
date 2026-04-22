package com.example.codedeeply.dsa;

import android.content.Intent;
import android.os.Bundle;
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
    private TextView tvEmpty, tvStats;
    private ChipGroup chipGroupTopics, chipGroupDifficulty;
    private Spinner spinnerSort;

    private final List<DSAProblem> allProblems = new ArrayList<>();
    private final List<DSAProblem> filteredProblems = new ArrayList<>();

    private DSAProblemAdapter adapter;
    private StriverA2ZDatabase localDB;

    // 🔥 Firebase (SAFE)
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;
    private boolean firestoreEnabled = false;

    private final Set<String> selectedTopics = new HashSet<>();
    private final Set<String> selectedDifficulties = new HashSet<>();
    private String currentSort = "difficulty";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dsa_practice);

        initFirebaseSafe();
        initViews();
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
        tvEmpty = findViewById(R.id.tvEmpty);
        tvStats = findViewById(R.id.tvStats);
        chipGroupTopics = findViewById(R.id.chipGroupTopics);
        chipGroupDifficulty = findViewById(R.id.chipGroupDifficulty);
        spinnerSort = findViewById(R.id.spinnerSort);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        Objects.requireNonNull(getSupportActionBar()).setTitle("DSA Practice");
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
            @Override public void onItemSelected(AdapterView<?> p, View v, int i, long l) {
                currentSort = p.getItemAtPosition(i).toString().toLowerCase();
                applyFilters();
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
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
            chip.setOnClickListener(v -> {
                if (chip.isChecked()) selectedTopics.add(t);
                else selectedTopics.remove(t);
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
            chip.setOnClickListener(v -> {
                if (chip.isChecked()) selectedDifficulties.add(d);
                else selectedDifficulties.remove(d);
                applyFilters();
            });
            chipGroupDifficulty.addView(chip);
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

        // 🔥 CRITICAL FIX (COPY LIST)
        adapter.updateList(new ArrayList<>(filteredProblems));

        tvEmpty.setVisibility(filteredProblems.isEmpty() ? View.VISIBLE : View.GONE);
        updateStats();
    }

    private void sortProblems() {
        Collections.sort(filteredProblems, (a, b) -> {
            switch (currentSort) {
                case "acceptance rate":
                    return Double.compare(b.getAcceptanceRate(), a.getAcceptanceRate());
                case "frequency":
                    return Double.compare(b.getFrequency(), a.getFrequency());
                case "random":
                    return new Random().nextInt(3) - 1;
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
        tvStats.setText("Total: " + filteredProblems.size()
            + " • Easy:" + e + " Medium:" + m + " Hard:" + h);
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

    @Override public void onProblemClick(DSAProblem p) { open(p); }
    @Override public void onSolveClick(DSAProblem p) { open(p); }
    @Override public void onBookmarkClick(DSAProblem p, boolean b) {
        if (!firestoreEnabled || auth.getCurrentUser() == null) return;
        // Firestore safe – no crash if disabled
    }
    @Override public void onSolutionClick(DSAProblem p) {}

    private void open(DSAProblem p) {
        Intent i = new Intent(this, DSASpecificCompilerActivity.class);
        i.putExtra("problemId", p.getId());
        startActivity(i);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) finish();
        return true;
    }
}
