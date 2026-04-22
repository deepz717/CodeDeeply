package com.example.codedeeply.compiler;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.example.codedeeply.R;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.gson.Gson;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.*;

public class CompilerActivity extends AppCompatActivity {

    private EditText codeEditText;
    private TextView resultTextView, tvLanguageName, tvLanguageVersion;
    private TextView tvExecutionTime, tvMemoryUsed, tvExitCode, tvLineCount;
    private Button runButton;
    private LinearProgressIndicator progressIndicator;
    private ImageView ivInfo, ivFormatCode, ivClearCode, ivCopyOutput, ivClearOutput;
    private String currentLanguage;
    private long startTime;

    // API response model classes
    static class CompilerResponse {
        String language;
        String version;
        RunResult run;
    }

    static class RunResult {
        String stdout;
        String stderr;
        String output;
        int code;
        String signal;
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
        runButton = findViewById(R.id.btnRun);
        progressIndicator = findViewById(R.id.progressIndicator);

        // Info views
        tvLanguageName = findViewById(R.id.tvLanguageName);
        tvLanguageVersion = findViewById(R.id.tvLanguageVersion);
        tvExecutionTime = findViewById(R.id.tvExecutionTime);
        tvMemoryUsed = findViewById(R.id.tvMemoryUsed);
        tvExitCode = findViewById(R.id.tvExitCode);
        tvLineCount = findViewById(R.id.tvLineCount);

        // Action icons
        ivInfo = findViewById(R.id.ivInfo);
        ivFormatCode = findViewById(R.id.ivFormatCode);
        ivClearCode = findViewById(R.id.ivClearCode);
        ivCopyOutput = findViewById(R.id.ivCopyOutput);
        ivClearOutput = findViewById(R.id.ivClearOutput);

        // Make result text scrollable
        resultTextView.setMovementMethod(new ScrollingMovementMethod());

        // Hide progress indicator initially
        progressIndicator.setVisibility(View.GONE);

        // Set language info
        updateLanguageInfo();
    }

    private void setupCodeEditor() {
        // Set language-specific template
        setCodeTemplate();

        // Update line count as user types
        codeEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateLineCount();
            }

            @Override
            public void afterTextChanged(Editable s) {}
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
            case "javascript":
                return "// JavaScript Hello World\nconsole.log('Hello from JavaScript!');\n\n// Your code here\nfor (let i = 0; i < 5; i++) {\n    console.log(`Number: ${i}`);\n}";
            case "c":
                return "// C Hello World\n#include <stdio.h>\n\nint main() {\n    printf(\"Hello from C!\\n\");\n    \n    // Your code here\n    for (int i = 0; i < 5; i++) {\n        printf(\"Number: %d\\n\", i);\n    }\n    \n    return 0;\n}";
            case "c++":
                return "// C++ Hello World\n#include <iostream>\nusing namespace std;\n\nint main() {\n    cout << \"Hello from C++!\" << endl;\n    \n    // Your code here\n    for (int i = 0; i < 5; i++) {\n        cout << \"Number: \" << i << endl;\n    }\n    \n    return 0;\n}";
            case "html":
                return "<!DOCTYPE html>\n<html>\n<head>\n    <title>My Page</title>\n    <style>\n        body {\n            font-family: Arial, sans-serif;\n            padding: 20px;\n        }\n        h1 {\n            color: #333;\n        }\n    </style>\n</head>\n<body>\n    <h1>Hello from HTML!</h1>\n    <p>This is a sample HTML page.</p>\n    \n    <!-- Your code here -->\n    <script>\n        for (let i = 0; i < 5; i++) {\n            console.log(`Number: ${i}`);\n        }\n    </script>\n</body>\n</html>";
            case "css":
                return "/* CSS Styles */\nbody {\n    font-family: Arial, sans-serif;\n    background-color: #f0f0f0;\n    margin: 0;\n    padding: 20px;\n}\n\nh1 {\n    color: #333;\n    text-align: center;\n}\n\n.container {\n    max-width: 800px;\n    margin: 0 auto;\n    background: white;\n    padding: 20px;\n    border-radius: 8px;\n    box-shadow: 0 2px 10px rgba(0,0,0,0.1);\n}\n\n/* Your styles here */\n.button {\n    background-color: #6200ee;\n    color: white;\n    padding: 10px 20px;\n    border: none;\n    border-radius: 4px;\n    cursor: pointer;\n}";
            default:
                return "// Write your " + language + " code here\n// This language might not be fully supported\n";
        }
    }

    private String getLanguageVersion(String language) {
        switch (language.toLowerCase()) {
            case "python": return "3.10.0";
            case "java": return "15.0.2";
            case "javascript": return "18.15.0";
            case "c": return "10.2.0";
            case "c++": return "10.2.0";
            case "html": return "5.0";
            case "css": return "3.0";
            default: return "latest";
        }
    }

    private void executeCode() {
        String code = codeEditText.getText().toString().trim();

        if (code.isEmpty()) {
            Toast.makeText(this, "Please write some code first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading
        showLoading(true);
        startTime = System.currentTimeMillis();

        // Clear previous results
        resultTextView.setText("Executing code...");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: --");
        tvExitCode.setText("Exit: --");

        // Prepare request body
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("language", currentLanguage.toLowerCase());
        requestBody.put("version", getLanguageVersion(currentLanguage));

        List<Map<String, String>> files = new ArrayList<>();
        Map<String, String> file = new HashMap<>();
        file.put("name", getFileName(currentLanguage));
        file.put("content", code);
        files.add(file);

        requestBody.put("files", files);

        // Make API call
        PistonApi api = PistonClient.getClient().create(PistonApi.class);
        Call<Map<String, Object>> call = api.executeCode(requestBody);

        call.enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                showLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    parseAndDisplayResponse(response.body());
                } else {
                    displayError("API Error: " + response.code() + " - " + response.message());
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                showLoading(false);
                displayError("Network Error: " + t.getMessage());
                Toast.makeText(CompilerActivity.this,
                    "Check your internet connection", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getFileName(String language) {
        switch (language.toLowerCase()) {
            case "java": return "Main.java";
            case "python": return "main.py";
            case "c": return "main.c";
            case "c++": return "main.cpp";
            case "javascript": return "script.js";
            case "html": return "index.html";
            case "css": return "style.css";
            default: return "code.txt";
        }
    }

    private void parseAndDisplayResponse(Map<String, Object> response) {
        try {
            Gson gson = new Gson();
            String json = gson.toJson(response);
            CompilerResponse compilerResponse = gson.fromJson(json, CompilerResponse.class);

            if (compilerResponse != null && compilerResponse.run != null) {
                RunResult run = compilerResponse.run;
                StringBuilder output = new StringBuilder();

                // Calculate execution time
                long endTime = System.currentTimeMillis();
                long executionTime = endTime - startTime;
                tvExecutionTime.setText(String.format("Time: %dms", executionTime));

                // Display output
                if (run.stdout != null && !run.stdout.isEmpty()) {
                    output.append("=== OUTPUT ===\n").append(run.stdout).append("\n\n");
                }

                if (run.stderr != null && !run.stderr.isEmpty()) {
                    output.append("=== ERRORS ===\n").append(run.stderr).append("\n\n");
                }

                if (run.output != null && !run.output.isEmpty()) {
                    output.append("=== RESULT ===\n").append(run.output).append("\n\n");
                }

                // Display exit code
                tvExitCode.setText("Exit: " + run.code);
                if (run.code != 0) {
                    output.append("⚠ Program exited with code: ").append(run.code).append("\n");
                }

                if (run.signal != null && !run.signal.isEmpty()) {
                    output.append("Signal: ").append(run.signal).append("\n");
                }

                // Set the final output
                if (output.length() > 0) {
                    resultTextView.setText(output.toString().trim());
                } else {
                    resultTextView.setText("(No output generated)");
                }

                // Show success message
                if (run.code == 0 && (run.stderr == null || run.stderr.isEmpty())) {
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
        String info = "Language: " + currentLanguage + "\n" +
            "Version: " + getLanguageVersion(currentLanguage) + "\n" +
            "Compiler: Piston Execution Engine\n" +
            "Max execution time: 10 seconds\n" +
            "Memory limit: 256MB\n\n" +
            "Supported features:\n" +
            "• Code execution\n" +
            "• Error reporting\n" +
            "• Output capture";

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
        resultTextView.setText("");
        tvExecutionTime.setText("Time: --");
        tvMemoryUsed.setText("Memory: --");
        tvExitCode.setText("Exit: --");
        Toast.makeText(this, "Output cleared", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up if needed
    }
}
