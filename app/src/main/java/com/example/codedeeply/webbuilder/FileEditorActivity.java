package com.example.codedeeply.webbuilder;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import com.example.codedeeply.webbuilder.models.ProjectFile;
import com.example.codedeeply.webbuilder.utils.WorkspaceManager;
import com.example.codedeeply.editor.CodeEditorView;
import com.google.android.material.button.MaterialButton;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.ArrayDeque;
import android.text.Editable;
import android.text.TextWatcher;

public class FileEditorActivity extends AppCompatActivity {

    private TextView tvFileName;
    private TextView tvFileType;
    private CodeEditorView codeEditor;
    private ProgressBar progressBar;

    // FIX: Changed from MaterialButton to ImageView for btnSave (since it's an ImageView in XML)
    private ImageView btnSave;
    private MaterialButton btnFormat, btnUndo, btnRedo;

    private WorkspaceManager workspaceManager;
    private ProjectFile currentFile;
    private String originalContent;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private boolean saving;
    private boolean suppressHistory;
    private String historyCurrent;
    private final ArrayDeque<String> undoHistory = new ArrayDeque<>();
    private final ArrayDeque<String> redoHistory = new ArrayDeque<>();
    private final Handler historyHandler = new Handler(Looper.getMainLooper());
    private final Runnable commitHistoryRunnable = this::commitHistorySnapshot;
    private static final int HISTORY_LIMIT = 60;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_file_editor);

        workspaceManager = WorkspaceManager.getInstance(this);

        String fileUri = getIntent().getStringExtra("file_uri");
        String fileName = getIntent().getStringExtra("file_name");

        if (fileUri == null || fileName == null) {
            Toast.makeText(this, "File not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentFile = new ProjectFile(fileName, Uri.parse(fileUri), false);

        initViews();
        setupToolbar();
        loadFile();
        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        if (saving) {
                            Toast.makeText(FileEditorActivity.this, "Save is still in progress", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (originalContent == null) {
                            Toast.makeText(FileEditorActivity.this, "File is still loading", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (!codeEditor.getText().toString().equals(originalContent)) {

                            new AlertDialog.Builder(FileEditorActivity.this)
                                    .setTitle("Unsaved Changes")
                                    .setMessage("You have unsaved changes. Save before leaving?")
                                    .setPositiveButton("Save", (dialog, which) -> {
                                        saveFile(FileEditorActivity.this::finish);
                                    })
                                    .setNegativeButton("Discard", (dialog, which) -> {
                                        finish();
                                    })
                                    .setNeutralButton("Cancel", null)
                                    .show();

                        } else {
                            finish();
                        }

                    }
                });
    }

    private void initViews() {
        tvFileName = findViewById(R.id.tvFileName);
        tvFileType = findViewById(R.id.tvFileType);
        codeEditor = findViewById(R.id.codeEditor);
        progressBar = findViewById(R.id.progressBar);

        // FIX: btnSave is ImageView in XML
        btnSave = findViewById(R.id.btnSave);
        btnFormat = findViewById(R.id.btnFormat);
        btnUndo = findViewById(R.id.btnUndo);
        btnRedo = findViewById(R.id.btnRedo);

        tvFileName.setText(currentFile.getName());
        codeEditor.setTheme("dark");
        codeEditor.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateFileStatus();
                if (!suppressHistory) {
                    historyHandler.removeCallbacks(commitHistoryRunnable);
                    historyHandler.postDelayed(commitHistoryRunnable, 450);
                }
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        btnSave.setOnClickListener(v -> saveFile());
        btnFormat.setOnClickListener(v -> formatCode());
        btnUndo.setOnClickListener(v -> undo());
        btnRedo.setOnClickListener(v -> redo());
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void loadFile() {
        progressBar.setVisibility(View.VISIBLE);
        codeEditor.setEnabled(false);
        btnSave.setEnabled(false);

        // Set language for syntax highlighting
        String name = currentFile.getName().toLowerCase();
        if (name.endsWith(".html")) {
            codeEditor.setLanguage("html");
        } else if (name.endsWith(".css")) {
            codeEditor.setLanguage("css");
        } else if (name.endsWith(".js")) {
            codeEditor.setLanguage("javascript");
        } else {
            codeEditor.setLanguage("text");
        }

        ioExecutor.execute(() -> {
            String content = workspaceManager.readFileContent(currentFile);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                codeEditor.setEnabled(true);
                btnSave.setEnabled(true);
                if (content != null) {
                    originalContent = content;
                    suppressHistory = true;
                    codeEditor.setText(content);
                    suppressHistory = false;
                    historyCurrent = content;
                    undoHistory.clear();
                    redoHistory.clear();
                    updateFileStatus();
                } else Toast.makeText(this, "Failed to load file", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void saveFile() {
        saveFile(null);
    }

    private void saveFile(Runnable afterSave) {
        if (saving) return;
        if (originalContent == null) {
            Toast.makeText(this, "File is still loading", Toast.LENGTH_SHORT).show();
            return;
        }
        String content = codeEditor.getText();

        if (content.equals(originalContent)) {
            Toast.makeText(this, "No changes to save", Toast.LENGTH_SHORT).show();
            if (afterSave != null) afterSave.run();
            return;
        }

        saving = true;
        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);
        ioExecutor.execute(() -> {
            boolean saved = workspaceManager.writeFileContent(currentFile, content);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                saving = false;
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                if (saved) {
                    originalContent = content;
                    updateFileStatus();
                    currentFile.setModifiedAt(System.currentTimeMillis());
                    Toast.makeText(this, "File saved!", Toast.LENGTH_SHORT).show();
                    if (afterSave != null) afterSave.run();
                } else Toast.makeText(this, "Failed to save file", Toast.LENGTH_SHORT).show();
            });
        });
    }

    private void formatCode() {
        String content = codeEditor.getText();
        // Basic formatting - clean up spaces and indentation
        content = content.replaceAll("\\s+$", "");
        content = content.replaceAll("\\n\\s*\\n", "\n\n");
        codeEditor.setText(content);
        Toast.makeText(this, "Code formatted", Toast.LENGTH_SHORT).show();
    }

    private void undo() {
        historyHandler.removeCallbacks(commitHistoryRunnable);
        commitHistorySnapshot();
        if (undoHistory.isEmpty()) {
            Toast.makeText(this, "Nothing to undo", Toast.LENGTH_SHORT).show();
            return;
        }
        redoHistory.push(codeEditor.getText());
        applyHistoryText(undoHistory.pop());
    }

    private void redo() {
        historyHandler.removeCallbacks(commitHistoryRunnable);
        commitHistorySnapshot();
        if (redoHistory.isEmpty()) {
            Toast.makeText(this, "Nothing to redo", Toast.LENGTH_SHORT).show();
            return;
        }
        undoHistory.push(codeEditor.getText());
        applyHistoryText(redoHistory.pop());
    }

    private void commitHistorySnapshot() {
        if (suppressHistory) return;
        String current = codeEditor.getText();
        if (historyCurrent != null && !historyCurrent.equals(current)) {
            undoHistory.push(historyCurrent);
            while (undoHistory.size() > HISTORY_LIMIT) undoHistory.removeLast();
            redoHistory.clear();
            historyCurrent = current;
        }
    }

    private void applyHistoryText(String content) {
        suppressHistory = true;
        codeEditor.setText(content);
        suppressHistory = false;
        historyCurrent = content;
        updateFileStatus();
    }

    private void updateFileStatus() {
        if (tvFileType == null || currentFile == null) return;
        String extension = currentFile.getName();
        int dot = extension.lastIndexOf('.');
        extension = dot >= 0 ? extension.substring(dot + 1).toUpperCase() : "TEXT";
        boolean saved = originalContent != null && originalContent.equals(codeEditor.getText());
        tvFileType.setText(extension + (saved ? " · Saved" : " · Unsaved"));
    }

    @Override
    protected void onDestroy() {
        historyHandler.removeCallbacksAndMessages(null);
        ioExecutor.shutdown();
        super.onDestroy();
    }


}
