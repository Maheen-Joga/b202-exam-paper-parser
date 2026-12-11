package com.papersetter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Fill in the blank question.
 * Text has blanks marked with "___" or "{blank}".
 * Answers list maps to each blank in order.
 */
public class FillBlank extends Question {

    private List<String> blanks; // correct answers for each blank

    public FillBlank(String text, int marks) {
        super(text, marks);
        this.blanks = new ArrayList<>();
    }

    @Override
    public QuestionType getType() {
        return QuestionType.FILL_BLANK;
    }

    @Override
    public String formatForPaper(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(questionNumber)).append("\n");
        return sb.toString();
    }

    @Override
    public boolean isValid() {
        return getText() != null && !getText().isBlank() && getMarks() > 0;
    }

    public List<String> getBlanks() { return new ArrayList<>(blanks); }
    public void addBlank(String answer) { blanks.add(answer); }
}
