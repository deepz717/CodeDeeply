package com.example.codedeeply.compiler;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.example.codedeeply.util.AccountPreferences;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.util.Log;

public class CompilerActivity extends AppCompatActivity {

    private EditText codeEditText;
    private TextView resultTextView, tvLanguageName, tvLanguageVersion;
    private TextView tvExecutionTime, tvMemoryUsed, tvExitCode, tvLineCount;
    private TextView tvExecutionMode;
    private Button runButton;
    private LinearProgressIndicator progressIndicator;
    private ImageView ivInfo, ivFormatCode, ivClearCode, ivCopyOutput, ivClearOutput;
    private String currentLanguage;
    private long startTime;
    private final ExecutorService sqlExecutor = Executors.newSingleThreadExecutor();

    // WebView for browser-side execution
    private WebView webView;
    private ScrollView scrollView;

    // Judge0 Response model classes
    static class Judge0Response {
        String stdout;
        String stderr;
        String compile_output;
        String message;
        Status status;
        double time;
        double memory;
    }

    static class Status {
        int id;
        String description;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compiler);

        // Get language from intent
        Intent intent = getIntent();
        currentLanguage = intent.getStringExtra("language");
        if (currentLanguage == null || currentLanguage.isEmpty()) {
            currentLanguage = "python";
        }

        initializeViews();
        setupClickListeners();
        setupCodeEditor();
        String exampleCode = intent.getStringExtra("example_code");
        if (exampleCode != null && !exampleCode.trim().isEmpty()) codeEditText.setText(exampleCode);
        setupWebView();
        updateExecutionMode();

        // Set up toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(currentLanguage + " Compiler");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    private void initializeViews() {
        // Main views
        codeEditText = findViewById(R.id.etCode);
        resultTextView = findViewById(R.id.tvResult);
        scrollView = findViewById(R.id.scrollView);
        runButton = findViewById(R.id.btnRun);
        progressIndicator = findViewById(R.id.progressIndicator);

        // Info views
        tvLanguageName = findViewById(R.id.tvLanguageName);
        tvLanguageVersion = findViewById(R.id.tvLanguageVersion);
        tvExecutionTime = findViewById(R.id.tvExecutionTime);
        tvMemoryUsed = findViewById(R.id.tvMemoryUsed);
        tvExitCode = findViewById(R.id.tvExitCode);
        tvLineCount = findViewById(R.id.tvLineCount);
        tvExecutionMode = findViewById(R.id.tvExecutionMode);

        // Action icons
        ivInfo = findViewById(R.id.ivInfo);
        ivFormatCode = findViewById(R.id.ivFormatCode);
        ivClearCode = findViewById(R.id.ivClearCode);
        ivCopyOutput = findViewById(R.id.ivCopyOutput);
        ivClearOutput = findViewById(R.id.ivClearOutput);

        // WebView
        webView = findViewById(R.id.webView);

        // Make result text scrollable
        resultTextView.setMovementMethod(new ScrollingMovementMethod());

        // Hide progress indicator initially
        progressIndicator.setVisibility(View.GONE);

        // Set language info
        updateLanguageInfo();
    }

    private void setupWebView() {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Page loaded successfully
                long endTime = System.currentTimeMillis();
                long executionTime = endTime - startTime;
                tvExecutionTime.setText(String.format("Time: %dms", executionTime));
                tvExitCode.setText("Status: Success");
                tvMemoryUsed.setText("Memory: Browser");

                // JavaScript execution completed
                showLoading(false);
                Toast.makeText(CompilerActivity.this, "Code executed successfully!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                showLoading(false);
                displayError("WebView Error: " + description);
            }
        });
        webView.setVisibility(View.GONE);
    }

    private void updateExecutionMode() {
        if (currentLanguage.equalsIgnoreCase("sql")) {
            tvExecutionMode.setVisibility(View.VISIBLE);
            tvExecutionMode.setText("SQLite · on device");
            tvExecutionMode.setBackgroundColor(getColor(R.color.browser_mode));
        } else if (isBrowserLanguage(currentLanguage)) {
            tvExecutionMode.setVisibility(View.VISIBLE);
            tvExecutionMode.setText("🌐 Browser");
            tvExecutionMode.setBackgroundColor(getColor(R.color.browser_mode));
        } else {
            tvExecutionMode.setVisibility(View.GONE);
        }
    }

    private void setupCodeEditor() {
        // Set language-specific template
        setCodeTemplate();

        android.content.SharedPreferences preferences = AccountPreferences.get(this, "dsa_local_settings");
        if (preferences.getBoolean("auto_save", true)) {
            String draft = preferences.getString("draft_" + currentLanguage.toLowerCase(Locale.ROOT), null);
            if (draft != null) codeEditText.setText(draft);
        }
        String fontSize = preferences.getString("font_size", "Medium");
        float textSize = "Small".equalsIgnoreCase(fontSize) ? 12f
                : "Large".equalsIgnoreCase(fontSize) ? 16f
                : "Extra Large".equalsIgnoreCase(fontSize) ? 18f : 14f;
        codeEditText.setTextSize(textSize);

        // Update line count as user types
        codeEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLineCount();
            }

            @Override
            public void afterTextChanged(Editable s) {
                android.content.SharedPreferences preferences = AccountPreferences.get(CompilerActivity.this, "dsa_local_settings");
                if (preferences.getBoolean("auto_save", true)) {
                    preferences.edit().putString("draft_" + currentLanguage.toLowerCase(Locale.ROOT), s.toString()).apply();
                }
            }
        });

        // Initial line count
        updateLineCount();
    }

    private void updateLanguageInfo() {
        tvLanguageName.setText(currentLanguage.substring(0, 1).toUpperCase() +
                currentLanguage.substring(1) + " Compiler");
        tvLanguageVersion.setText("Version: " + getLanguageVersion(currentLanguage));
    }

    private void setupClickListeners() {
        // Run button
        runButton.setOnClickListener(v -> executeCode());

        // Toolbar actions
        ivFormatCode.setOnClickListener(v -> formatCode());
        ivClearCode.setOnClickListener(v -> clearCode());
        ivInfo.setOnClickListener(v -> showLanguageInfo());
        ivCopyOutput.setOnClickListener(v -> copyOutputToClipboard());
        ivClearOutput.setOnClickListener(v -> clearOutput());

        // Handle back button in toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void updateLineCount() {
        String text = codeEditText.getText().toString();
        int lines = text.isEmpty() ? 1 : text.split("\n").length;
        tvLineCount.setText("Lines: " + lines);
    }

    private void setCodeTemplate() {
        String template = getCodeTemplate(currentLanguage);
        codeEditText.setText(template);
        // Move cursor to beginning
        codeEditText.setSelection(0);
    }

    private String getCodeTemplate(String language) {
        switch (language.toLowerCase()) {
            case "python":
                return "# Python Hello World\nprint('Hello from Python!')\n\n# Your code here\nfor i in range(5):\n    print(f'Number: {i}')\n";
            case "java":
                return "// Java Hello World\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello from Java!\");\n        \n        // Your code here\n        for (int i = 0; i < 5; i++) {\n            System.out.println(\"Number: \" + i);\n        }\n    }\n}";
            case "kotlin":
                return "// Kotlin Hello World\nfun main() {\n    println(\"Hello from Kotlin!\")\n    for (i in 0 until 5) {\n        println(\"Number: $i\")\n    }\n}";
            case "javascript":
                return "// JavaScript Hello World\nconsole.log('Hello from JavaScript!');\n\n// Your code here\nfor (let i = 0; i < 5; i++) {\n    console.log(`Number: ${i}`);\n}\n\n// DOM manipulation example\ndocument.body.innerHTML += '<p>Hello from JavaScript!</p>';\n";
            case "c":
                return "// C Hello World\n#include <stdio.h>\n\nint main() {\n    printf(\"Hello from C!\\n\");\n    \n    // Your code here\n    for (int i = 0; i < 5; i++) {\n        printf(\"Number: %d\\n\", i);\n    }\n    \n    return 0;\n}";
            case "c++":
                return "// C++ Hello World\n#include <iostream>\nusing namespace std;\n\nint main() {\n    cout << \"Hello from C++!\" << endl;\n    \n    // Your code here\n    for (int i = 0; i < 5; i++) {\n        cout << \"Number: \" << i << endl;\n    }\n    \n    return 0;\n}";
            case "sql":
                return "-- SQL runs locally in an in-memory SQLite database\n"
                        + "CREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT, score INTEGER);\n"
                        + "INSERT INTO students (name, score) VALUES ('Asha', 92), ('Ravi', 78);\n"
                        + "SELECT name, score FROM students ORDER BY score DESC;";
            case "html":
                return "<!DOCTYPE html>\n<html>\n<head>\n    <title>My Page</title>\n    <style>\n        body {\n            font-family: Arial, sans-serif;\n            padding: 20px;\n            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n            min-height: 100vh;\n            margin: 0;\n            display: flex;\n            justify-content: center;\n            align-items: center;\n        }\n        .container {\n            background: white;\n            padding: 40px;\n            border-radius: 10px;\n            box-shadow: 0 10px 30px rgba(0,0,0,0.2);\n            text-align: center;\n            max-width: 600px;\n        }\n        h1 {\n            color: #333;\n            margin-bottom: 20px;\n        }\n        .btn {\n            background: #667eea;\n            color: white;\n            border: none;\n            padding: 10px 30px;\n            border-radius: 5px;\n            cursor: pointer;\n            font-size: 16px;\n            transition: transform 0.3s;\n        }\n        .btn:hover {\n            transform: scale(1.05);\n        }\n        #message {\n            margin-top: 20px;\n            color: #555;\n        }\n    </style>\n</head>\n<body>\n    <div class=\"container\">\n        <h1>Hello from HTML!</h1>\n        <button class=\"btn\" onclick=\"showMessage()\">Click Me!</button>\n        <p id=\"message\">This is a sample HTML page.</p>\n    </div>\n    \n    <script>\n        function showMessage() {\n            document.getElementById('message').textContent = 'You clicked the button! 🎉';\n            console.log('Button clicked!');\n        }\n        \n        // Your code here\n        console.log('HTML page loaded successfully!');\n        for (let i = 0; i < 5; i++) {\n            console.log(`Number: ${i}`);\n        }\n    </script>\n</body>\n</html>";
            case "css":
                return "/* CSS Styles - Interactive Example */\nbody {\n    font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;\n    background: #f0f2f5;\n    margin: 0;\n    padding: 40px;\n    display: flex;\n    justify-content: center;\n    align-items: center;\n    min-height: 100vh;\n}\n\n.card {\n    background: white;\n    padding: 40px;\n    border-radius: 15px;\n    box-shadow: 0 10px 30px rgba(0,0,0,0.1);\n    max-width: 500px;\n    width: 100%;\n    transition: transform 0.3s ease;\n}\n\n.card:hover {\n    transform: translateY(-5px);\n}\n\nh1 {\n    color: #2c3e50;\n    font-size: 2.5em;\n    margin-bottom: 20px;\n    text-align: center;\n    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n    -webkit-background-clip: text;\n    -webkit-text-fill-color: transparent;\n}\n\n.description {\n    color: #555;\n    line-height: 1.6;\n    text-align: center;\n    margin-bottom: 30px;\n}\n\n.features {\n    list-style: none;\n    padding: 0;\n}\n\n.features li {\n    padding: 12px 20px;\n    margin: 8px 0;\n    background: #f8f9fa;\n    border-radius: 8px;\n    border-left: 4px solid #667eea;\n    color: #333;\n    transition: all 0.3s ease;\n}\n\n.features li:hover {\n    background: #e9ecef;\n    transform: translateX(5px);\n}\n\n.features li::before {\n    content: '✦ ';\n    color: #667eea;\n    font-weight: bold;\n}\n\n.button {\n    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);\n    color: white;\n    border: none;\n    padding: 14px 35px;\n    border-radius: 25px;\n    font-size: 16px;\n    cursor: pointer;\n    display: block;\n    margin: 30px auto 0;\n    transition: all 0.3s ease;\n    box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);\n}\n\n.button:hover {\n    transform: scale(1.05);\n    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.6);\n}\n\n.footer {\n    text-align: center;\n    margin-top: 30px;\n    color: #888;\n    font-size: 12px;\n}";
            default:
                return "// Write your " + language + " code here\n// This language might not be fully supported\n";
        }
    }

    private String getLanguageVersion(String language) {
        switch (language.toLowerCase()) {
            case "python": return "3.10.0";
            case "java": return "15.0.2";
            case "kotlin": return "Judge0 Kotlin";
            case "javascript": return "ES6";
            case "c": return "10.2.0";
            case "c++": return "10.2.0";
            case "html": return "HTML5";
            case "css": return "CSS3";
            case "sql": return "SQLite (local)";
            default: return "latest";
        }
    }

    // Check if language should be executed in browser
    private boolean isBrowserLanguage(String language) {
        return language.toLowerCase().matches("html|css|javascript");
    }

    // Judge0 Language IDs (for non-browser languages)
    private int getLanguageId(String language) {
        switch (language.toLowerCase()) {
            case "python": return 71;  // Python 3
            case "java": return 62;    // Java 15
            case "kotlin": return 78;  // Kotlin
            case "c": return 50;       // C (GCC)
            case "c++": return 54;     // C++ (GCC)
            default: throw new IllegalArgumentException("Unsupported language: " + language);
        }
    }

    private void executeCode() {
        String code = codeEditText.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Hide WebView if visible
        webView.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);
        resultTextView.setVisibility(View.VISIBLE);

        // Check if it's a browser language (HTML, CSS, JavaScript)
        if (isBrowserLanguage(currentLanguage)) {
            executeInBrowser(code);
            return;
        }

        if (currentLanguage.equalsIgnoreCase("sql")) {
            executeSqlLocally(code);
            return;
        }

        // For other languages, use Judge0 API
        executeWithJudge0(code);
    }

    private void executeSqlLocally(String script) {
        showLoading(true);
        startTime = System.currentTimeMillis();
        resultTextView.setText("Running SQL in a temporary SQLite database…");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: on device");
        tvExitCode.setText("Status: Running");

        long startedAt = startTime;
        sqlExecutor.execute(() -> {
            String output;
            boolean succeeded;
            SQLiteDatabase database = null;
            try {
                database = SQLiteDatabase.create(null);
                StringBuilder result = new StringBuilder();
                List<String> statements = splitSqlStatements(script);
                if (statements.isEmpty()) throw new IllegalArgumentException("Enter a SQL statement to run.");

                for (String statement : statements) {
                    String normalized = statement.trim();
                    if (normalized.isEmpty()) continue;
                    String upper = normalized.toUpperCase(Locale.ROOT);
                    if (upper.startsWith("SELECT") || upper.startsWith("WITH")
                            || upper.startsWith("PRAGMA") || upper.startsWith("EXPLAIN")) {
                        try (Cursor cursor = database.rawQuery(normalized, null)) {
                            result.append(renderSqlRows(cursor));
                        }
                    } else {
                        database.execSQL(normalized);
                        result.append("✓ ").append(sqlCommandLabel(upper)).append(" executed\n");
                    }
                    result.append('\n');
                }
                output = result.toString().trim();
                succeeded = true;
            } catch (Exception e) {
                output = "SQL error: " + e.getMessage();
                succeeded = false;
            } finally {
                if (database != null) database.close();
            }

            String finalOutput = output;
            boolean finalSucceeded = succeeded;
            long elapsed = System.currentTimeMillis() - startedAt;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                resultTextView.setText(finalOutput);
                tvExitCode.setText(finalSucceeded ? "Status: Success" : "Status: Error");
                tvExecutionTime.setText(String.format(Locale.getDefault(), "Time: %dms", elapsed));
                showLoading(false);
            });
        });
    }

    private List<String> splitSqlStatements(String script) {
        List<String> statements = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        char quote = 0;
        for (int i = 0; i < script.length(); i++) {
            char c = script.charAt(i);
            if (quote != 0) {
                current.append(c);
                if (c == quote) {
                    if (i + 1 < script.length() && script.charAt(i + 1) == quote) {
                        current.append(script.charAt(++i));
                    } else {
                        quote = 0;
                    }
                }
            } else if (c == '\'' || c == '"' || c == '`') {
                quote = c;
                current.append(c);
            } else if (c == ';') {
                if (!current.toString().trim().isEmpty()) statements.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        if (!current.toString().trim().isEmpty()) statements.add(current.toString().trim());
        return statements;
    }

    private String renderSqlRows(Cursor cursor) {
        StringBuilder table = new StringBuilder();
        if (cursor.getCount() == 0) return "Query completed: no rows returned.\n";
        for (int column = 0; column < cursor.getColumnCount(); column++) {
            if (column > 0) table.append(" | ");
            table.append(cursor.getColumnName(column));
        }
        table.append('\n');
        for (int column = 0; column < cursor.getColumnCount(); column++) {
            if (column > 0) table.append("-+-");
            table.append("----------------");
        }
        table.append('\n');
        while (cursor.moveToNext()) {
            for (int column = 0; column < cursor.getColumnCount(); column++) {
                if (column > 0) table.append(" | ");
                table.append(cursor.isNull(column) ? "NULL" : cursor.getString(column));
            }
            table.append('\n');
        }
        return table.toString();
    }

    private String sqlCommandLabel(String statement) {
        int end = statement.indexOf(' ');
        return end > 0 ? statement.substring(0, end) : statement;
    }

    private void executeInBrowser(String code) {
        showLoading(true);
        startTime = System.currentTimeMillis();

        // Clear previous results
        resultTextView.setText("Executing in browser...");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: --");
        tvExitCode.setText("Exit: --");

        // Show WebView
        webView.setVisibility(View.VISIBLE);
        scrollView.setVisibility(View.GONE);

        try {
            String htmlContent = code;

            // For CSS only, wrap in HTML
            if (currentLanguage.equalsIgnoreCase("css")) {
                htmlContent = createHTMLForCSS(code);
            }
            // For JavaScript only, wrap in HTML
            else if (currentLanguage.equalsIgnoreCase("javascript")) {
                htmlContent = createHTMLForJavaScript(code);
            }
            // For HTML, use as is

            // Load HTML content with base URL for relative resources
            webView.loadDataWithBaseURL(
                    "file:///android_asset/",
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
            );

        } catch (Exception e) {
            showLoading(false);
            webView.setVisibility(View.GONE);
            scrollView.setVisibility(View.VISIBLE);
            resultTextView.setVisibility(View.VISIBLE);
            displayError("Browser execution error: " + e.getMessage());
        }
    }

    private String createHTMLForCSS(String cssCode) {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "<style>\n" + cssCode + "\n</style>\n" +
                "</head>\n" +
                "<body>\n" +
                "<div class='card'>\n" +
                "<h1>CSS Preview</h1>\n" +
                "<p class='description'>Your CSS styles are applied below</p>\n" +
                "<ul class='features'>\n" +
                "<li>Feature 1: Interactive styling</li>\n" +
                "<li>Feature 2: Hover effects</li>\n" +
                "<li>Feature 3: Responsive design</li>\n" +
                "</ul>\n" +
                "<button class='button'>Hover Me</button>\n" +
                "<p class='footer'>CSS Demo - CodeDeeply</p>\n" +
                "</div>\n" +
                "</body>\n" +
                "</html>";
    }

    private String createHTMLForJavaScript(String jsCode) {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "<style>\n" +
                "body { font-family: Arial, sans-serif; padding: 20px; background: #f5f5f5; }\n" +
                ".container { max-width: 800px; margin: 0 auto; background: white; padding: 30px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }\n" +
                "h1 { color: #333; }\n" +
                "#output { \n" +
                "    background: #f5f5f5; \n" +
                "    padding: 20px; \n" +
                "    border-radius: 8px; \n" +
                "    margin-top: 20px;\n" +
                "    white-space: pre-wrap;\n" +
                "    min-height: 100px;\n" +
                "    border: 1px solid #e0e0e0;\n" +
                "    font-family: monospace;\n" +
                "}\n" +
                ".btn { \n" +
                "    background: #667eea; \n" +
                "    color: white; \n" +
                "    border: none; \n" +
                "    padding: 10px 20px; \n" +
                "    border-radius: 5px; \n" +
                "    cursor: pointer;\n" +
                "    margin: 5px;\n" +
                "    transition: background 0.3s;\n" +
                "}\n" +
                ".btn:hover { background: #764ba2; }\n" +
                ".btn-danger { background: #e74c3c; }\n" +
                ".btn-danger:hover { background: #c0392b; }\n" +
                ".status { margin-top: 10px; color: #666; font-size: 12px; }\n" +
                "</style>\n" +
                "</head>\n" +
                "<body>\n" +
                "<div class='container'>\n" +
                "<h1>🚀 JavaScript Execution</h1>\n" +
                "<div>\n" +
                "<button class='btn' onclick='runCode()'>▶ Run JavaScript</button>\n" +
                "<button class='btn btn-danger' onclick='clearOutput()'>✕ Clear Output</button>\n" +
                "</div>\n" +
                "<div id='output'>Output will appear here...</div>\n" +
                "<div class='status'>Status: Ready</div>\n" +
                "</div>\n" +
                "<script>\n" +
                "// Override console.log to display in output div\n" +
                "var originalLog = console.log;\n" +
                "var outputDiv = document.getElementById('output');\n" +
                "var statusDiv = document.querySelector('.status');\n" +
                "var outputLines = [];\n" +
                "\n" +
                "console.log = function() {\n" +
                "    var args = Array.from(arguments);\n" +
                "    var message = args.map(arg => {\n" +
                "        if (typeof arg === 'object') {\n" +
                "            return JSON.stringify(arg, null, 2);\n" +
                "        }\n" +
                "        return String(arg);\n" +
                "    }).join(' ');\n" +
                "    outputLines.push(message);\n" +
                "    outputDiv.textContent = outputLines.join('\\n');\n" +
                "    originalLog.apply(console, arguments);\n" +
                "};\n" +
                "\n" +
                "function clearOutput() {\n" +
                "    outputLines = [];\n" +
                "    outputDiv.textContent = 'Output cleared';\n" +
                "    statusDiv.textContent = 'Status: Cleared';\n" +
                "    console.log('Output cleared');\n" +
                "}\n" +
                "\n" +
                "function runCode() {\n" +
                "    outputLines = [];\n" +
                "    outputDiv.textContent = 'Running...';\n" +
                "    statusDiv.textContent = 'Status: Running';\n" +
                "    try {\n" +
                "        // User's JavaScript code\n" +
                jsCode + "\n" +
                "        statusDiv.textContent = 'Status: ✅ Success';\n" +
                "    } catch (error) {\n" +
                "        console.log('Error: ' + error.message);\n" +
                "        statusDiv.textContent = 'Status: ❌ Error: ' + error.message;\n" +
                "    }\n" +
                "}\n" +
                "\n" +
                "// Auto-run on load\n" +
                "window.onload = function() {\n" +
                "    runCode();\n" +
                "};\n" +
                "</script>\n" +
                "</body>\n" +
                "</html>";
    }

    private void executeWithJudge0(String code) {
        showLoading(true);
        startTime = System.currentTimeMillis();

        // Clear previous results
        resultTextView.setText("Executing code...");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: --");
        tvExitCode.setText("Exit: --");

        // Prepare request body for Judge0
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("language_id", getLanguageId(currentLanguage));
        requestBody.put("source_code", code);

        // Add stdin if needed
        requestBody.put("stdin", "");

        // Add additional parameters
        requestBody.put("cpu_time_limit", 10);
        requestBody.put("memory_limit", 256000);

        // Make API call
        Judge0Api api = PistonClient.getClient().create(Judge0Api.class);
        Gson gson = new Gson();

        // Log request for debugging
        Log.d("JUDGE0_REQUEST", gson.toJson(requestBody));

        Call<Map<String, Object>> call = api.executeCode(requestBody);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                showLoading(false);

                Log.d("JUDGE0_RESPONSE_CODE", String.valueOf(response.code()));

                try {
                    if (response.errorBody() != null) {
                        String error = response.errorBody().string();
                        Log.e("JUDGE0_ERROR_BODY", error);
                    }
                } catch (Exception e) {
                    Log.e("JUDGE0_EXCEPTION", e.toString());
                }

                if (response.isSuccessful() && response.body() != null) {
                    Log.d("JUDGE0_SUCCESS", gson.toJson(response.body()));
                    parseAndDisplayResponse(response.body());
                } else {
                    displayError("API Error: " + response.code() + " - " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                showLoading(false);
                Log.e("JUDGE0_FAILURE", t.toString());
                displayError("Network Error: " + t.getMessage());
            }
        });
    }

    private void parseAndDisplayResponse(Map<String, Object> response) {
        try {
            Gson gson = new Gson();
            String json = gson.toJson(response);
            Judge0Response judge0Response = gson.fromJson(json, Judge0Response.class);

            if (judge0Response != null) {
                StringBuilder output = new StringBuilder();

                // Calculate execution time
                long endTime = System.currentTimeMillis();
                long executionTime = endTime - startTime;
                tvExecutionTime.setText(String.format("Time: %dms", executionTime));

                // Display memory if available
                if (judge0Response.memory > 0) {
                    tvMemoryUsed.setText(String.format("Memory: %.2f MB", judge0Response.memory / 1024.0));
                }

                // Display compile output (for compiled languages)
                if (judge0Response.compile_output != null && !judge0Response.compile_output.isEmpty()) {
                    output.append("=== COMPILE OUTPUT ===\n")
                            .append(judge0Response.compile_output)
                            .append("\n\n");
                }

                // Display stdout
                if (judge0Response.stdout != null && !judge0Response.stdout.isEmpty()) {
                    output.append("=== OUTPUT ===\n")
                            .append(judge0Response.stdout)
                            .append("\n\n");
                }

                // Display stderr
                if (judge0Response.stderr != null && !judge0Response.stderr.isEmpty()) {
                    output.append("=== ERRORS ===\n")
                            .append(judge0Response.stderr)
                            .append("\n\n");
                }

                // Display message if any
                if (judge0Response.message != null && !judge0Response.message.isEmpty()) {
                    output.append("=== MESSAGE ===\n")
                            .append(judge0Response.message)
                            .append("\n\n");
                }

                // Display status
                if (judge0Response.status != null) {
                    String statusDescription = judge0Response.status.description;
                    int statusId = judge0Response.status.id;

                    tvExitCode.setText("Status: " + statusDescription);

                    // Add status to output
                    if (statusId != 3) { // 3 = Accepted
                        output.append("⚠ Status: ").append(statusDescription).append("\n");
                    }
                }

                // Set the final output
                if (output.length() > 0) {
                    resultTextView.setText(output.toString().trim());
                } else {
                    resultTextView.setText("(No output generated)");
                }

                // Show success message
                if (judge0Response.status != null && judge0Response.status.id == 3) {
                    Toast.makeText(this, "Code executed successfully!", Toast.LENGTH_SHORT).show();
                }

            } else {
                displayError("Invalid response format from server");
            }

        } catch (Exception e) {
            displayError("Error parsing response: " + e.getMessage());
        }
    }

    private void displayError(String error) {
        resultTextView.setText("❌ " + error);
        tvExitCode.setText("Exit: ERROR");
        Toast.makeText(this, "Execution failed", Toast.LENGTH_SHORT).show();
    }

    private void showLoading(boolean isLoading) {
        if (isLoading) {
            progressIndicator.setVisibility(View.VISIBLE);
            runButton.setEnabled(false);
            runButton.setText("Running...");
        } else {
            progressIndicator.setVisibility(View.GONE);
            runButton.setEnabled(true);
            runButton.setText("Run Code");
        }
    }

    private void formatCode() {
        String code = codeEditText.getText().toString();
        // Basic formatting - replace tabs with spaces
        code = code.replace("\t", "    ");
        codeEditText.setText(code);
        Toast.makeText(this, "Code formatted", Toast.LENGTH_SHORT).show();
    }

    private void clearCode() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Clear Code")
                .setMessage("Are you sure you want to clear the editor?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    codeEditText.setText("");
                    setCodeTemplate();
                    Toast.makeText(this, "Editor cleared", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLanguageInfo() {
        String executionType = isBrowserLanguage(currentLanguage) ?
                "🌐 Browser-side (WebView)" : "☁️ Judge0 API (Cloud)";

        String info = "Language: " + currentLanguage + "\n" +
                "Version: " + getLanguageVersion(currentLanguage) + "\n" +
                "Execution: " + executionType + "\n" +
                "Max execution time: 10 seconds\n" +
                "Memory limit: 256MB\n\n" +
                "Supported features:\n" +
                "• Code execution\n" +
                "• Error reporting\n" +
                "• Output capture\n" +
                (isBrowserLanguage(currentLanguage) ?
                        "• DOM manipulation\n" +
                                "• CSS styling\n" +
                                "• Interactive elements\n" +
                                "• Real-time preview" :
                        "• Compilation output (for compiled languages)");

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Compiler Information")
                .setMessage(info)
                .setPositiveButton("OK", null)
                .show();
    }

    private void copyOutputToClipboard() {
        String output = resultTextView.getText().toString();
        if (output.isEmpty()) {
            Toast.makeText(this, "No output to copy", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("Code Output", output);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Output copied to clipboard", Toast.LENGTH_SHORT).show();
    }

    private void clearOutput() {
        resultTextView.setText("Output will appear here...");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: --");
        tvExitCode.setText("Exit: --");
        webView.setVisibility(View.GONE);
        scrollView.setVisibility(View.VISIBLE);
        resultTextView.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Output cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sqlExecutor.shutdown();
        // Clean up WebView
        if (webView != null) {
            webView.destroy();
        }
    }
}
