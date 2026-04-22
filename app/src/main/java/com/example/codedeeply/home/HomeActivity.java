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
import androidx.recyclerview.widget.*;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.codedeeply.R;
import com.example.codedeeply.auth.LoginActivity;
import com.example.codedeeply.dsa.DSAHomeActivity;
import com.example.codedeeply.model.Language;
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
    private TextView tvProgressPercent, tvQuizCount, tvExecutionCount;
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

    private void initializeViews() {
        welcomeTextView = findViewById(R.id.tvWelcome);
        tvProgressPercent = findViewById(R.id.tvProgressPercent);
        tvQuizCount = findViewById(R.id.tvQuizCount);
        tvExecutionCount = findViewById(R.id.tvExecutionCount);
        etSearch = findViewById(R.id.etSearch);
        layoutSearch = findViewById(R.id.layoutSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        // Toolbar icons
        ImageView ivSearch = findViewById(R.id.ivSearch);
        ImageView ivNotification = findViewById(R.id.ivNotification);

        ivSearch.setOnClickListener(v -> toggleSearch());
        ivNotification.setOnClickListener(v -> showNotifications());

        findViewById(R.id.tvViewAll).setOnClickListener(v -> showAllLanguages());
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
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        welcomeTextView.setText("Welcome, " + currentUser.getEmail());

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
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.grid_spacing);
        recyclerView.addItemDecoration(new GridSpacingItemDecoration(2, spacingInPixels, true));

        loadLanguages();

        adapter = new LanguageAdapter(languageList, language -> {
            Intent intent = new Intent(this, LanguageDetailActivity.class);
            intent.putExtra("language", language.getName());
            intent.putExtra("language_icon", language.getIconResId());
            startActivity(intent);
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
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                // Already on home
                return true;
            } else if (id == R.id.nav_dsa_home) {
                // Navigate to DSA Home
                Intent intent = new Intent(this, DSAHomeActivity.class);
                startActivity(intent);
                return true;
            } else if (id == R.id.nav_practice) {
                // Open Practice (Compiler)
                openCompiler();
                return true;

            } else if (id == R.id.nav_quiz) {
                openQuizzes();
                return true;
            } else if (id == R.id.nav_profile) {
                showProfile();
                return true;
            }
            return false;
        });
    }
    private void loadLanguages() {
        languageList.clear();

        // Add languages with appropriate colors
        languageList.add(new Language("Python", "Easy to learn, versatile", R.drawable.ic_python, 4.5f, 1, "General"));
        languageList.add(new Language("Java", "Object-oriented, platform independent", R.drawable.ic_java, 4.2f, 3, "General"));
        languageList.add(new Language("JavaScript", "Web development, dynamic", R.drawable.ic_javascript, 4.3f, 2, "Web"));
        languageList.add(new Language("C++", "High performance, systems programming", R.drawable.ic_cpp, 4.0f, 4, "Systems"));
        languageList.add(new Language("C", "Foundational, low-level", R.drawable.ic_c, 3.8f, 4, "Systems"));
        languageList.add(new Language("HTML", "Web page structure", R.drawable.ic_html, 4.5f, 1, "Web"));
        languageList.add(new Language("CSS", "Web styling", R.drawable.ic_css, 4.4f, 2, "Web"));
        languageList.add(new Language("SQL", "Database management", R.drawable.ic_sql, 4.1f, 2, "Database"));

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }
    private void updateStats() {
        // For demo purposes - in real app, fetch from Firestore
        tvProgressPercent.setText("65%");
        tvQuizCount.setText("8");
        tvExecutionCount.setText("42");
    }




    private void handleLogout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", (dialog, which) -> {
                auth.signOut();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void showProfile() {
        FirebaseUser user = auth.getCurrentUser();
        if (user != null) {
            String message = "Name: " + userName + "\n" +
                "Email: " + user.getEmail() + "\n" +
                "User ID: " + user.getUid().substring(0, 8) + "...";

            new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Profile Information")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
        }
    }

    private void showHelp() {
        Intent intent = new Intent(this, HelpActivity.class);
        startActivity(intent);
    }

    private void showNotifications() {
        // Implement notifications
        android.widget.Toast.makeText(this, "No new notifications", android.widget.Toast.LENGTH_SHORT).show();
    }

    private void showAllLanguages() {
        // Show all languages (already showing)
        android.widget.Toast.makeText(this, "Showing all languages", android.widget.Toast.LENGTH_SHORT).show();
    }

    private void showTutorials() {
        Intent intent = new Intent(this, TutorialActivity.class);
        startActivity(intent);
    }

    private void openCompiler() {
        Intent intent = new Intent(this, com.example.codedeeply.compiler.CompilerActivity.class);
        intent.putExtra("language", "python");
        startActivity(intent);
    }

    private void openQuizzes() {
        Intent intent = new Intent(this, com.example.codedeeply.quiz.QuizActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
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
