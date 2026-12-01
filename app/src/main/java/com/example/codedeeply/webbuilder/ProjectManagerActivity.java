package com.example.codedeeply.webbuilder;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.documentfile.provider.DocumentFile;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.codedeeply.R;
import com.example.codedeeply.webbuilder.adapters.FileAdapter;
import com.example.codedeeply.webbuilder.models.Project;
import com.example.codedeeply.webbuilder.models.ProjectFile;
import com.example.codedeeply.webbuilder.utils.WorkspaceManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProjectManagerActivity extends AppCompatActivity implements FileAdapter.OnFileClickListener {

    private static final String TAG = "ProjectManager";

    private RecyclerView rvFiles;
    private ProgressBar progressBar;
    private TextView tvProjectName, tvProjectStats, tvCurrentPath, tvEmptyMessage;
    private LinearLayout layoutEmpty;
    private MaterialButton btnAddFile, btnRunWebsite, btnNavigateUp;
    private ImageView ivRefresh, ivShareProject;

    private WorkspaceManager workspaceManager;
    private Project currentProject;
    private FileAdapter adapter;
    private List<ProjectFile> files;
    private String currentPath = null;
    private final ExecutorService ioExecutor = Executors.newSingleThreadExecutor();
    private int fileLoadGeneration;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_project_manager);

        workspaceManager = WorkspaceManager.getInstance(this);

        String projectName = getIntent().getStringExtra("project_name");
        String projectUri = getIntent().getStringExtra("project_uri");

        if (projectName == null || projectUri == null) {
            Toast.makeText(this, "Project not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Log.d(TAG, "Project Name: " + projectName);
        Log.d(TAG, "Project URI: " + projectUri);

        DocumentFile projectDoc = DocumentFile.fromTreeUri(this, Uri.parse(projectUri));
        if (projectDoc == null || !projectDoc.exists()) {
            Toast.makeText(this, "Project folder not accessible", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentProject = new Project(projectName, Uri.parse(projectUri));

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadFiles();
    }

    private void initViews() {
        rvFiles = findViewById(R.id.rvFiles);
        progressBar = findViewById(R.id.progressBar);
        tvProjectName = findViewById(R.id.tvProjectName);
        tvProjectStats = findViewById(R.id.tvProjectStats);
        tvCurrentPath = findViewById(R.id.tvCurrentPath);
        tvEmptyMessage = findViewById(R.id.tvEmptyMessage);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        btnAddFile = findViewById(R.id.btnAddFile);
        btnRunWebsite = findViewById(R.id.btnRunWebsite);
        btnNavigateUp = findViewById(R.id.btnNavigateUp);
        ivRefresh = findViewById(R.id.ivRefresh);
        ivShareProject = findViewById(R.id.ivShareProject);

        tvProjectName.setText(currentProject.getName());

        btnAddFile.setOnClickListener(v -> showCreateFileDialog());
        btnRunWebsite.setOnClickListener(v -> runWebsite());
        btnNavigateUp.setOnClickListener(v -> navigateUp());

        ivRefresh.setOnClickListener(v -> loadFiles());
        ivShareProject.setOnClickListener(v -> shareProject());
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

    private void setupRecyclerView() {
        rvFiles.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FileAdapter(this);
        rvFiles.setAdapter(adapter);
    }

    private void loadFiles() {
        progressBar.setVisibility(View.VISIBLE);
        String requestedPath = currentPath;
        int generation = ++fileLoadGeneration;
        tvCurrentPath.setText(requestedPath == null ? "/" : "/" + requestedPath);
        btnNavigateUp.setVisibility(requestedPath != null ? View.VISIBLE : View.GONE);
        ioExecutor.execute(() -> {
            List<ProjectFile> loaded;
            try {
                loaded = workspaceManager.getFilesInPath(currentProject, requestedPath);
            } catch (Exception error) {
                runOnUiThread(() -> {
                    if (generation != fileLoadGeneration || isFinishing() || isDestroyed()) return;
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Could not read project files: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
                return;
            }
            runOnUiThread(() -> {
                if (generation != fileLoadGeneration || isFinishing() || isDestroyed()) return;
                files = loaded == null ? java.util.Collections.emptyList() : loaded;
                adapter.setFiles(files);
                updateStats();
                updateEmptyState();
                progressBar.setVisibility(View.GONE);
            });
        });
    }

    private void updateStats() {
        int fileCount = 0;
        int folderCount = 0;
        for (ProjectFile file : files) {
            if (file.isDirectory()) {
                folderCount++;
            } else {
                fileCount++;
            }
        }
        tvProjectStats.setText(fileCount + " files, " + folderCount + " folders");
    }

    private void updateEmptyState() {
        if (files.isEmpty()) {
            layoutEmpty.setVisibility(View.VISIBLE);
            rvFiles.setVisibility(View.GONE);
            tvEmptyMessage.setText("No files or folders in this location.\nTap the + button to add files!");
        } else {
            layoutEmpty.setVisibility(View.GONE);
            rvFiles.setVisibility(View.VISIBLE);
        }
    }

    private void navigateUp() {
        if (currentPath != null) {
            int lastSlash = currentPath.lastIndexOf("/");
            if (lastSlash > 0) {
                currentPath = currentPath.substring(0, lastSlash);
            } else {
                currentPath = null;
            }
            loadFiles();
        }
    }

    private void navigateIntoFolder(String folderName) {
        if (currentPath == null) {
            currentPath = folderName;
        } else {
            currentPath = currentPath + "/" + folderName;
        }
        loadFiles();
    }

    private void showCreateFileDialog() {
        String[] options = {"HTML File", "CSS File", "JavaScript File", "New Folder", "Import File"};

        new MaterialAlertDialogBuilder(this)
                .setTitle("Add New")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            createFile("html");
                            break;
                        case 1:
                            createFile("css");
                            break;
                        case 2:
                            createFile("js");
                            break;
                        case 3:
                            createFolder();
                            break;
                        case 4:
                            importFile();
                            break;
                    }
                })
                .show();
    }

    private void createFile(String type) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_create_file, null);
        TextInputEditText etFileName = view.findViewById(R.id.etFileName);

        String extension;
        String template;
        switch (type) {
            case "html":
                extension = ".html";
                template = "<!DOCTYPE html>\n<html>\n<head>\n    <title>New Page</title>\n</head>\n<body>\n    \n</body>\n</html>";
                break;
            case "css":
                extension = ".css";
                template = "/* Your CSS styles here */\n";
                break;
            case "js":
                extension = ".js";
                template = "// Your JavaScript code here\n";
                break;
            default:
                extension = ".txt";
                template = "";
        }

        String finalExtension = extension;
        String finalTemplate = template;

        builder.setTitle("Create " + type.toUpperCase() + " File")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = etFileName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        if (!name.endsWith(finalExtension)) {
                            name += finalExtension;
                        }
                        String finalName = name;
                        String targetPath = currentPath;
                        progressBar.setVisibility(View.VISIBLE);
                        ioExecutor.execute(() -> {
                            ProjectFile file = workspaceManager.createFileInPath(currentProject, finalName, finalTemplate, targetPath);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                progressBar.setVisibility(View.GONE);
                                if (file != null) {
                                    loadFiles();
                                    Toast.makeText(this, "File created: " + finalName, Toast.LENGTH_SHORT).show();
                                } else Toast.makeText(this, "Failed to create file", Toast.LENGTH_SHORT).show();
                            });
                        });
                    } else {
                        Toast.makeText(this, "Please enter a file name", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void createFolder() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_create_folder, null);
        TextInputEditText etFolderName = view.findViewById(R.id.etFolderName);

        builder.setTitle("Create New Folder")
                .setView(view)
                .setPositiveButton("Create", (dialog, which) -> {
                    String name = etFolderName.getText().toString().trim();
                    if (!name.isEmpty()) {
                        String targetPath = currentPath;
                        progressBar.setVisibility(View.VISIBLE);
                        ioExecutor.execute(() -> {
                            ProjectFile folder = workspaceManager.createFolderInPath(currentProject, name, targetPath);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                progressBar.setVisibility(View.GONE);
                                if (folder != null) {
                                    loadFiles();
                                    Toast.makeText(this, "Folder created: " + name, Toast.LENGTH_SHORT).show();
                                } else Toast.makeText(this, "Failed to create folder", Toast.LENGTH_SHORT).show();
                            });
                        });
                    } else {
                        Toast.makeText(this, "Please enter a folder name", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private final ActivityResultLauncher<String> importFileLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String targetPath = currentPath;
                    progressBar.setVisibility(View.VISIBLE);
                    ioExecutor.execute(() -> {
                        boolean imported = workspaceManager.importFileToPath(currentProject, uri, targetPath);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            progressBar.setVisibility(View.GONE);
                            if (imported) {
                                loadFiles();
                                Toast.makeText(this, "File imported successfully!", Toast.LENGTH_SHORT).show();
                            } else Toast.makeText(this, "Failed to import file", Toast.LENGTH_SHORT).show();
                        });
                    });
                }
            });

    private void importFile() {
        importFileLauncher.launch("*/*");
    }

    /**
     * Run website with all assets inlined
     */
    /**
     * Run website - Save to file first to avoid TransactionTooLargeException
     */
    private void runWebsite() {
        if (!btnRunWebsite.isEnabled()) return;
        btnRunWebsite.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);
        ioExecutor.execute(() -> {
            try {
                runWebsiteOnWorker();
            } catch (Exception error) {
                Log.e(TAG, "Could not build website preview", error);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    progressBar.setVisibility(View.GONE);
                    btnRunWebsite.setEnabled(true);
                    Toast.makeText(this, "Failed to generate preview: " + error.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void runWebsiteOnWorker() {
        Log.d(TAG, "=== RUNNING WEBSITE ===");
        Log.d(TAG, "Project Name: " + currentProject.getName());
        Log.d(TAG, "Project URI: " + currentProject.getUri().toString());

        // Get all files in project recursively
        List<ProjectFile> allFiles = workspaceManager.getFilesInPath(currentProject, null);
        Log.d(TAG, "Total files in project: " + allFiles.size());

        // Read all files into memory
        String html = "";
        StringBuilder cssBuilder = new StringBuilder();
        StringBuilder jsBuilder = new StringBuilder();

        // Store all files by path for asset lookup
        java.util.Map<String, ProjectFile> fileMap = new java.util.HashMap<>();
        java.util.Map<String, ProjectFile> nameMap = new java.util.HashMap<>();

        // Build the complete asset index first so CSS in nested folders can resolve
        // relative background images and font files regardless of traversal order.
        for (ProjectFile file : allFiles) {
            if (file.isDirectory()) continue;
            String name = file.getName();
            String fullPath = file.getFullPath();
            if (fullPath != null) {
                fileMap.put(fullPath.toLowerCase(java.util.Locale.ROOT), file);
                if (fullPath.startsWith("/")) {
                    fileMap.put(fullPath.substring(1).toLowerCase(java.util.Locale.ROOT), file);
                }
            }
            if (name != null) nameMap.putIfAbsent(name.toLowerCase(java.util.Locale.ROOT), file);
        }

        for (ProjectFile file : allFiles) {
            if (file.isDirectory()) continue;
            String name = file.getName();
            String fullPath = file.getFullPath();

            // Store by full path and filename
            if (fullPath != null) {
                fileMap.put(fullPath.toLowerCase(java.util.Locale.ROOT), file);
                if (fullPath.startsWith("/")) {
                    fileMap.put(fullPath.substring(1).toLowerCase(java.util.Locale.ROOT), file);
                }
            }
            nameMap.putIfAbsent(name.toLowerCase(java.util.Locale.ROOT), file);

            String lowerName = name.toLowerCase(java.util.Locale.ROOT);
            if (lowerName.endsWith(".html") || lowerName.endsWith(".htm")) {
                html = workspaceManager.readFileContent(file);
                Log.d(TAG, "✅ Found HTML: " + name);
            } else if (lowerName.endsWith(".css")) {
                String css = workspaceManager.readFileContent(file);
                if (css != null) {
                    cssBuilder.append(inlineCssAssets(css, fullPath, fileMap, nameMap)).append("\n");
                }
                Log.d(TAG, "✅ Found CSS: " + name);
            } else if (lowerName.endsWith(".js")) {
                String js = workspaceManager.readFileContent(file);
                if (js != null) {
                    jsBuilder.append(js).append("\n");
                }
                Log.d(TAG, "✅ Found JS: " + name);
            }
        }

        if (html == null || html.isEmpty()) {
            Log.e(TAG, "❌ No HTML file found!");
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                btnRunWebsite.setEnabled(true);
                Toast.makeText(this, "No HTML file found in root!", Toast.LENGTH_SHORT).show();
            });
            return;
        }

        String css = cssBuilder.toString();
        String js = jsBuilder.toString();

        // Inject CSS
        String finalHtml = html;
        if (!css.isEmpty()) {
            if (finalHtml.contains("<head>")) {
                finalHtml = finalHtml.replace("<head>", "<head>\n<style>\n" + css + "\n</style>\n");
            } else {
                finalHtml = "<style>\n" + css + "\n</style>\n" + finalHtml;
            }
            Log.d(TAG, "✅ CSS injected (" + css.length() + " chars)");
        }

        // Inject JS
        if (!js.isEmpty()) {
            String sanitizedJs = sanitizeJavaScript(js);
            if (finalHtml.contains("</body>")) {
                finalHtml = finalHtml.replace("</body>",
                        "<script>\n" + sanitizedJs + "\n</script>\n</body>");
            } else {
                finalHtml = finalHtml + "\n<script>\n" + sanitizedJs + "\n</script>";
            }
            Log.d(TAG, "✅ JS injected (" + sanitizedJs.length() + " chars)");
        }

        // Inline Images
        finalHtml = inlineImages(fileMap, nameMap, finalHtml);

        Log.d(TAG, "Final HTML length: " + finalHtml.length());

        // ============================================
        // FIX: Save HTML to file instead of passing via Intent
        // ============================================
        try {
            File cacheDir = getCacheDir();
            File htmlFile = new File(cacheDir, "preview_" + System.currentTimeMillis() + ".html");

            try (java.io.Writer writer = new java.io.OutputStreamWriter(
                    new java.io.FileOutputStream(htmlFile), java.nio.charset.StandardCharsets.UTF_8)) {
                writer.write(finalHtml);
            }

            Log.d(TAG, "HTML saved to: " + htmlFile.getAbsolutePath() + " (" + htmlFile.length() + " bytes)");

            Intent intent = new Intent(this, PreviewActivity.class);
            intent.putExtra("html_file_path", htmlFile.getAbsolutePath());
            intent.putExtra("project_name", currentProject.getName());

            Log.d(TAG, "Launching Preview with file path...");
            runOnUiThread(() -> {
                progressBar.setVisibility(View.GONE);
                btnRunWebsite.setEnabled(true);
                if (!isFinishing() && !isDestroyed()) startActivity(intent);
            });

        } catch (Exception e) {
            Log.e(TAG, "Failed to save HTML to file", e);
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                btnRunWebsite.setEnabled(true);
                Toast.makeText(this, "Failed to generate preview", Toast.LENGTH_SHORT).show();
            });
        }
    }

    private String inlineCssAssets(String css,
                                   String cssPath,
                                   java.util.Map<String, ProjectFile> fileMap,
                                   java.util.Map<String, ProjectFile> nameMap) {
        Pattern urlPattern = Pattern.compile("url\\(\\s*(['\"]?)([^'\"\\)]+)\\1\\s*\\)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = urlPattern.matcher(css);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String assetPath = matcher.group(2).trim();
            String lowerPath = assetPath.toLowerCase(java.util.Locale.ROOT);
            if (lowerPath.startsWith("data:") || lowerPath.startsWith("http:")
                    || lowerPath.startsWith("https:") || lowerPath.startsWith("//")
                    || lowerPath.startsWith("blob:") || assetPath.startsWith("#")) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }

            int suffixStart = assetPath.length();
            int queryIndex = assetPath.indexOf('?');
            int hashIndex = assetPath.indexOf('#');
            if (queryIndex >= 0) suffixStart = Math.min(suffixStart, queryIndex);
            if (hashIndex >= 0) suffixStart = Math.min(suffixStart, hashIndex);
            String lookupPath = android.net.Uri.decode(assetPath.substring(0, suffixStart));
            String baseDirectory = cssPath != null && cssPath.contains("/")
                    ? cssPath.substring(0, cssPath.lastIndexOf('/') + 1) : "";
            String combinedPath = lookupPath.startsWith("/")
                    ? lookupPath.substring(1) : baseDirectory + lookupPath;
            String normalizedPath = normalizeProjectAssetPath(combinedPath);
            ProjectFile asset = fileMap.get(normalizedPath.toLowerCase(java.util.Locale.ROOT));
            if (asset == null) {
                String fileName = normalizedPath.substring(normalizedPath.lastIndexOf('/') + 1);
                asset = nameMap.get(fileName.toLowerCase(java.util.Locale.ROOT));
            }

            String dataUri = asset == null ? null : getImageAsBase64(asset);
            if (dataUri == null) {
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }
            matcher.appendReplacement(result, Matcher.quoteReplacement("url(\"" + dataUri + "\")"));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    private String normalizeProjectAssetPath(String path) {
        Deque<String> parts = new ArrayDeque<>();
        for (String part : path.replace('\\', '/').split("/")) {
            if (part.isEmpty() || ".".equals(part)) continue;
            if ("..".equals(part)) {
                if (!parts.isEmpty()) parts.removeLast();
            } else {
                parts.addLast(part);
            }
        }
        StringBuilder normalized = new StringBuilder();
        for (String part : parts) {
            if (normalized.length() > 0) normalized.append('/');
            normalized.append(part);
        }
        return normalized.toString();
    }

    /**
     * FIXED: Inline images with proper path resolution
     */
    /**
     * FIXED: Inline images with proper escaping
     */
    private String inlineImages(java.util.Map<String, ProjectFile> fileMap,
                                java.util.Map<String, ProjectFile> nameMap,
                                String html) {
        Pattern pattern = Pattern.compile(
                "<img[^>]+src\\s*=\\s*['\"]([^'\"]+)['\"][^>]*>",
                Pattern.CASE_INSENSITIVE
        );
        Matcher matcher = pattern.matcher(html);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String src = matcher.group(1);
            Log.d(TAG, "🖼️ Processing image: " + src);

            // Skip external URLs (http, https)
            if (src.startsWith("http://") || src.startsWith("https://")) {
                Log.d(TAG, "⏭️ Skipping external URL: " + src);
                matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
                continue;
            }

            // Normalize the src path
            String normalizedSrc = normalizePath(src);
            Log.d(TAG, "Normalized src: " + normalizedSrc);

            // Try to find the file
            ProjectFile imageFile = null;

            // Try 1: Full path match
            if (normalizedSrc != null && fileMap.containsKey(normalizedSrc.toLowerCase())) {
                imageFile = fileMap.get(normalizedSrc.toLowerCase());
                Log.d(TAG, "✅ Found by full path");
            }

            // Try 2: Just the filename
            if (imageFile == null) {
                String fileName = normalizedSrc;
                if (fileName != null && fileName.contains("/")) {
                    fileName = fileName.substring(fileName.lastIndexOf("/") + 1);
                }
                if (fileName != null && nameMap.containsKey(fileName.toLowerCase())) {
                    imageFile = nameMap.get(fileName.toLowerCase());
                    Log.d(TAG, "✅ Found by filename: " + fileName);
                }
            }

            // Try 3: Iterate through all files
            if (imageFile == null) {
                for (String key : fileMap.keySet()) {
                    if (key.endsWith(normalizedSrc.toLowerCase()) ||
                            key.endsWith(normalizedSrc.substring(normalizedSrc.lastIndexOf("/") + 1).toLowerCase())) {
                        imageFile = fileMap.get(key);
                        Log.d(TAG, "✅ Found by partial match: " + key);
                        break;
                    }
                }
            }

            if (imageFile != null) {
                String base64 = getImageAsBase64(imageFile);
                if (base64 != null) {
                    // FIX: Use Matcher.quoteReplacement to escape special characters
                    String replacement = matcher.group(0).replace(src, base64);
                    matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
                    Log.d(TAG, "✅ Image inlined: " + src + " -> " + imageFile.getName());
                    continue;
                }
            }

            // If image not found, keep original
            matcher.appendReplacement(result, Matcher.quoteReplacement(matcher.group(0)));
            Log.w(TAG, "❌ Image not found: " + src);
        }
        matcher.appendTail(result);
        return result.toString();
    }
    /**
     * Get image as base64
     */
    private String getImageAsBase64(ProjectFile imageFile) {
        if (imageFile == null || imageFile.isDirectory()) return null;

        try {
            Log.d(TAG, "Converting to base64: " + imageFile.getName() + " (" + imageFile.getSize() + " bytes)");

            InputStream inputStream = getContentResolver().openInputStream(imageFile.getUri());
            if (inputStream == null) {
                Log.w(TAG, "Cannot open input stream for: " + imageFile.getName());
                return null;
            }

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] data = new byte[16384];
            int nRead;
            while ((nRead = inputStream.read(data, 0, data.length)) != -1) {
                buffer.write(data, 0, nRead);
            }
            buffer.flush();
            byte[] bytes = buffer.toByteArray();
            inputStream.close();

            // Determine MIME type
            String mimeType = getMimeType(imageFile.getName());
            String base64 = Base64.encodeToString(bytes, Base64.NO_WRAP);

            Log.d(TAG, "✅ Image converted: " + imageFile.getName() + " (" + bytes.length + " bytes, " + mimeType + ")");
            return "data:" + mimeType + ";base64," + base64;
        } catch (Exception e) {
            Log.e(TAG, "Error converting image to base64: " + imageFile.getName(), e);
            return null;
        }
    }

    /**
     * Get MIME type from filename
     */
    private String getMimeType(String fileName) {
        String lowerName = fileName.toLowerCase();
        if (lowerName.endsWith(".png")) return "image/png";
        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg")) return "image/jpeg";
        if (lowerName.endsWith(".gif")) return "image/gif";
        if (lowerName.endsWith(".svg")) return "image/svg+xml";
        if (lowerName.endsWith(".webp")) return "image/webp";
        if (lowerName.endsWith(".ico")) return "image/x-icon";
        if (lowerName.endsWith(".bmp")) return "image/bmp";
        if (lowerName.endsWith(".woff2")) return "font/woff2";
        if (lowerName.endsWith(".woff")) return "font/woff";
        if (lowerName.endsWith(".ttf")) return "font/ttf";
        if (lowerName.endsWith(".otf")) return "font/otf";
        if (lowerName.endsWith(".mp4")) return "video/mp4";
        if (lowerName.endsWith(".webm")) return "video/webm";
        if (lowerName.endsWith(".mp3")) return "audio/mpeg";
        return "application/octet-stream";
    }

    /**
     * Normalize asset path
     */
    private String normalizePath(String path) {
        if (path == null) return null;
        path = path.replaceFirst("^\\.\\/", "");
        path = path.replaceFirst("^\\/", "");
        path = path.replaceAll("\\.\\.\\/", "");
        return path;
    }

    /**
     * Sanitize JavaScript
     */
    private String sanitizeJavaScript(String js) {
        if (js == null) return "";
        js = js.replace("\uFEFF", "");
        js = js.replace("</script>", "<\\/script>");
        js = js.replace("</SCRIPT>", "<\\/SCRIPT>");
        js = js.replace("<script>", "<\\script>");
        js = js.replace("<SCRIPT>", "<\\SCRIPT>");
        js = js.replace("\0", "");
        return js;
    }

    private void shareProject() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_STREAM, currentProject.getUri());
        intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(intent, "Share " + currentProject.getName()));
    }

    @Override
    public void onFileClick(ProjectFile file) {
        if (file.isDirectory()) {
            navigateIntoFolder(file.getName());
        } else {
            openFileEditor(file);
        }
    }

    @Override
    public void onFileEdit(ProjectFile file) {
        openFileEditor(file);
    }

    @Override
    public void onFileDelete(ProjectFile file) {
        new AlertDialog.Builder(this)
                .setTitle("Delete " + file.getName())
                .setMessage("Are you sure you want to delete this " + (file.isDirectory() ? "folder" : "file") + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    progressBar.setVisibility(View.VISIBLE);
                    ioExecutor.execute(() -> {
                        boolean deleted = workspaceManager.deleteFile(file);
                        runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed()) return;
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(this, deleted ? "Deleted" : "Failed to delete", Toast.LENGTH_SHORT).show();
                            if (deleted) loadFiles();
                        });
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onFileRename(ProjectFile file) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        TextInputEditText etNewName = view.findViewById(R.id.etNewName);
        etNewName.setText(file.getName());

        builder.setTitle("Rename " + (file.isDirectory() ? "Folder" : "File"))
                .setView(view)
                .setPositiveButton("Rename", (dialog, which) -> {
                    String newName = etNewName.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        progressBar.setVisibility(View.VISIBLE);
                        ioExecutor.execute(() -> {
                            boolean renamed = workspaceManager.renameFile(file, newName);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, renamed ? "Renamed" : "Failed to rename", Toast.LENGTH_SHORT).show();
                                if (renamed) loadFiles();
                            });
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onFileCopy(ProjectFile file) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_rename, null);
        TextInputEditText etNewName = view.findViewById(R.id.etNewName);
        String fileName = file.getName();
        int dotIndex = fileName.lastIndexOf(".");
        String baseName = dotIndex > 0 ? fileName.substring(0, dotIndex) : fileName;
        String extension = dotIndex > 0 ? fileName.substring(dotIndex) : "";
        etNewName.setText(baseName + "_copy" + extension);

        builder.setTitle("Copy File")
                .setView(view)
                .setPositiveButton("Copy", (dialog, which) -> {
                    String newName = etNewName.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        String targetPath = currentPath;
                        progressBar.setVisibility(View.VISIBLE);
                        ioExecutor.execute(() -> {
                            boolean copied = workspaceManager.copyFileToPath(file, currentProject, newName, targetPath);
                            runOnUiThread(() -> {
                                if (isFinishing() || isDestroyed()) return;
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(this, copied ? "File copied" : "Failed to copy", Toast.LENGTH_SHORT).show();
                                if (copied) loadFiles();
                            });
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openFileEditor(ProjectFile file) {
        Intent intent = new Intent(this, FileEditorActivity.class);
        intent.putExtra("file_uri", file.getUri().toString());
        intent.putExtra("file_name", file.getName());
        intent.putExtra("project_uri", currentProject.getUri().toString());
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFiles();
    }

    @Override
    protected void onDestroy() {
        fileLoadGeneration++;
        ioExecutor.shutdown();
        super.onDestroy();
    }
}
