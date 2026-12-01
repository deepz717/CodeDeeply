package com.example.codedeeply.webbuilder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.documentfile.provider.DocumentFile;
import com.example.codedeeply.R;
import com.example.codedeeply.navigation.AppNavigator;
import com.example.codedeeply.webbuilder.utils.WorkspaceManager;

public class WorkspaceSetupActivity extends AppCompatActivity {

    private TextView tvSelectedPath;
    private Button btnSelectWorkspace, btnContinue;
    private Uri selectedWorkspaceUri;
    private WorkspaceManager workspaceManager;

    // FIX: Changed from ActivityResultLauncher<String> to ActivityResultLauncher<Uri>
    private final ActivityResultLauncher<Uri> openDocumentTree =
            registerForActivityResult(new ActivityResultContracts.OpenDocumentTree(), uri -> {
                if (uri != null) {
                    selectedWorkspaceUri = uri;
                    tvSelectedPath.setText(getFolderName(uri));
                    btnContinue.setEnabled(true);
                    Toast.makeText(this, "Workspace selected!", Toast.LENGTH_SHORT).show();
                } else if (selectedWorkspaceUri == null) {
                    Toast.makeText(this, "No workspace selected", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Current workspace kept", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workspace_setup);

        workspaceManager = WorkspaceManager.getInstance(this);

        // Check if workspace already exists
        boolean forceSelection = getIntent().getBooleanExtra(
                AppNavigator.EXTRA_FORCE_WORKSPACE_SELECTION, false);
        if (workspaceManager.hasWorkspace() && !forceSelection) {
            navigateToWebBuilder();
            return;
        }

        initViews();
        setupToolbar();
    }

    private void initViews() {
        tvSelectedPath = findViewById(R.id.tvSelectedPath);
        btnSelectWorkspace = findViewById(R.id.btnSelectWorkspace);
        btnContinue = findViewById(R.id.btnContinue);

        Uri existingWorkspace = workspaceManager.getWorkspaceUri();
        if (existingWorkspace != null) {
            selectedWorkspaceUri = existingWorkspace;
            tvSelectedPath.setText(getFolderName(existingWorkspace));
            btnContinue.setEnabled(true);
        }

        btnSelectWorkspace.setOnClickListener(v -> selectWorkspace());
        btnContinue.setOnClickListener(v -> {
            if (selectedWorkspaceUri != null) {
                workspaceManager.setWorkspaceUri(selectedWorkspaceUri);
                navigateToWebBuilder();
            } else {
                Toast.makeText(this, "Please select a workspace folder first", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Setup Workspace");
            getSupportActionBar().setDisplayHomeAsUpEnabled(false);
        }
    }

    private void selectWorkspace() {
        openDocumentTree.launch(selectedWorkspaceUri);
    }

    private String getFolderName(Uri uri) {
        DocumentFile folder = DocumentFile.fromTreeUri(this, uri);
        if (folder != null && folder.getName() != null && !folder.getName().trim().isEmpty()) {
            return folder.getName();
        }
        String segment = uri.getLastPathSegment();
        return segment == null || segment.isEmpty() ? uri.toString() : segment;
    }

    private void navigateToWebBuilder() {
        Intent intent = new Intent(this, WebBuilderActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
