package com.example.codedeeply.dsa.models;

import java.util.ArrayList;
import java.util.List;

public class DSAProblem {
    private String id;
    private String title;
    private String description;
    private String topicId;
    private String difficulty; // Easy, Medium, Hard
    private List<String> tags; // Two Pointers, DP, BFS, DFS, etc.
    private List<Solution> solutions;
    private List<TestCase> testCases;
    private String hint;
    private String solutionExplanation;
    private double acceptanceRate;
    private boolean isSolved;
    private long timeLimit;
    private long spaceLimit;
    private String starterCode;
    private List<String> companies; // FAANG companies
    private double frequency; // Interview frequency
    private int attempts;
    private int successfulAttempts;
    private String problemType; // Implementation, Optimization, Analysis
    private String constraints;
    private String followUp;
    private String note;
    private boolean isBookmarked;
    private long lastAttempted;
    private String userSolution;

    // Nested Classes
    public static class Solution {
        private String language;
        private String code;
        private String timeComplexity;
        private String spaceComplexity;
        private String explanation;
        private boolean isOptimal;
        private String approach; // Brute Force, Two Pointers, DP, etc.

        // Constructors
        public Solution() {}

        public Solution(String language, String code, String timeComplexity,
                        String spaceComplexity, String explanation) {
            this.language = language;
            this.code = code;
            this.timeComplexity = timeComplexity;
            this.spaceComplexity = spaceComplexity;
            this.explanation = explanation;
            this.isOptimal = true;
        }

        // Getters and Setters
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getTimeComplexity() { return timeComplexity; }
        public void setTimeComplexity(String timeComplexity) { this.timeComplexity = timeComplexity; }

        public String getSpaceComplexity() { return spaceComplexity; }
        public void setSpaceComplexity(String spaceComplexity) { this.spaceComplexity = spaceComplexity; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public boolean isOptimal() { return isOptimal; }
        public void setOptimal(boolean optimal) { isOptimal = optimal; }

        public String getApproach() { return approach; }
        public void setApproach(String approach) { this.approach = approach; }

        @Override
        public String toString() {
            return "Solution{" +
                "language='" + language + '\'' +
                ", approach='" + approach + '\'' +
                ", timeComplexity='" + timeComplexity + '\'' +
                ", isOptimal=" + isOptimal +
                '}';
        }
    }

    public static class TestCase {
        private String input;
        private String expectedOutput;
        private String explanation;
        private boolean isSample;
        private String inputType;
        private String outputType;

        // Constructors
        public TestCase(String input, String expectedOutput, String explanation, boolean isSample) {
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.explanation = explanation;
            this.isSample = isSample;
        }

        public TestCase(String input, String expectedOutput, boolean isSample) {
            this.input = input;
            this.expectedOutput = expectedOutput;
            this.isSample = isSample;
        }

        // Getters and Setters
        public String getInput() { return input; }
        public void setInput(String input) { this.input = input; }

        public String getExpectedOutput() { return expectedOutput; }
        public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public boolean isSample() { return isSample; }
        public void setSample(boolean sample) { isSample = sample; }

        public String getInputType() { return inputType; }
        public void setInputType(String inputType) { this.inputType = inputType; }

        public String getOutputType() { return outputType; }
        public void setOutputType(String outputType) { this.outputType = outputType; }

        @Override
        public String toString() {
            return "TestCase{" +
                "input='" + input + '\'' +
                ", expectedOutput='" + expectedOutput + '\'' +
                ", isSample=" + isSample +
                '}';
        }
    }

    // Constructors
    public DSAProblem() {
        tags = new ArrayList<>();
        solutions = new ArrayList<>();
        testCases = new ArrayList<>();
        companies = new ArrayList<>();
    }

    public DSAProblem(String id, String title, String difficulty, String topicId) {
        this();
        this.id = id;
        this.title = title;
        this.difficulty = difficulty;
        this.topicId = topicId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTopicId() { return topicId; }
    public void setTopicId(String topicId) { this.topicId = topicId; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public List<Solution> getSolutions() { return solutions; }
    public void setSolutions(List<Solution> solutions) { this.solutions = solutions; }

    public List<TestCase> getTestCases() { return testCases; }
    public void setTestCases(List<TestCase> testCases) { this.testCases = testCases; }

    public String getHint() { return hint; }
    public void setHint(String hint) { this.hint = hint; }

    public String getSolutionExplanation() { return solutionExplanation; }
    public void setSolutionExplanation(String solutionExplanation) { this.solutionExplanation = solutionExplanation; }

    public double getAcceptanceRate() { return acceptanceRate; }
    public void setAcceptanceRate(double acceptanceRate) { this.acceptanceRate = acceptanceRate; }

    public boolean isSolved() { return isSolved; }
    public void setSolved(boolean solved) { isSolved = solved; }

    public long getTimeLimit() { return timeLimit; }
    public void setTimeLimit(long timeLimit) { this.timeLimit = timeLimit; }

    public long getSpaceLimit() { return spaceLimit; }
    public void setSpaceLimit(long spaceLimit) { this.spaceLimit = spaceLimit; }

    public String getStarterCode() { return starterCode; }
    public void setStarterCode(String starterCode) { this.starterCode = starterCode; }

    public List<String> getCompanies() { return companies; }
    public void setCompanies(List<String> companies) { this.companies = companies; }

    public double getFrequency() { return frequency; }
    public void setFrequency(double frequency) { this.frequency = frequency; }

    public int getAttempts() { return attempts; }
    public void setAttempts(int attempts) { this.attempts = attempts; }

    public int getSuccessfulAttempts() { return successfulAttempts; }
    public void setSuccessfulAttempts(int successfulAttempts) { this.successfulAttempts = successfulAttempts; }

    public String getProblemType() { return problemType; }
    public void setProblemType(String problemType) { this.problemType = problemType; }

    public String getConstraints() { return constraints; }
    public void setConstraints(String constraints) { this.constraints = constraints; }

    public String getFollowUp() { return followUp; }
    public void setFollowUp(String followUp) { this.followUp = followUp; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public boolean isBookmarked() { return isBookmarked; }
    public void setBookmarked(boolean bookmarked) { isBookmarked = bookmarked; }

    public long getLastAttempted() { return lastAttempted; }
    public void setLastAttempted(long lastAttempted) { this.lastAttempted = lastAttempted; }

    public String getUserSolution() { return userSolution; }
    public void setUserSolution(String userSolution) { this.userSolution = userSolution; }

    // Helper Methods
    public void addTag(String tag) {
        if (tags == null) tags = new ArrayList<>();
        if (!tags.contains(tag)) tags.add(tag);
    }

    public void addSolution(Solution solution) {
        if (solutions == null) solutions = new ArrayList<>();
        solutions.add(solution);
    }

    public void addTestCase(TestCase testCase) {
        if (testCases == null) testCases = new ArrayList<>();
        testCases.add(testCase);
    }

    public void addCompany(String company) {
        if (companies == null) companies = new ArrayList<>();
        if (!companies.contains(company)) companies.add(company);
    }

    public Solution getOptimalSolution() {
        if (solutions == null || solutions.isEmpty()) return null;
        for (Solution solution : solutions) {
            if (solution.isOptimal()) return solution;
        }
        return solutions.get(0);
    }

    public Solution getSolutionForLanguage(String language) {
        if (solutions == null || language == null) return null;
        for (Solution solution : solutions) {
            if (solution != null && solution.getLanguage() != null
                    && solution.getLanguage().equalsIgnoreCase(language)) {
                return solution;
            }
        }
        return null;
    }

    public List<TestCase> getSampleTestCases() {
        List<TestCase> samples = new ArrayList<>();
        if (testCases != null) {
            for (TestCase testCase : testCases) {
                if (testCase.isSample()) samples.add(testCase);
            }
        }
        return samples;
    }

    public List<TestCase> getHiddenTestCases() {
        List<TestCase> hidden = new ArrayList<>();
        if (testCases != null) {
            for (TestCase testCase : testCases) {
                if (!testCase.isSample()) hidden.add(testCase);
            }
        }
        return hidden;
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

    public String getTagsString() {
        if (tags == null || tags.isEmpty()) return "";
        return String.join(", ", tags);
    }

    public String getCompaniesString() {
        if (companies == null || companies.isEmpty()) return "";
        return String.join(", ", companies);
    }

    public String getSuccessRate() {
        if (attempts == 0) return "0%";
        double rate = (double) successfulAttempts / attempts * 100;
        return String.format("%.1f%%", rate);
    }

    public void recordAttempt(boolean successful) {
        attempts++;
        if (successful) successfulAttempts++;
        lastAttempted = System.currentTimeMillis();
    }

    @Override
    public String toString() {
        return "DSAProblem{" +
            "id='" + id + '\'' +
            ", title='" + title + '\'' +
            ", difficulty='" + difficulty + '\'' +
            ", topicId='" + topicId + '\'' +
            ", isSolved=" + isSolved +
            ", acceptanceRate=" + acceptanceRate +
            '}';
    }
}
