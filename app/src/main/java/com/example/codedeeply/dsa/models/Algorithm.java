package com.example.codedeeply.dsa.models;

import java.util.ArrayList;
import java.util.List;

public class Algorithm {
    private String id;
    private String name;
    private String description;
    private String timeComplexityBest;
    private String timeComplexityWorst;
    private String timeComplexityAverage;
    private String spaceComplexity;
    private String implementation;
    private List<String> useCases;
    private List<String> advantages;
    private List<String> disadvantages;
    private String visualizationUrl;
    private boolean isImplemented;
    private List<CodeExample> codeExamples;
    private String category; // Sorting, Searching, Graph, etc.
    private String difficulty; // Easy, Medium, Hard
    private List<String> relatedAlgorithms;
    private String pseudoCode;
    private String mathematicalAnalysis;

    public static class CodeExample {
        private String language;
        private String code;
        private String explanation;
        private String timeComplexity;
        private String spaceComplexity;

        public CodeExample() {}

        public CodeExample(String language, String code, String explanation) {
            this.language = language;
            this.code = code;
            this.explanation = explanation;
        }

        // Getters and Setters
        public String getLanguage() { return language; }
        public void setLanguage(String language) { this.language = language; }

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }

        public String getExplanation() { return explanation; }
        public void setExplanation(String explanation) { this.explanation = explanation; }

        public String getTimeComplexity() { return timeComplexity; }
        public void setTimeComplexity(String timeComplexity) { this.timeComplexity = timeComplexity; }

        public String getSpaceComplexity() { return spaceComplexity; }
        public void setSpaceComplexity(String spaceComplexity) { this.spaceComplexity = spaceComplexity; }
    }

    // Constructors
    public Algorithm() {
        useCases = new ArrayList<>();
        advantages = new ArrayList<>();
        disadvantages = new ArrayList<>();
        codeExamples = new ArrayList<>();
        relatedAlgorithms = new ArrayList<>();
    }

    public Algorithm(String id, String name, String category, String difficulty) {
        this();
        this.id = id;
        this.name = name;
        this.category = category;
        this.difficulty = difficulty;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTimeComplexityBest() { return timeComplexityBest; }
    public void setTimeComplexityBest(String timeComplexityBest) { this.timeComplexityBest = timeComplexityBest; }

    public String getTimeComplexityWorst() { return timeComplexityWorst; }
    public void setTimeComplexityWorst(String timeComplexityWorst) { this.timeComplexityWorst = timeComplexityWorst; }

    public String getTimeComplexityAverage() { return timeComplexityAverage; }
    public void setTimeComplexityAverage(String timeComplexityAverage) { this.timeComplexityAverage = timeComplexityAverage; }

    public String getSpaceComplexity() { return spaceComplexity; }
    public void setSpaceComplexity(String spaceComplexity) { this.spaceComplexity = spaceComplexity; }

    public String getImplementation() { return implementation; }
    public void setImplementation(String implementation) { this.implementation = implementation; }

    public List<String> getUseCases() { return useCases; }
    public void setUseCases(List<String> useCases) { this.useCases = useCases; }

    public List<String> getAdvantages() { return advantages; }
    public void setAdvantages(List<String> advantages) { this.advantages = advantages; }

    public List<String> getDisadvantages() { return disadvantages; }
    public void setDisadvantages(List<String> disadvantages) { this.disadvantages = disadvantages; }

    public String getVisualizationUrl() { return visualizationUrl; }
    public void setVisualizationUrl(String visualizationUrl) { this.visualizationUrl = visualizationUrl; }

    public boolean isImplemented() { return isImplemented; }
    public void setImplemented(boolean implemented) { isImplemented = implemented; }

    public List<CodeExample> getCodeExamples() { return codeExamples; }
    public void setCodeExamples(List<CodeExample> codeExamples) { this.codeExamples = codeExamples; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public List<String> getRelatedAlgorithms() { return relatedAlgorithms; }
    public void setRelatedAlgorithms(List<String> relatedAlgorithms) { this.relatedAlgorithms = relatedAlgorithms; }

    public String getPseudoCode() { return pseudoCode; }
    public void setPseudoCode(String pseudoCode) { this.pseudoCode = pseudoCode; }

    public String getMathematicalAnalysis() { return mathematicalAnalysis; }
    public void setMathematicalAnalysis(String mathematicalAnalysis) { this.mathematicalAnalysis = mathematicalAnalysis; }

    // Helper Methods
    public void addUseCase(String useCase) {
        if (useCases == null) useCases = new ArrayList<>();
        if (!useCases.contains(useCase)) useCases.add(useCase);
    }

    public void addAdvantage(String advantage) {
        if (advantages == null) advantages = new ArrayList<>();
        if (!advantages.contains(advantage)) advantages.add(advantage);
    }

    public void addDisadvantage(String disadvantage) {
        if (disadvantages == null) disadvantages = new ArrayList<>();
        if (!disadvantages.contains(disadvantage)) disadvantages.add(disadvantage);
    }

    public void addCodeExample(CodeExample example) {
        if (codeExamples == null) codeExamples = new ArrayList<>();
        codeExamples.add(example);
    }

    public void addRelatedAlgorithm(String algorithm) {
        if (relatedAlgorithms == null) relatedAlgorithms = new ArrayList<>();
        if (!relatedAlgorithms.contains(algorithm)) relatedAlgorithms.add(algorithm);
    }

    public CodeExample getCodeExampleForLanguage(String language) {
        if (codeExamples == null) return null;
        for (CodeExample example : codeExamples) {
            if (example.getLanguage().equalsIgnoreCase(language)) {
                return example;
            }
        }
        return null;
    }

    public String getComplexitySummary() {
        return "Time: " + timeComplexityAverage + " (Best: " + timeComplexityBest +
            ", Worst: " + timeComplexityWorst + "), Space: " + spaceComplexity;
    }

    public int getDifficultyColor() {
        if (difficulty == null) return android.graphics.Color.parseColor("#9E9E9E");

        switch (difficulty.toLowerCase()) {
            case "easy":
                return android.graphics.Color.parseColor("#4CAF50");
            case "medium":
                return android.graphics.Color.parseColor("#FF9800");
            case "hard":
                return android.graphics.Color.parseColor("#F44336");
            default:
                return android.graphics.Color.parseColor("#9E9E9E");
        }
    }

    @Override
    public String toString() {
        return "Algorithm{" +
            "id='" + id + '\'' +
            ", name='" + name + '\'' +
            ", category='" + category + '\'' +
            ", difficulty='" + difficulty + '\'' +
            ", timeComplexity='" + timeComplexityAverage + '\'' +
            '}';
    }
}
