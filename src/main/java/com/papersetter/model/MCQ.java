package com.papersetter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Multiple Choice Question.
 * Has options (A, B, C, D...) and one correct answer.
 */
public class MCQ extends Question {

    private List<String> options;
    private int correctOption; // 0-based index

    public MCQ(String text, int marks, List<String> options, int correctOption) {
        super(text, marks);
        this.options = new ArrayList<>(options);
        this.correctOption = correctOption;
    }

    public MCQ(String text, int marks) {
        super(text, marks);
        this.options = new ArrayList<>();
        this.correctOption = -1;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MCQ;
    }

    @Override
    public String formatForPaper(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(questionNumber)).append("\n");
        char label = 'A';
        for (String option : options) {
            sb.append("   ").append(label).append(") ").append(option).append("\n");
            label++;
        }
        return sb.toString();
    }

    @Override
    public boolean isValid() {
        // correctOption can be -1 (unknown) when imported from PDF
        return getText() != null && !getText().isBlank()
                && !options.isEmpty()
                && getMarks() > 0;
    }

    // --- MCQ-specific methods ---

    public List<String> getOptions() { return new ArrayList<>(options); }

    public void addOption(String option) { options.add(option); }

    public int getCorrectOption() { return correctOption; }
    public void setCorrectOption(int correctOption) { this.correctOption = correctOption; }

    public String getCorrectOptionText() {
        if (correctOption >= 0 && correctOption < options.size()) {
            return options.get(correctOption);
        }
        return null;
    }
}
