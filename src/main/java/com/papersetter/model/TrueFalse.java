package com.papersetter.model;

/**
 * True/False question.
 * Statement + correct boolean answer.
 */
public class TrueFalse extends Question {

    private boolean correctAnswer;

    public TrueFalse(String text, int marks, boolean correctAnswer) {
        super(text, marks);
        this.correctAnswer = correctAnswer;
    }

    public TrueFalse(String text, int marks) {
        super(text, marks);
        this.correctAnswer = true; // default, will be set later
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public String formatForPaper(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append(formatHeader(questionNumber)).append("\n");
        sb.append("   [ TRUE ]    [ FALSE ]\n");
        return sb.toString();
    }

    @Override
    public boolean isValid() {
        return getText() != null && !getText().isBlank() && getMarks() > 0;
    }

    public boolean getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(boolean correctAnswer) { this.correctAnswer = correctAnswer; }
}
