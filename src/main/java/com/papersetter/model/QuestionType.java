package com.papersetter.model;

/**
 * Enum representing all supported question types.
 * Each type knows how to describe itself and its expected answer format.
 */
public enum QuestionType {
    MCQ("Multiple Choice", "Select one correct option"),
    SHORT_ANSWER("Short Answer", "Write a brief answer (2-3 sentences)"),
    LONG_ANSWER("Long Answer", "Write a detailed answer"),
    TRUE_FALSE("True/False", "State whether the statement is true or false"),
    FILL_BLANK("Fill in the Blank", "Complete the missing word or phrase"),
    MATCH("Match the Following", "Match items from column A to column B"),
    CASE_BASED("Case-Based", "Read the case and answer the questions");

    private final String displayName;
    private final String answerFormat;

    QuestionType(String displayName, String answerFormat) {
        this.displayName = displayName;
        this.answerFormat = answerFormat;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getAnswerFormat() {
        return answerFormat;
    }
}
