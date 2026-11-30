package com.example.codedeeply.webbuilder;

import android.content.ContentResolver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.codedeeply.R;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.google.android.material.button.MaterialButtonToggleGroup;

public class PreviewActivity extends AppCompatActivity {

    private static final String TAG = "PreviewActivity";

    private WebView webView;
    private ProgressBar progressBar;
    private FrameLayout previewFrame;
    private MaterialButtonToggleGroup previewModeGroup;
    private TextView tvViewportLabel;
    private TextView tvProjectName;
    private String htmlContent;
    private boolean desktopMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_preview);

        // Get HTML from file path
        String htmlFilePath = getIntent().getStringExtra("html_file_path");

        if (htmlFilePath != null) {
            htmlContent = readHtmlFromFile(htmlFilePath);
        } else {
            // Fallback: try to get HTML directly (for backward compatibility)
            htmlContent = getIntent().getStringExtra("html");
        }

        if (htmlContent == null || htmlContent.isEmpty()) {
            Toast.makeText(this, "No content to preview", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        desktopMode = savedInstanceState != null
                && savedInstanceState.getBoolean("preview_desktop_mode", false);

        Log.d(TAG, "HTML content length: " + htmlContent.length());

        initViews();
        setupToolbar();
        setupWebView();
        setupPreviewModes();
        setupBackPressHandler();
        loadContent();
    }

    private String readHtmlFromFile(String filePath) {
        try {
            Uri uri = Uri.parse(filePath);
            ContentResolver resolver = getContentResolver();
            try (InputStream input = "content".equals(uri.getScheme())
                    ? resolver.openInputStream(uri)
                    : new java.io.FileInputStream(new java.io.File(filePath));
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                if (input == null) return null;
                byte[] buffer = new byte[8192];
                int length;
                while ((length = input.read(buffer)) != -1) output.write(buffer, 0, length);
                String content = output.toString(StandardCharsets.UTF_8.name());
                Log.d(TAG, "Read HTML preview (" + content.length() + " chars)");
                return content;
            }

        } catch (Exception e) {
            Log.e(TAG, "Failed to read HTML file", e);
            return null;
        }
    }

    private void initViews() {
        webView = findViewById(R.id.webView);
        progressBar = findViewById(R.id.progressBar);
        previewFrame = findViewById(R.id.previewFrame);
        previewModeGroup = findViewById(R.id.previewModeGroup);
        tvViewportLabel = findViewById(R.id.tvViewportLabel);
        tvProjectName = findViewById(R.id.tvProjectName);
        String projectName = getIntent().getStringExtra("project_name");
        tvProjectName.setText(projectName == null || projectName.trim().isEmpty()
                ? "Project preview" : projectName);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(
                v -> getOnBackPressedDispatcher().onBackPressed()
        );

        findViewById(R.id.ivRefresh).setOnClickListener(v -> refreshPreview());
        findViewById(R.id.ivShare).setOnClickListener(v -> shareContent());
    }

    private void setupBackPressHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private void setupWebView() {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setSupportZoom(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                progressBar.setVisibility(View.GONE);
                Log.d(TAG, "Page loaded successfully");
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }

            @Override
            public boolean onConsoleMessage(@NonNull ConsoleMessage consoleMessage) {
                Log.d(TAG, "WebView Console: " + consoleMessage.message() +
                        " (line " + consoleMessage.lineNumber() + ")");
                return true;
            }
        });
    }

    private void setupPreviewModes() {
        previewModeGroup.check(desktopMode ? R.id.btnDesktopMode : R.id.btnMobileMode);
        applyPreviewMode();
        previewModeGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            desktopMode = checkedId == R.id.btnDesktopMode;
            applyPreviewMode();
            loadContent();
        });
        previewFrame.post(this::updateViewportLabel);
    }

    private void applyPreviewMode() {
        if (previewFrame != null) {
            GradientDrawable frame = new GradientDrawable();
            frame.setColor(Color.WHITE);
            frame.setCornerRadius(dp(desktopMode ? 14 : 28));
            frame.setStroke(dp(1), getColor(com.example.codedeeply.R.color.divider));
            previewFrame.setBackground(frame);
            previewFrame.setClipToOutline(true);
        }
        if (webView != null) {
            // Keep the layout viewport controlled by the injected meta tag. Desktop
            // scaling is applied explicitly so centered content remains visible on phones.
            webView.getSettings().setLoadWithOverviewMode(false);
        }
        updateViewportLabel();
    }

    private void updateViewportLabel() {
        if (tvViewportLabel == null) return;
        if (desktopMode) {
            tvViewportLabel.setText("Desktop preview · 1280 px responsive viewport");
        } else {
            float density = getResources().getDisplayMetrics().density;
            int widthDp = previewFrame == null ? 0 : Math.round(previewFrame.getWidth() / density);
            tvViewportLabel.setText(widthDp > 0
                    ? "Mobile preview · " + widthDp + " px viewport"
                    : "Mobile preview · responsive viewport");
        }
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void loadContent() {
        progressBar.setVisibility(View.VISIBLE);
        webView.getSettings().setLoadWithOverviewMode(false);
        webView.setInitialScale(desktopMode ? calculateDesktopScale() : 0);
        webView.loadDataWithBaseURL(
                null,
                htmlWithViewport(htmlContent),
                "text/html",
                "UTF-8",
                null
        );
        Log.d(TAG, "Loading HTML");
    }

    private int calculateDesktopScale() {
        if (previewFrame == null || previewFrame.getWidth() == 0) return 30;
        float widthDp = previewFrame.getWidth() / getResources().getDisplayMetrics().density;
        return Math.max(10, Math.min(100, Math.round(widthDp * 100f / 1280f)));
    }

    private String htmlWithViewport(String source) {
        String viewport = desktopMode
                ? "<meta name=\"viewport\" content=\"width=1280, initial-scale=1.0\">"
                : "<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0, viewport-fit=cover\">";
        Pattern viewportPattern = Pattern.compile(
                "(?is)<meta\\b[^>]*\\bname\\s*=\\s*(['\"])viewport\\1[^>]*>");
        Matcher viewportMatcher = viewportPattern.matcher(source);
        if (viewportMatcher.find()) {
            return viewportMatcher.replaceAll(Matcher.quoteReplacement(viewport));
        }

        Matcher headMatcher = Pattern.compile("(?is)<head\\b[^>]*>").matcher(source);
        if (headMatcher.find()) {
            return headMatcher.replaceFirst(Matcher.quoteReplacement(headMatcher.group() + viewport));
        }
        return viewport + source;
    }

    private void refreshPreview() {
        loadContent();
        Toast.makeText(this, "Refreshing...", Toast.LENGTH_SHORT).show();
    }

    private void shareContent() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Website Preview");
        shareIntent.putExtra(Intent.EXTRA_TEXT, "Check out my website built with CodeDeeply Web Builder!\n\n" + htmlContent);
        startActivity(Intent.createChooser(shareIntent, "Share Website"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cleanupWebView();
    }

    private void cleanupWebView() {
        if (webView != null) {
            ViewParent parent = webView.getParent();
            if (parent instanceof ViewGroup) {
                ((ViewGroup) parent).removeView(webView);
            }
            webView.clearHistory();
            webView.clearCache(true);
            webView.loadUrl("about:blank");
            webView.onPause();
            webView.removeAllViews();
            webView.destroy();
            webView = null;
            Log.d(TAG, "WebView cleaned up");
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean("preview_desktop_mode", desktopMode);
        super.onSaveInstanceState(outState);
    }
}
