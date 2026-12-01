package com.example.codedeeply.webbuilder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.webbuilder.adapters.ProjectAdapter;
import com.example.codedeeply.webbuilder.models.Project;
import com.example.codedeeply.webbuilder.utils.WorkspaceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class WebBuilderActivity extends AppCompatActivity implements ProjectAdapter.OnProjectClickListener {

    private RecyclerView rvProjects;
    private ProgressBar progressBar;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMessage;
    private FloatingActionButton fabAddProject;

    private ProjectAdapter adapter;
    private WorkspaceManager workspaceManager;
    private List<Project> projects;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private int loadGeneration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_builder);

        workspaceManager = WorkspaceManager.getInstance(this);

        // Check if workspace is set up
        if (!workspaceManager.hasWorkspace()) {
            navigateToWorkspaceSetup(false, true);
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadProjects();
    }

    private void initViews() {
        rvProjects = findViewById(R.id.rvProjects);
        progressBar = findViewById(R.id.progressBar);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        fabAddProject = findViewById(R.id.fabAddProject);
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        AppNavigator.connectMainNavigation(this, bottomNavigation, R.id.nav_web_builder);

        fabAddProject.setOnClickListener(v -> showCreateProjectDialog());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        findViewById(R.id.ivRefresh).setOnClickListener(v -> loadProjects());
        findViewById(R.id.ivOpenWorkspace).setOnClickListener(v -> openWorkspaceInFileManager());
        findViewById(R.id.ivSettings).setOnClickListener(v -> showSettingsDialog());
    }

    private void setupRecyclerView() {
        rvProjects.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProjectAdapter(this);
        rvProjects.setAdapter(adapter);
    }

    private void loadProjects() {
        progressBar.setVisibility(View.VISIBLE);
        int generation = ++loadGeneration;
        ioExecutor.execute(() -> {
            List<Project> loaded;
            try {
                loaded = workspaceManager.getProjects();
            } catch (Exception error) {
                runOnUiThread(() -> {
                    if (generation != loadGeneration || isFinishing() || isDestroyed()) return;
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Could not read workspace: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
                return;
            }
            runOnUiThread(() -> {
                if (generation != loadGeneration || isFinishing() || isDestroyed()) return;
                projects = loaded == null ? java.util.Collections.emptyList() : loaded;
                adapter.setProjects(projects);
                updateEmptyState();
                progressBar.setVisibility(View.GONE);
            });
        });
    }

    private void updateEmptyState() {
        if (projects.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvProjects.setVisibility(View.GONE);
            tvEmptyMessage.setText("No projects yet.\nTap the + button to create your first website!");
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvProjects.setVisibility(View.VISIBLE);
        }
    }

    private void showCreateProjectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_create_project, null);
        com.google.android.material.textfield.TextInputEditText etProjectName = view.findViewById(R.id.etProjectName);

        builder.setTitle("Create New Website")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = etProjectName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        createProject(name);
                    } else {
                        Toast.makeText(this, "Please enter a project name", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void createProject(String name) {
        progressBar.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            Project project = workspaceManager.createProject(name);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                if (project != null) {
                    Toast.makeText(this, "Project created successfully!", Toast.LENGTH_SHORT).show();
                    loadProjects();
                } else Toast.makeText(this, "Failed to create project", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void openWorkspaceInFileManager() {
        if (workspaceManager.getWorkspaceUri() != null) {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(workspaceManager.getWorkspaceUri());
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No file manager app found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Workspace Settings")
                .setMessage("Current workspace:\n" + workspaceManager.getWorkspaceUri())
                .setPositiveButton("Change Workspace", (dialog, which) -> {
                    navigateToWorkspaceSetup(true, false);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void navigateToWorkspaceSetup(boolean forceSelection, boolean finishCurrent) {
        AppNavigator.openWorkspaceSetup(this, forceSelection);
        if (finishCurrent) finish();
    }

    @Override
    public void onProjectClick(Project project) {
        AppNavigator.openProject(this, project.getName(), project.getUri().toString());
    }

    @Override
    public void onProjectDelete(Project project) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Project")
                .setMessage("Are you sure you want to delete '" + project.getName() + "'?\nThis action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    progressBar.setVisibility(View.VISIBLE);
                    ioExecutor.execute(() -> {
                        boolean deleted = workspaceManager.deleteProject(project);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(this, deleted ? "Project deleted" : "Failed to delete project", Toast.LENGTH_SHORT).show();
                            if (deleted) loadProjects();
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onProjectRename(Project project) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        com.google.android.material.textfield.TextInputEditText etNewName = view.findViewById(R.id.etNewName);
        etNewName.setText(project.getName());

        builder.setTitle("Rename Project")
                .setView(view)
                .setPositiveButton("Rename", (dialog, which) -> {
                    String newName = etNewName.getText().toString().trim();
                    if (!newName.isEmpty() && !newName.equals(project.getName())) {
                        progressBar.setVisibility(View.VISIBLE);
                        ioExecutor.execute(() -> {
                            boolean renamed = workspaceManager.renameProject(project, newName);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, renamed ? "Project renamed" : "Failed to rename", Toast.LENGTH_SHORT).show();
                                if (renamed) loadProjects();
                            });
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onProjectDuplicate(Project project) {
        progressBar.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            Project duplicate = workspaceManager.duplicateProject(project);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, duplicate != null ? "Project duplicated" : "Failed to duplicate", Toast.LENGTH_SHORT).show();
                if (duplicate != null) loadProjects();
            });
        });
    }

    @Override
    public void onProjectShare(Project project) {
        if (workspaceManager.getWorkspaceUri() != null) {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_STREAM, project.getUri());
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share " + project.getName()));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (workspaceManager.hasWorkspace()) {
            loadProjects();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (workspaceManager != null && workspaceManager.hasWorkspace()) {
            loadProjects();
        } else if (workspaceManager != null) {
            navigateToWorkspaceSetup(false, true);
        }
    }

    @Override
    protected void onDestroy() {
        loadGeneration++;
        ioExecutor.shutdown();
        super.onDestroy();
    }
}
