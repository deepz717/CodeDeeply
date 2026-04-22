package com.example.codedeeply.dsa.models;

public class ComplexityItem {
    private String name;
    private String category;
    private String complexity;
    private String description;
    private String advantages;
    private String disadvantages;

    public ComplexityItem() {}

    public ComplexityItem(String name, String category, String complexity,
                          String description, String advantages, String disadvantages) {
        this.name = name;
        this.category = category;
        this.complexity = complexity;
        this.description = description;
        this.advantages = advantages;
        this.disadvantages = disadvantages;
    }

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getComplexity() { return complexity; }
    public void setComplexity(String complexity) { this.complexity = complexity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAdvantages() { return advantages; }
    public void setAdvantages(String advantages) { this.advantages = advantages; }

    public String getDisadvantages() { return disadvantages; }
    public void setDisadvantages(String disadvantages) { this.disadvantages = disadvantages; }
}
