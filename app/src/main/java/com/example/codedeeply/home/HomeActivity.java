package com.example.codedeeply.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.codedeeply.R;
import com.example.codedeeply.auth.LoginActivity;
import com.example.codedeeply.dsa.DSAHomeActivity;
import com.example.codedeeply.model.Language;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.util.AccountDataSync;
import com.example.codedeeply.util.AccountPreferences;
import com.example.codedeeply.tutorial.TutorialActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.*;

public class HomeActivity extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;
    private TextView welcomeTextView;
    private EditText etSearch;
    private View layoutSearch;
    private SwipeRefreshLayout swipeRefresh;
    private LanguageAdapter adapter;
    private List<Language> languageList = new ArrayList<>();
    private String userName = "User";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        initializeViews();
        setupToolbar();
        loadUserData();
        setupLanguageList();
        setupSearchFunctionality();
        setupSwipeRefresh();
        setupBottomNavigation();
        updateStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        AccountDataSync.syncNow(this);
    }

    private void initializeViews() {
        welcomeTextView = findViewById(R.id.tvWelcome);
        etSearch = findViewById(R.id.etSearch);
        layoutSearch = findViewById(R.id.layoutSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        // Toolbar icons
        ImageView ivSearch = findViewById(R.id.ivSearch);
        ImageView ivProfile = findViewById(R.id.ivProfile);

        ivSearch.setOnClickListener(v -> toggleSearch());
        ivProfile.setOnClickListener(v -> showProfile());

        findViewById(R.id.btnStartLearning).setOnClickListener(v -> openCompiler());
        findViewById(R.id.btnOpenProjects).setOnClickListener(v -> AppNavigator.openWebBuilder(this));
        findViewById(R.id.btnExploreDsa).setOnClickListener(v -> AppNavigator.openDsaHome(this));
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    private void loadUserData() {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            return;
        }

        String displayName = currentUser.getDisplayName();
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = getIntent().getStringExtra("display_name");
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            displayName = null;
        }
        if (displayName == null) {
            welcomeTextView.setText("Welcome back!");
        } else {
            welcomeTextView.setText("Welcome, " + displayName + "!");
        }

        db.collection("users").document(currentUser.getUid())
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists() && document.contains("name")) {
                        userName = document.getString("name");
                        welcomeTextView.setText("Welcome, " + userName + "!");
                    }
                }
            });
    }

    private void setupLanguageList() {
        RecyclerView recyclerView = findViewById(R.id.rvLanguages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadLanguages();

        adapter = new LanguageAdapter(languageList, language -> {
            AppNavigator.openLanguageDetail(this, language.getName(), language.getIconResId());
        });

        recyclerView.setAdapter(adapter);
    }



    private void setupSearchFunctionality() {
        etSearch.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filter(s.toString());
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });

        findViewById(R.id.ivCloseSearch).setOnClickListener(v -> {
            toggleSearch();
            etSearch.setText("");
        });
    }

    private void toggleSearch() {
        if (layoutSearch.getVisibility() == View.VISIBLE) {
            layoutSearch.setVisibility(View.GONE);
            etSearch.setText("");
            if (adapter != null) {
                adapter.filter("");
            }
        } else {
            layoutSearch.setVisibility(View.VISIBLE);
            etSearch.requestFocus();
            // Show keyboard
            android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            imm.showSoftInput(etSearch, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(() -> {
            loadLanguages();
            updateStats();
            swipeRefresh.setRefreshing(false);
        });
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        AppNavigator.connectMainNavigation(this, bottomNav, R.id.nav_home);
    }
    private void loadLanguages() {
        languageList.clear();

        // Keep a stable source list so repeated searches never discard items.
        languageList.add(new Language("Python", "Easy to learn, versatile", R.drawable.ic_python, 0f, 1, "General"));
        languageList.add(new Language("Java", "Object-oriented, platform independent", R.drawable.ic_java, 0f, 3, "General"));
        languageList.add(new Language("JavaScript", "Web development, dynamic", R.drawable.ic_javascript, 0f, 2, "Web"));
        languageList.add(new Language("C++", "High performance, systems programming", R.drawable.ic_cpp, 0f, 4, "Systems"));
        languageList.add(new Language("C", "Foundational, low-level", R.drawable.ic_c, 0f, 4, "Systems"));
        languageList.add(new Language("HTML", "Web page structure", R.drawable.ic_html, 0f, 1, "Web"));
        languageList.add(new Language("CSS", "Web styling", R.drawable.ic_css, 0f, 2, "Web"));
        languageList.add(new Language("SQL", "Database management", R.drawable.ic_sql, 0f, 2, "Database"));
        if (adapter != null) adapter.setLanguages(languageList);
    }
    private void updateStats() {
        // Dashboard metrics are omitted until backed by real user progress.
    }




    private void handleLogout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                AppNavigator.logout(this);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            String message = "Name: " + userName + "\n" + "Email: " + user.getEmail();

            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Profile Information")
                .setMessage(message)
                .setPositiveButton("Close", null)
                .setNeutralButton("Log out", (dialog, which) -> handleLogout())
                .show();
        }
    }

    private void showHelp() {
        Intent intent = new Intent(this, HelpActivity.class);
        startActivity(intent);
    }

    private void showTutorials() {
        Intent intent = new Intent(this, TutorialActivity.class);
        startActivity(intent);
    }

    private void openCompiler() {
        String language = AccountPreferences.get(this, "dsa_local_settings")
                .getString("default_language", "Java");
        AppNavigator.openCompiler(this, language.toLowerCase(Locale.ROOT), null);
    }

    private void openQuizzes() {
        AppNavigator.openQuiz(this, "General");
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() == null) {
            AppNavigator.openLogin(this);
            finish();
        }
    }

    // Grid spacing item decoration class
    public static class GridSpacingItemDecoration extends RecyclerView.ItemDecoration {
        private int spanCount;
        private int spacing;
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
                if (position < spanCount) {
                    outRect.top = spacing;
                }
                outRect.bottom = spacing;
            } else {
                outRect.left = column * spacing / spanCount;
                outRect.right = spacing - (column + 1) * spacing / spanCount;
                if (position >= spanCount) {
                    outRect.top = spacing;
                }
            }
        }
    }
}
