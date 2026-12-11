package com.papersetter.model;

/**
 * Difficulty levels for questions.
 */
public enum Difficulty {
    EASY(1, "Easy"),
    MEDIUM(2, "Medium"),
    HARD(3, "Hard");

    private final int level;
    private final String label;

    Difficulty(int level, String label) {
        this.level = level;
        this.label = label;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Parse difficulty from a string (case-insensitive).
     */
    public static Difficulty fromString(String text) {
        for (Difficulty d : values()) {
            if (d.label.equalsIgnoreCase(text)) {
                return d;
            }
        }
        return MEDIUM; // default
    }
}
