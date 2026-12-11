package com.papersetter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Long answer / essay question.
 * May have sub-parts (a, b, c).
 */
public class LongAnswer extends Question {

    private List<String> subParts;

    public LongAnswer(String text, int marks) {
        super(text, marks);
        this.subParts = new ArrayList<>();
    }

    @Override
    public QuestionType getType() {
        return QuestionType.LONG_ANSWER;
    }

    @Override
    public String formatForPaper(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(questionNumber)).append("\n");
        if (!subParts.isEmpty()) {
            char label = 'a';
            for (String part : subParts) {
                sb.append("   ").append(label).append(") ").append(part).append("\n");
                label++;
            }
        }
        return sb.toString();
    }

    @Override
    public boolean isValid() {
        return getText() != null && !getText().isBlank() && getMarks() > 0;
    }

    public List<String> getSubParts() { return new ArrayList<>(subParts); }
    public void addSubPart(String part) { subParts.add(part); }
}
