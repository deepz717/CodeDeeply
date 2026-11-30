package com.example.codedeeply.webbuilder.models;

import android.net.Uri;
import com.example.codedeeply.R;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProjectFile {
    private String name;
    private Uri uri;
    private String type;
    private long size;
    private long modifiedAt;
    private boolean isDirectory;
    private String parentPath; // Track parent folder path

    public enum FileType {
        HTML, CSS, JS, IMAGE, VIDEO, FONT, OTHER, FOLDER
    }

    public ProjectFile() {}

    public ProjectFile(String name, Uri uri, boolean isDirectory) {
        this.name = name;
        this.uri = uri;
        this.isDirectory = isDirectory;
        this.modifiedAt = System.currentTimeMillis();
        determineType();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Uri getUri() {
        return uri;
    }

    public void setUri(Uri uri) {
        this.uri = uri;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public long getModifiedAt() {
        return modifiedAt;
    }

    public void setModifiedAt(long modifiedAt) {
        this.modifiedAt = modifiedAt;
    }

    public boolean isDirectory() {
        return isDirectory;
    }

    public void setDirectory(boolean directory) {
        isDirectory = directory;
    }

    public String getParentPath() {
        return parentPath;
    }

    public void setParentPath(String parentPath) {
        this.parentPath = parentPath;
    }

    public String getFullPath() {
        if (parentPath != null && !parentPath.isEmpty()) {
            return parentPath + "/" + name;
        }
        return name;
    }

    public String getFormattedSize() {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return (size / 1024) + " KB";
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.1f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }

    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault());
        return sdf.format(new Date(modifiedAt));
    }

    private void determineType() {
        if (isDirectory) {
            type = "FOLDER";
            return;
        }

        String lowerName = name.toLowerCase();
        if (lowerName.endsWith(".html") || lowerName.endsWith(".htm")) {
            type = "HTML";
        } else if (lowerName.endsWith(".css")) {
            type = "CSS";
        } else if (lowerName.endsWith(".js")) {
            type = "JS";
        } else if (lowerName.endsWith(".png") || lowerName.endsWith(".jpg") ||
                lowerName.endsWith(".jpeg") || lowerName.endsWith(".gif") ||
                lowerName.endsWith(".svg") || lowerName.endsWith(".webp") ||
                lowerName.endsWith(".ico")) {
            type = "IMAGE";
        } else if (lowerName.endsWith(".mp4") || lowerName.endsWith(".avi") ||
                lowerName.endsWith(".mov") || lowerName.endsWith(".wmv") ||
                lowerName.endsWith(".flv") || lowerName.endsWith(".webm") ||
                lowerName.endsWith(".mkv")) {
            type = "VIDEO";
        } else if (lowerName.endsWith(".ttf") || lowerName.endsWith(".otf") ||
                lowerName.endsWith(".woff") || lowerName.endsWith(".woff2") ||
                lowerName.endsWith(".eot") || lowerName.endsWith(".svg")) {
            type = "FONT";
        } else {
            type = "OTHER";
        }
    }

    public FileType getFileType() {
        switch (type) {
            case "HTML": return FileType.HTML;
            case "CSS": return FileType.CSS;
            case "JS": return FileType.JS;
            case "IMAGE": return FileType.IMAGE;
            case "VIDEO": return FileType.VIDEO;
            case "FONT": return FileType.FONT;
            case "FOLDER": return FileType.FOLDER;
            default: return FileType.OTHER;
        }
    }

    public int getIconResource() {
        if (isDirectory) {
            return R.drawable.ic_folder;
        }
        switch (getFileType()) {
            case HTML: return R.drawable.ic_html;
            case CSS: return R.drawable.ic_css;
            case JS: return R.drawable.ic_js;
            case IMAGE: return R.drawable.ic_image;
            case VIDEO: return R.drawable.ic_video;
            case FONT: return R.drawable.ic_font;
            default: return R.drawable.ic_file;
        }
    }
}