package com.example.codedeeply.dsa.models;

import java.util.ArrayList;
import java.util.List;

public class DSATopic {
    private String id;
    private String title;
    private String description;
    private String category; // Arrays, Linked Lists, Trees, Graphs, etc.
    private int iconResId;
    private List<DSAProblem> problems;
    private List<Algorithm> algorithms;
    private double completionRate;
    private boolean isCompleted;
    private String difficulty; // Beginner, Intermediate, Advanced
    private String prerequisites;
    private String timeEstimate; // e.g., "2-3 hours"
    private List<String> keyConcepts;
    private int problemCount;
    private int solvedCount;
    private String color;

    // Constructors
    public DSATopic() {
        problems = new ArrayList<>();
        algorithms = new ArrayList<>();
        keyConcepts = new ArrayList<>();
    }

    public DSATopic(String id, String title, String description, String category,
                    int iconResId, String difficulty) {
        this();
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.iconResId = iconResId;
        this.difficulty = difficulty;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getIconResId() { return iconResId; }
    public void setIconResId(int iconResId) { this.iconResId = iconResId; }

    public List<DSAProblem> getProblems() { return problems; }
    public void setProblems(List<DSAProblem> problems) { this.problems = problems; }

    public List<Algorithm> getAlgorithms() { return algorithms; }
    public void setAlgorithms(List<Algorithm> algorithms) { this.algorithms = algorithms; }

    public double getCompletionRate() { return completionRate; }
    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
        this.isCompleted = completionRate >= 1.0;
    }

    public boolean isCompleted() { return isCompleted; }
    public void setCompleted(boolean completed) {
        isCompleted = completed;
        this.completionRate = completed ? 1.0 : 0.0;
    }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getPrerequisites() { return prerequisites; }
    public void setPrerequisites(String prerequisites) { this.prerequisites = prerequisites; }

    public String getTimeEstimate() { return timeEstimate; }
    public void setTimeEstimate(String timeEstimate) { this.timeEstimate = timeEstimate; }

    public List<String> getKeyConcepts() { return keyConcepts; }
    public void setKeyConcepts(List<String> keyConcepts) { this.keyConcepts = keyConcepts; }

    public int getProblemCount() { return problemCount; }
    public void setProblemCount(int problemCount) { this.problemCount = problemCount; }

    public int getSolvedCount() { return solvedCount; }
    public void setSolvedCount(int solvedCount) { this.solvedCount = solvedCount; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    // Helper Methods
    public void addProblem(DSAProblem problem) {
        if (problems == null) problems = new ArrayList<>();
        problems.add(problem);
        problemCount++;
    }

    public void addAlgorithm(Algorithm algorithm) {
        if (algorithms == null) algorithms = new ArrayList<>();
        algorithms.add(algorithm);
    }

    public void addKeyConcept(String concept) {
        if (keyConcepts == null) keyConcepts = new ArrayList<>();
        if (!keyConcepts.contains(concept)) {
            keyConcepts.add(concept);
        }
    }

    public void removeProblem(DSAProblem problem) {
        if (problems != null) {
            problems.remove(problem);
            problemCount--;
        }
    }

    public void updateProgress() {
        if (problemCount > 0) {
            completionRate = (double) solvedCount / problemCount;
            isCompleted = completionRate >= 1.0;
        } else {
            completionRate = 0.0;
            isCompleted = false;
        }
    }

    public String getProgressText() {
        return solvedCount + "/" + problemCount + " problems solved";
    }

    public int getDifficultyColor() {
        switch (difficulty.toLowerCase()) {
            case "beginner":
                return android.graphics.Color.parseColor("#4CAF50"); // Green
            case "intermediate":
                return android.graphics.Color.parseColor("#FF9800"); // Orange
            case "advanced":
                return android.graphics.Color.parseColor("#F44336"); // Red
            default:
                return android.graphics.Color.parseColor("#9E9E9E"); // Gray
        }
    }

    public String getFormattedCompletion() {
        return String.format("%.0f%%", completionRate * 100);
    }

    @Override
    public String toString() {
        return "DSATopic{" +
            "id='" + id + '\'' +
            ", title='" + title + '\'' +
            ", category='" + category + '\'' +
            ", difficulty='" + difficulty + '\'' +
            ", completionRate=" + completionRate +
            ", problems=" + problemCount +
            ", solved=" + solvedCount +
            '}';
    }
}
