package com.example.codedeeply.model;

public class Language {
    private String name;
    private String description;
    private int iconResId;
    private float rating;
    private int difficulty; // 1-5 scale
    private String category;
    private boolean isFavorite;

    // Constructors
    public Language(String name) {
        this(name, "", 0, 0.0f);
    }

    public Language(String name, String description, int iconResId, float rating) {
        this.name = name;
        this.description = description;
        this.iconResId = iconResId;
        this.rating = rating;
        this.difficulty = 3;
        this.category = "General";
        this.isFavorite = false;
    }

    public Language(String name, String description, int iconResId, float rating,
                    int difficulty, String category) {
        this.name = name;
        this.description = description;
        this.iconResId = iconResId;
        this.rating = rating;
        this.difficulty = difficulty;
        this.category = category;
        this.isFavorite = false;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        if (difficulty >= 1 && difficulty <= 5) {
            this.difficulty = difficulty;
        }
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    // Helper methods
    public String getDifficultyText() {
        switch (difficulty) {
            case 1: return "Very Easy";
            case 2: return "Easy";
            case 3: return "Medium";
            case 4: return "Hard";
            case 5: return "Very Hard";
            default: return "Medium";
        }
    }

    public String getDifficultyStars() {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            stars.append(i < difficulty ? "★" : "☆");
        }
        return stars.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Language language = (Language) o;
        return name.equals(language.name);
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String toString() {
        return "Language{" +
            "name='" + name + '\'' +
            ", description='" + description + '\'' +
            ", rating=" + rating +
            ", difficulty=" + difficulty +
            ", category='" + category + '\'' +
            ", isFavorite=" + isFavorite +
            '}';
    }
}
