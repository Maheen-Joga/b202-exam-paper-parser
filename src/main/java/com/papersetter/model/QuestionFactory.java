package com.papersetter.model;

import java.util.List;

/**
 * Factory pattern: creates the right Question subclass from a type string.
 * Keeps creation logic in one place. Easy to extend for new types.
 */
public class QuestionFactory {

    /**
     * Create a Question from its type, text, and marks.
     * Returns the right subclass based on type.
     */
    public static Question create(QuestionType type, String text, int marks) {
        switch (type) {
            case MCQ: return new MCQ(text, marks);
            case SHORT_ANSWER: return new ShortAnswer(text, marks);
            case LONG_ANSWER: return new LongAnswer(text, marks);
            case TRUE_FALSE: return new TrueFalse(text, marks);
            case FILL_BLANK: return new FillBlank(text, marks);
            case MATCH:
            case CASE_BASED: return new LongAnswer(text, marks);
            default: return new ShortAnswer(text, marks);
        }
    }

    /**
     * Create an MCQ with options already set.
     */
    public static MCQ createMCQ(String text, int marks, List<String> options, int correctOption) {
        return new MCQ(text, marks, options, correctOption);
    }

    /**
     * Guess question type from raw text.
     * Looks for patterns like "(A)", "True/False", blanks, etc.
     */
    public static QuestionType guessType(String rawText) {
        String lower = rawText.toLowerCase().strip();

        // MCQ: has option markers like "A)" or "(A)" at start of a line
        if (java.util.regex.Pattern.compile("^\\s*\\(?[aA][).]\\s", java.util.regex.Pattern.MULTILINE)
                .matcher(rawText).find()) {
            return QuestionType.MCQ;
        }

        // True/False
        if (lower.contains("true or false") || lower.contains("true/false")
                || lower.contains("state whether") || lower.contains("state true")) {
            return QuestionType.TRUE_FALSE;
        }

        // Fill in the blank
        if (lower.contains("fill in") || lower.contains("___") || lower.contains("{blank}")) {
            return QuestionType.FILL_BLANK;
        }

        // Match the following
        if (lower.contains("match the following") || lower.contains("match column")) {
            return QuestionType.MATCH;
        }

        // Case-based
        if (lower.contains("read the") && lower.contains("case")
                || lower.contains("read the passage")) {
            return QuestionType.CASE_BASED;
        }

        // Default: check marks to guess short vs long
        // This is a rough heuristic
        return QuestionType.SHORT_ANSWER;
    }
}
