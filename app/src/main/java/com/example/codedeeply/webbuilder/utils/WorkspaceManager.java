package com.example.codedeeply.webbuilder.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.webkit.MimeTypeMap;
import androidx.documentfile.provider.DocumentFile;
import com.example.codedeeply.webbuilder.models.Project;
import com.example.codedeeply.webbuilder.models.ProjectFile;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class WorkspaceManager {
    private static final String PREF_NAME = "workspace_prefs";
    private static final String KEY_WORKSPACE_URI = "workspace_uri";

    private static WorkspaceManager instance;
    private Context context;
    private Uri workspaceUri;
    private SharedPreferences prefs;

    private WorkspaceManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(KEY_WORKSPACE_URI, null);
        if (uriString != null) {
            workspaceUri = Uri.parse(uriString);
        }
    }

    public static synchronized WorkspaceManager getInstance(Context context) {
        if (instance == null) {
            instance = new WorkspaceManager(context);
        }
        return instance;
    }

    public Uri getWorkspaceUri() {
        return workspaceUri;
    }

    public void setWorkspaceUri(Uri uri) {
        Uri previousUri = workspaceUri;
        this.workspaceUri = uri;
        if (uri == null) {
            prefs.edit().remove(KEY_WORKSPACE_URI).apply();
            if (previousUri != null) {
                try {
                    context.getContentResolver().releasePersistableUriPermission(
                            previousUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    );
                } catch (SecurityException ignored) {
                    // The permission may already have been revoked by the document provider.
                }
            }
            return;
        }

        prefs.edit().putString(KEY_WORKSPACE_URI, uri.toString()).apply();

        if (!uri.equals(previousUri)) {
            context.getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            );
        }
    }

    public boolean hasWorkspace() {
        return workspaceUri != null;
    }

    public List<Project> getProjects() {
        List<Project> projects = new ArrayList<>();
        if (workspaceUri == null) return projects;

        DocumentFile workspace = DocumentFile.fromTreeUri(context, workspaceUri);
        if (workspace == null || !workspace.exists()) return projects;

        for (DocumentFile doc : workspace.listFiles()) {
            if (doc.isDirectory()) {
                Project project = new Project(doc.getName(), doc.getUri());
                loadProjectFiles(project);
                project.setSize(calculateDirectorySize(doc));
                projects.add(project);
            }
        }
        return projects;
    }

    public Project createProject(String name) {
        if (workspaceUri == null) return null;

        DocumentFile workspace = DocumentFile.fromTreeUri(context, workspaceUri);
        if (workspace == null) return null;

        DocumentFile projectDoc = workspace.createDirectory(name);
        if (projectDoc == null) return null;

        createDefaultFiles(projectDoc);

        Project project = new Project(name, projectDoc.getUri());
        loadProjectFiles(project);
        return project;
    }

    public boolean deleteProject(Project project) {
        if (project == null || project.getUri() == null) return false;

        DocumentFile doc = DocumentFile.fromTreeUri(context, project.getUri());
        return doc != null && doc.delete();
    }

    public boolean renameProject(Project project, String newName) {
        if (project == null || project.getUri() == null) return false;

        DocumentFile doc = DocumentFile.fromTreeUri(context, project.getUri());
        if (doc == null) return false;

        return doc.renameTo(newName);
    }

    public Project duplicateProject(Project project) {
        if (project == null || project.getUri() == null || workspaceUri == null) return null;

        String newName = project.getName() + " - Copy";
        DocumentFile workspace = DocumentFile.fromTreeUri(context, workspaceUri);
        DocumentFile source = DocumentFile.fromTreeUri(context, project.getUri());
        if (workspace == null || source == null || !source.isDirectory()) return null;

        DocumentFile dest = workspace.createDirectory(newName);
        if (dest == null) return null;
        if (!copyDirectory(source, dest)) {
            // Never report a partially copied project as a successful duplicate.
            dest.delete();
            return null;
        }

        Project duplicate = new Project(newName, dest.getUri());
        loadProjectFiles(duplicate);
        duplicate.setSize(calculateDirectorySize(dest));
        return duplicate;
    }

    // ========== FILE OPERATIONS ==========

    public ProjectFile createFile(Project project, String fileName, String content) {
        return createFileInPath(project, fileName, content, null);
    }

    public ProjectFile createFileInPath(Project project, String fileName, String content, String subPath) {
        if (project == null || project.getUri() == null) return null;

        DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
        if (projectDoc == null) return null;

        DocumentFile targetDir = projectDoc;
        if (subPath != null && !subPath.isEmpty()) {
            String[] parts = subPath.split("/");
            for (String part : parts) {
                if (part.isEmpty()) continue;
                DocumentFile child = findDirectory(targetDir, part);
                if (child == null) {
                    child = targetDir.createDirectory(part);
                }
                if (child != null && child.isDirectory()) {
                    targetDir = child;
                } else {
                    return null;
                }
            }
        }

        DocumentFile fileDoc = targetDir.createFile(getMimeType(fileName), fileName);
        if (fileDoc == null) return null;

        if (content != null && !content.isEmpty()) {
            writeFileContent(fileDoc, content);
        }

        ProjectFile file = new ProjectFile(fileName, fileDoc.getUri(), false);
        file.setSize(fileDoc.length());
        file.setModifiedAt(fileDoc.lastModified());
        file.setParentPath(subPath);
        return file;
    }

    public ProjectFile createFolder(Project project, String folderName) {
        return createFolderInPath(project, folderName, null);
    }

    public ProjectFile createFolderInPath(Project project, String folderName, String parentPath) {
        if (project == null || project.getUri() == null) return null;

        DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
        if (projectDoc == null) return null;

        DocumentFile targetDir = projectDoc;
        if (parentPath != null && !parentPath.isEmpty()) {
            String[] parts = parentPath.split("/");
            for (String part : parts) {
                if (part.isEmpty()) continue;
                DocumentFile child = findDirectory(targetDir, part);
                if (child == null) {
                    child = targetDir.createDirectory(part);
                }
                if (child != null && child.isDirectory()) {
                    targetDir = child;
                } else {
                    return null;
                }
            }
        }

        DocumentFile folderDoc = targetDir.createDirectory(folderName);
        if (folderDoc == null) return null;

        ProjectFile folder = new ProjectFile(folderName, folderDoc.getUri(), true);
        folder.setParentPath(parentPath);
        return folder;
    }

    public boolean deleteFile(ProjectFile file) {
        if (file == null || file.getUri() == null) return false;

        DocumentFile doc = DocumentFile.fromTreeUri(context, file.getUri());
        if (doc == null) return false;

        if (doc.isDirectory()) {
            return deleteRecursive(doc);
        }
        return doc.delete();
    }

    private boolean deleteRecursive(DocumentFile dir) {
        boolean success = true;
        for (DocumentFile child : dir.listFiles()) {
            if (child.isDirectory()) {
                if (!deleteRecursive(child)) {
                    success = false;
                }
            } else {
                if (!child.delete()) {
                    success = false;
                }
            }
        }
        return dir.delete() && success;
    }

    public boolean renameFile(ProjectFile file, String newName) {
        if (file == null || file.getUri() == null) return false;

        DocumentFile doc = DocumentFile.fromTreeUri(context, file.getUri());
        if (doc == null) return false;

        return doc.renameTo(newName);
    }

    public String readFileContent(ProjectFile file) {
        if (file == null || file.getUri() == null) return null;

        try {
            ContentResolver resolver = context.getContentResolver();
            InputStream inputStream = resolver.openInputStream(file.getUri());
            if (inputStream == null) return null;

            try (InputStream stream = inputStream;
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = stream.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
                return output.toString(StandardCharsets.UTF_8.name());
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean writeFileContent(ProjectFile file, String content) {
        if (file == null || file.getUri() == null) return false;

        try {
            ContentResolver resolver = context.getContentResolver();
            try (OutputStream outputStream = resolver.openOutputStream(file.getUri(), "wt")) {
                if (outputStream == null) return false;
                outputStream.write(content.getBytes(StandardCharsets.UTF_8));
            }

            DocumentFile doc = DocumentFile.fromTreeUri(context, file.getUri());
            if (doc != null) {
                file.setSize(doc.length());
                file.setModifiedAt(doc.lastModified());
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean copyFile(ProjectFile source, Project targetProject, String newName) {
        return copyFileToPath(source, targetProject, newName, null);
    }

    public boolean copyFileToPath(ProjectFile source, Project targetProject, String newName, String targetPath) {
        if (source == null || targetProject == null) return false;

        String content = readFileContent(source);
        if (content == null) {
            return copyBinaryFile(source.getUri(), targetProject, newName, targetPath);
        }

        ProjectFile newFile = createFileInPath(targetProject, newName, content, targetPath);
        return newFile != null;
    }

    private boolean copyBinaryFile(Uri sourceUri, Project project, String fileName, String targetPath) {
        try {
            DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
            if (projectDoc == null) return false;

            DocumentFile targetDir = projectDoc;
            if (targetPath != null && !targetPath.isEmpty()) {
                String[] parts = targetPath.split("/");
                for (String part : parts) {
                    if (part.isEmpty()) continue;
                    DocumentFile child = findDirectory(targetDir, part);
                    if (child == null) {
                        child = targetDir.createDirectory(part);
                    }
                    if (child != null && child.isDirectory()) {
                        targetDir = child;
                    } else {
                        return false;
                    }
                }
            }

            DocumentFile destFile = targetDir.createFile(getMimeType(fileName), fileName);
            if (destFile == null) return false;

            ContentResolver resolver = context.getContentResolver();
            InputStream inputStream = resolver.openInputStream(sourceUri);
            OutputStream outputStream = resolver.openOutputStream(destFile.getUri());

            if (inputStream == null || outputStream == null) return false;

            byte[] buffer = new byte[8192];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            inputStream.close();
            outputStream.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean importFile(Project project, Uri fileUri) {
        return importFileToPath(project, fileUri, null);
    }

    public boolean importFileToPath(Project project, Uri fileUri, String targetPath) {
        if (project == null || fileUri == null) return false;

        try {
            DocumentFile source = DocumentFile.fromSingleUri(context, fileUri);
            if (source == null) return false;

            String fileName = source.getName();

            String mimeType = context.getContentResolver().getType(fileUri);
            if (mimeType != null && mimeType.startsWith("text/")) {
                String content = readFileContentFromUri(fileUri);
                if (content != null) {
                    ProjectFile newFile = createFileInPath(project, fileName, content, targetPath);
                    return newFile != null;
                }
            }

            return copyBinaryFile(fileUri, project, fileName, targetPath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ========== FIXED: Get all files recursively ==========

    public void loadProjectFiles(Project project) {
        if (project == null || project.getUri() == null) return;

        DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
        if (projectDoc == null) return;

        project.getFiles().clear();
        loadFilesRecursive(projectDoc, project, null);
    }

    private void loadFilesRecursive(DocumentFile parent, Project project, String currentPath) {
        for (DocumentFile doc : parent.listFiles()) {
            String path = currentPath == null ? doc.getName() : currentPath + "/" + doc.getName();

            if (doc.isDirectory()) {
                ProjectFile folder = new ProjectFile(doc.getName(), doc.getUri(), true);
                folder.setSize(doc.length());
                folder.setModifiedAt(doc.lastModified());
                folder.setParentPath(currentPath);
                project.addFile(folder);
                loadFilesRecursive(doc, project, path);
            } else {
                ProjectFile file = new ProjectFile(doc.getName(), doc.getUri(), false);
                file.setSize(doc.length());
                file.setModifiedAt(doc.lastModified());
                file.setParentPath(currentPath);
                project.addFile(file);
            }
        }
    }

    /**
     * FIXED: Get ALL files from directory and ALL subdirectories recursively
     */
    public List<ProjectFile> getFilesInPath(Project project, String path) {
        List<ProjectFile> result = new ArrayList<>();
        if (project == null || project.getUri() == null) return result;

        DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
        if (projectDoc == null) return result;

        DocumentFile targetDir = projectDoc;
        if (path != null && !path.isEmpty()) {
            String[] parts = path.split("/");
            for (String part : parts) {
                if (part.isEmpty()) continue;
                DocumentFile child = findDirectory(targetDir, part);
                if (child != null && child.isDirectory()) {
                    targetDir = child;
                } else {
                    return result;
                }
            }
        }

        // Recursively get ALL files from this directory and all subdirectories
        getAllFilesRecursively(targetDir, result, path);
        return result;
    }

    /**
     * Recursively get all files from directory and subdirectories
     */
    private void getAllFilesRecursively(DocumentFile dir, List<ProjectFile> result, String currentPath) {
        for (DocumentFile doc : dir.listFiles()) {
            String filePath = currentPath == null ? doc.getName() : currentPath + "/" + doc.getName();

            if (doc.isDirectory()) {
                // Add folder to result
                ProjectFile folder = new ProjectFile(doc.getName(), doc.getUri(), true);
                folder.setSize(doc.length());
                folder.setModifiedAt(doc.lastModified());
                folder.setParentPath(currentPath);
                result.add(folder);

                // Recursively get files from subfolder
                getAllFilesRecursively(doc, result, filePath);
            } else {
                ProjectFile file = new ProjectFile(doc.getName(), doc.getUri(), false);
                file.setSize(doc.length());
                file.setModifiedAt(doc.lastModified());
                file.setParentPath(currentPath);
                result.add(file);
            }
        }
    }

    public ProjectFile getFileByPath(Project project, String filePath) {
        if (project == null || project.getUri() == null || filePath == null) return null;

        DocumentFile projectDoc = DocumentFile.fromTreeUri(context, project.getUri());
        if (projectDoc == null) return null;

        String[] parts = filePath.split("/");
        DocumentFile current = projectDoc;

        for (int i = 0; i < parts.length; i++) {
            String part = parts[i];
            if (i == parts.length - 1) {
                for (DocumentFile doc : current.listFiles()) {
                    if (doc.getName() != null && doc.getName().equals(part)) {
                        ProjectFile file = new ProjectFile(doc.getName(), doc.getUri(), doc.isDirectory());
                        file.setSize(doc.length());
                        file.setModifiedAt(doc.lastModified());
                        String parentPath = filePath.substring(0, filePath.lastIndexOf("/"));
                        file.setParentPath(parentPath.isEmpty() ? null : parentPath);
                        return file;
                    }
                }
            } else {
                DocumentFile found = findDirectory(current, part);
                if (found == null) return null;
                current = found;
            }
        }
        return null;
    }

    private DocumentFile findDirectory(DocumentFile parent, String name) {
        for (DocumentFile child : parent.listFiles()) {
            if (child.isDirectory() && child.getName() != null && child.getName().equals(name)) {
                return child;
            }
        }
        return null;
    }

    private void createDefaultFiles(DocumentFile projectDoc) {
        String htmlContent = getHtmlTemplate();
        DocumentFile htmlFile = projectDoc.createFile("text/html", "index.html");
        if (htmlFile != null) writeFileContent(htmlFile, htmlContent);

        String cssContent = getCssTemplate();
        DocumentFile cssFile = projectDoc.createFile("text/css", "style.css");
        if (cssFile != null) writeFileContent(cssFile, cssContent);

        String jsContent = getJsTemplate();
        DocumentFile jsFile = projectDoc.createFile("application/javascript", "script.js");
        if (jsFile != null) writeFileContent(jsFile, jsContent);

        // Create default folders
        projectDoc.createDirectory("images");
        projectDoc.createDirectory("videos");
        projectDoc.createDirectory("assets");
        projectDoc.createDirectory("fonts");
    }

    private void writeFileContent(DocumentFile file, String content) {
        try {
            ContentResolver resolver = context.getContentResolver();
            try (OutputStream outputStream = resolver.openOutputStream(file.getUri(), "wt")) {
                if (outputStream != null) {
                    outputStream.write(content.getBytes(StandardCharsets.UTF_8));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String readFileContentFromUri(Uri uri) {
        try {
            ContentResolver resolver = context.getContentResolver();
            InputStream inputStream = resolver.openInputStream(uri);
            if (inputStream == null) return null;

            try (InputStream stream = inputStream;
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[8192];
                int length;
                while ((length = stream.read(buffer)) != -1) {
                    output.write(buffer, 0, length);
                }
                return output.toString(StandardCharsets.UTF_8.name());
            }
        } catch (Exception e) {
            return null;
        }
    }

    private boolean copyDirectory(DocumentFile source, DocumentFile dest) {
        try {
            for (DocumentFile file : source.listFiles()) {
                String name = file.getName();
                if (name == null) return false;
                if (file.isDirectory()) {
                    DocumentFile newDir = dest.createDirectory(name);
                    if (newDir == null || !copyDirectory(file, newDir)) return false;
                    continue;
                }

                DocumentFile newFile = dest.createFile(getMimeType(name), name);
                if (newFile == null) return false;
                ContentResolver resolver = context.getContentResolver();
                try (InputStream input = resolver.openInputStream(file.getUri());
                     OutputStream output = resolver.openOutputStream(newFile.getUri(), "wt")) {
                    if (input == null || output == null) {
                        newFile.delete();
                        return false;
                    }
                    byte[] buffer = new byte[8192];
                    int length;
                    while ((length = input.read(buffer)) != -1) {
                        output.write(buffer, 0, length);
                    }
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private long calculateDirectorySize(DocumentFile dir) {
        long size = 0;
        for (DocumentFile file : dir.listFiles()) {
            if (file.isDirectory()) {
                size += calculateDirectorySize(file);
            } else {
                size += file.length();
            }
        }
        return size;
    }

    private String getMimeType(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        String mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension);
        return mimeType != null ? mimeType : "application/octet-stream";
    }

    private String getHtmlTemplate() {
        return "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">\n" +
                "    <title>My Website</title>\n" +
                "    <link rel=\"stylesheet\" href=\"style.css\">\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div class=\"container\">\n" +
                "        <h1>Welcome to My Website</h1>\n" +
                "        <p>This is your new website built with CodeDeeply Web Builder!</p>\n" +
                "        <button id=\"btnClick\">Click Me</button>\n" +
                "    </div>\n" +
                "    <script src=\"script.js\"></script>\n" +
                "</body>\n" +
                "</html>";
    }

    private String getCssTemplate() {
        return "/* Your CSS styles here */\n" +
                "* {\n" +
                "    margin: 0;\n" +
                "    padding: 0;\n" +
                "    box-sizing: border-box;\n" +
                "}\n" +
                "\n" +
                "body {\n" +
                "    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n" +
                "    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n" +
                "    min-height: 100vh;\n" +
                "    display: flex;\n" +
                "    justify-content: center;\n" +
                "    align-items: center;\n" +
                "}\n" +
                "\n" +
                ".container {\n" +
                "    background: white;\n" +
                "    padding: 40px;\n" +
                "    border-radius: 10px;\n" +
                "    box-shadow: 0 10px 30px rgba(0,0,0,0.2);\n" +
                "    text-align: center;\n" +
                "    max-width: 600px;\n" +
                "}\n" +
                "\n" +
                "h1 {\n" +
                "    color: #333;\n" +
                "    margin-bottom: 20px;\n" +
                "}\n" +
                "\n" +
                "p {\n" +
                "    color: #666;\n" +
                "    margin-bottom: 20px;\n" +
                "}\n" +
                "\n" +
                "button {\n" +
                "    background: #667eea;\n" +
                "    color: white;\n" +
                "    border: none;\n" +
                "    padding: 12px 30px;\n" +
                "    border-radius: 5px;\n" +
                "    cursor: pointer;\n" +
                "    font-size: 16px;\n" +
                "    transition: transform 0.3s;\n" +
                "}\n" +
                "\n" +
                "button:hover {\n" +
                "    transform: scale(1.05);\n" +
                "}";
    }

    private String getJsTemplate() {
        return "// Your JavaScript code here\n" +
                "document.addEventListener('DOMContentLoaded', function() {\n" +
                "    console.log('Website loaded successfully!');\n" +
                "    \n" +
                "    const button = document.getElementById('btnClick');\n" +
                "    if (button) {\n" +
                "        button.addEventListener('click', function() {\n" +
                "            alert('Button clicked! 🎉');\n" +
                "            console.log('Button was clicked!');\n" +
                "        });\n" +
                "    }\n" +
                "});";
    }
}
