package com.papersetter.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all question types.
 * Demonstrates: abstraction, encapsulation, template method pattern.
 *
 * Every question has common fields (text, marks, chapter, etc.)
 * but each subclass defines how it formats itself and validates its data.
 */
public abstract class Question {

    private int id;
    private String text;
    private String subject;
    private String chapter;
    private String topic;
    private int marks;
    private Difficulty difficulty;
    private String answer;
    private String solution;
    private boolean hasMath;        // contains LaTeX/KaTeX formulas
    private boolean hasDiagram;     // has an associated image
    private String diagramPath;     // path to diagram image file
    private int sourcePage;         // which PDF page this came from
    private String sourceFile;      // which PDF file this came from
    private List<String> tags;

    protected Question(String text, int marks) {
        this.text = text;
        this.marks = marks;
        this.difficulty = Difficulty.MEDIUM;
        this.tags = new ArrayList<>();
        this.hasMath = false;
        this.hasDiagram = false;
    }

    // --- Abstract methods (subclasses must implement) ---

    /** Returns the question type. */
    public abstract QuestionType getType();

    /** Formats the question for display on a paper. */
    public abstract String formatForPaper(int questionNumber);

    /** Validates that the question has all required fields. */
    public abstract boolean isValid();

    // --- Common formatting (Template Method) ---

    /**
     * Builds the standard header line for any question on a paper.
     * Subclasses call this, then add type-specific content.
     */
    protected String formatHeader(int questionNumber) {
        StringBuilder sb = new StringBuilder();
        sb.append("Q").append(questionNumber).append(". ");
        sb.append(text);
        sb.append("  [").append(marks).append(marks == 1 ? " mark" : " marks").append("]");
        return sb.toString();
    }

    /**
     * Returns a one-line summary for listing in the question bank.
     */
    public String summary() {
        String preview = text.length() > 60 ? text.substring(0, 57) + "..." : text;
        return String.format("[%s] %s (%d marks, %s)",
                getType().getDisplayName(), preview, marks, difficulty.getLabel());
    }

    // --- Getters and Setters (encapsulation) ---

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getChapter() { return chapter; }
    public void setChapter(String chapter) { this.chapter = chapter; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public int getMarks() { return marks; }
    public void setMarks(int marks) { this.marks = marks; }

    public Difficulty getDifficulty() { return difficulty; }
    public void setDifficulty(Difficulty difficulty) { this.difficulty = difficulty; }

    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }

    public String getSolution() { return solution; }
    public void setSolution(String solution) { this.solution = solution; }

    public boolean hasMath() { return hasMath; }
    public void setHasMath(boolean hasMath) { this.hasMath = hasMath; }

    public boolean hasDiagram() { return hasDiagram; }
    public void setHasDiagram(boolean hasDiagram) { this.hasDiagram = hasDiagram; }

    public String getDiagramPath() { return diagramPath; }
    public void setDiagramPath(String diagramPath) { this.diagramPath = diagramPath; }

    public int getSourcePage() { return sourcePage; }
    public void setSourcePage(int sourcePage) { this.sourcePage = sourcePage; }

    public String getSourceFile() { return sourceFile; }
    public void setSourceFile(String sourceFile) { this.sourceFile = sourceFile; }

    public List<String> getTags() { return new ArrayList<>(tags); }
    public void addTag(String tag) { this.tags.add(tag); }

    @Override
    public String toString() {
        return summary();
    }
}
