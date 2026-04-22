// DSA/CodeExecutor.java
package com.example.codedeeply.dsa.execution;

import android.content.Context;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.*;

public class CodeExecutor {
    private static final String PISTON_API_URL = "https://emkc.org/api/v2/piston/execute";
    private ExecutorService executorService = Executors.newSingleThreadExecutor();

    public interface ExecutionCallback {
        void onSuccess(String output);
        void onError(String error);
    }

    public void executeCode(String language, String code, ExecutionCallback callback) {
        executorService.execute(() -> {
            try {
                JSONObject request = new JSONObject();
                request.put("language", language);
                request.put("version", getLanguageVersion(language));

                JSONObject file = new JSONObject();
                file.put("name", "solution." + getFileExtension(language));
                file.put("content", code);
                request.put("files", new JSONObject[]{file});

                String result = makeHttpRequest(PISTON_API_URL, request.toString());

                // Parse result and callback
                JSONObject jsonResult = new JSONObject(result);
                String output = jsonResult.getJSONObject("run").getString("stdout");

                // Post to main thread
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                handler.post(() -> callback.onSuccess(output));

            } catch (Exception e) {
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                handler.post(() -> callback.onError(e.getMessage()));
            }
        });
    }

    private String makeHttpRequest(String urlString, String jsonInput) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        try (OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonInput.getBytes("utf-8");
            os.write(input, 0, input.length);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(
            new InputStreamReader(conn.getInputStream(), "utf-8"))) {
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
        }
        conn.disconnect();
        return response.toString();
    }

    private String getLanguageVersion(String language) {
        switch (language) {
            case "java": return "15.0.2";
            case "python": return "3.10.0";
            case "cpp": return "10.2.0";
            case "javascript": return "18.15.0";
            default: return "latest";
        }
    }

    private String getFileExtension(String language) {
        switch (language) {
            case "java": return "java";
            case "python": return "py";
            case "cpp": return "cpp";
            case "javascript": return "js";
            default: return "txt";
        }
    }
}
