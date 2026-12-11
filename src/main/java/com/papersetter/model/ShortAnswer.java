package com.papersetter.model;

/**
 * Short answer question.
 * Expects a brief response (a few words to 2-3 sentences).
 */
public class ShortAnswer extends Question {

    private int maxWords;

    public ShortAnswer(String text, int marks) {
        super(text, marks);
        this.maxWords = 50; // default
    }

    @Override
    public QuestionType getType() {
        return QuestionType.SHORT_ANSWER;
    }

    @Override
    public String formatForPaper(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(questionNumber)).append("\n");
        // leave space for answer
        sb.append("   Ans: _______________________________________________\n");
        return sb.toString();
    }

    @Override
    public boolean isValid() {
        return getText() != null && !getText().isBlank() && getMarks() > 0;
    }

    public int getMaxWords() { return maxWords; }
    public void setMaxWords(int maxWords) { this.maxWords = maxWords; }
}
