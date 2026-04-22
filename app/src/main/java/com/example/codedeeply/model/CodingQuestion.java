package com.example.codedeeply.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CodingQuestion {
    private String id;
    private String title;
    private String description;
    private String difficulty; // Easy, Medium, Hard
    private List<String> topics; // Arrays, Strings, DP, Trees, etc.
    private double acceptanceRate;
    private int totalSubmissions;
    private int totalAccepted;
    private List<String> companies; // Google, Amazon, Microsoft, etc.
    private List<TestCase> testCases;
    private Map<String, String> starterCode; // language -> code
    private String solutionExplanation;
    private List<String> hints;
    private List<String> constraints;
    private boolean isPremium;
    private String problemUrl;
    private int likes;
    private int dislikes;
    private double frequency; // How frequently asked in interviews
    private List<String> similarQuestions;
    private long timeLimit; // in milliseconds
    private long memoryLimit; // in MB

    // Constructors
    public CodingQuestion() {
        topics = new ArrayList<>();
        companies = new ArrayList<>();
        testCases = new ArrayList<>();
        starterCode = new HashMap<>();
        hints = new ArrayList<>();
        constraints = new ArrayList<>();
        similarQuestions = new ArrayList<>();
    }

    public CodingQuestion(String title, String difficulty, List<String> topics) {
        this();
        this.title = title;
        this.difficulty = difficulty;
        this.topics = topics;
    }

    // TestCase Inner Class
    public static class TestCase {
        private String input;
        private String expectedOutput;
        private String explanation;
        private boolean isSample;

        public TestCase() {}

        public TestCase(String input, String expectedOutput, boolean isSample) {
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.isSample = isSample;
        }

        public TestCase(String input, String expectedOutput, String explanation, boolean isSample) {
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.explanation = explanation;
            this.isSample = isSample;
        }

        // Getters and Setters for TestCase
        public String getInput() { return input; }
        public void setInput(String input) { this.input = input; }

        public String getExpectedOutput() { return expectedOutput; }
        public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public boolean isSample() { return isSample; }
        public void setSample(boolean sample) { isSample = sample; }
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }

    public double getAcceptanceRate() {
        if (totalSubmissions > 0) {
            return (totalAccepted * 100.0) / totalSubmissions;
        }
        return acceptanceRate;
    }

    public void setAcceptanceRate(double acceptanceRate) { this.acceptanceRate = acceptanceRate; }

    public int getTotalSubmissions() { return totalSubmissions; }
    public void setTotalSubmissions(int totalSubmissions) { this.totalSubmissions = totalSubmissions; }

    public int getTotalAccepted() { return totalAccepted; }
    public void setTotalAccepted(int totalAccepted) { this.totalAccepted = totalAccepted; }

    public List<String> getCompanies() { return companies; }
    public void setCompanies(List<String> companies) { this.companies = companies; }

    public List<TestCase> getTestCases() { return testCases; }
    public void setTestCases(List<TestCase> testCases) { this.testCases = testCases; }

    public Map<String, String> getStarterCode() { return starterCode; }
    public void setStarterCode(Map<String, String> starterCode) { this.starterCode = starterCode; }

    public String getSolutionExplanation() { return solutionExplanation; }
    public void setSolutionExplanation(String solutionExplanation) { this.solutionExplanation = solutionExplanation; }

    public List<String> getHints() { return hints; }
    public void setHints(List<String> hints) { this.hints = hints; }

    public List<String> getConstraints() { return constraints; }
    public void setConstraints(List<String> constraints) { this.constraints = constraints; }

    public boolean isPremium() { return isPremium; }
    public void setPremium(boolean premium) { isPremium = premium; }

    public String getProblemUrl() { return problemUrl; }
    public void setProblemUrl(String problemUrl) { this.problemUrl = problemUrl; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public int getDislikes() { return dislikes; }
    public void setDislikes(int dislikes) { this.dislikes = dislikes; }

    public double getFrequency() { return frequency; }
    public void setFrequency(double frequency) { this.frequency = frequency; }

    public List<String> getSimilarQuestions() { return similarQuestions; }
    public void setSimilarQuestions(List<String> similarQuestions) { this.similarQuestions = similarQuestions; }

    public long getTimeLimit() { return timeLimit; }
    public void setTimeLimit(long timeLimit) { this.timeLimit = timeLimit; }

    public long getMemoryLimit() { return memoryLimit; }
    public void setMemoryLimit(long memoryLimit) { this.memoryLimit = memoryLimit; }

    // Helper Methods
    public void addTopic(String topic) {
        if (topics == null) topics = new ArrayList<>();
        if (!topics.contains(topic)) {
            topics.add(topic);
        }
    }

    public void addCompany(String company) {
        if (companies == null) companies = new ArrayList<>();
        if (!companies.contains(company)) {
            companies.add(company);
        }
    }

    public void addTestCase(TestCase testCase) {
        if (testCases == null) testCases = new ArrayList<>();
        testCases.add(testCase);
    }

    public void addHint(String hint) {
        if (hints == null) hints = new ArrayList<>();
        hints.add(hint);
    }

    public void addConstraint(String constraint) {
        if (constraints == null) constraints = new ArrayList<>();
        constraints.add(constraint);
    }

    public void setStarterCodeForLanguage(String language, String code) {
        if (starterCode == null) starterCode = new HashMap<>();
        starterCode.put(language, code);
    }

    public String getStarterCodeForLanguage(String language) {
        if (starterCode != null && starterCode.containsKey(language)) {
            return starterCode.get(language);
        }
        return getDefaultStarterCode(language);
    }

    private String getDefaultStarterCode(String language) {
        switch (language.toLowerCase()) {
            case "python":
                return "# Write your Python solution here\n" +
                    "class Solution:\n" +
                    "    def solve(self):\n" +
                    "        pass";
            case "java":
                return "// Write your Java solution here\n" +
                    "class Solution {\n" +
                    "    public void solve() {\n" +
                    "        // Your code here\n" +
                    "    }\n" +
                    "}";
            case "cpp":
                return "// Write your C++ solution here\n" +
                    "class Solution {\n" +
                    "public:\n" +
                    "    void solve() {\n" +
                    "        // Your code here\n" +
                    "    }\n" +
                    "};";
            case "javascript":
                return "// Write your JavaScript solution here\n" +
                    "function solve() {\n" +
                    "    // Your code here\n" +
                    "}";
            default:
                return "// Write your solution here";
        }
    }

    public int getDifficultyColor() {
        switch (difficulty.toLowerCase()) {
            case "easy":
                return android.graphics.Color.parseColor("#4CAF50"); // Green
            case "medium":
                return android.graphics.Color.parseColor("#FF9800"); // Orange
            case "hard":
                return android.graphics.Color.parseColor("#F44336"); // Red
            default:
                return android.graphics.Color.parseColor("#757575"); // Gray
        }
    }

    public String getFormattedAcceptanceRate() {
        return String.format("%.1f%%", getAcceptanceRate());
    }

    public String getTopicsString() {
        if (topics == null || topics.isEmpty()) return "";
        return String.join(", ", topics);
    }

    public String getCompaniesString() {
        if (companies == null || companies.isEmpty()) return "";
        return String.join(", ", companies);
    }

    @Override
    public String toString() {
        return "CodingQuestion{" +
            "id='" + id + '\'' +
            ", title='" + title + '\'' +
            ", difficulty='" + difficulty + '\'' +
            ", acceptanceRate=" + getAcceptanceRate() +
            ", topics=" + topics +
            ", companies=" + companies +
            '}';
    }
}
