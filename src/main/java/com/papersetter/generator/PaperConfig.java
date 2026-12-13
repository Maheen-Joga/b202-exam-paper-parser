package com.papersetter.generator;

import com.papersetter.model.Difficulty;
import com.papersetter.model.QuestionType;

import java.util.ArrayList;
import java.util.List;

/**
 * Config for generating a paper.
 * User sets: total marks, which chapters, which types, difficulty mix, etc.
 */
public class PaperConfig {

    private String title;
    private String subject;
    private int totalMarks;
    private int timeMinutes;

    // Filters (null = no filter, include all)
    private List<String> chapters;
    private List<QuestionType> allowedTypes;
    private List<Difficulty> allowedDifficulties;

    // How many of each type (0 = no limit)
    private int maxMCQ;
    private int maxShortAnswer;
    private int maxLongAnswer;

    public PaperConfig() {
        this.title = "Exam Paper";
        this.subject = "";
        this.totalMarks = 100;
        this.timeMinutes = 180;
        this.chapters = new ArrayList<>();
        this.allowedTypes = new ArrayList<>();
        this.allowedDifficulties = new ArrayList<>();
    }

    // --- Builder-style setters ---

    public PaperConfig title(String title) { this.title = title; return this; }
    public PaperConfig subject(String subject) { this.subject = subject; return this; }
    public PaperConfig totalMarks(int marks) { this.totalMarks = marks; return this; }
    public PaperConfig timeMinutes(int mins) { this.timeMinutes = mins; return this; }

    public PaperConfig addChapter(String chapter) { chapters.add(chapter); return this; }
    public PaperConfig addType(QuestionType type) { allowedTypes.add(type); return this; }
    public PaperConfig addDifficulty(Difficulty d) { allowedDifficulties.add(d); return this; }

    public PaperConfig maxMCQ(int n) { this.maxMCQ = n; return this; }
    public PaperConfig maxShortAnswer(int n) { this.maxShortAnswer = n; return this; }
    public PaperConfig maxLongAnswer(int n) { this.maxLongAnswer = n; return this; }

    // --- Getters ---

    public String getTitle() { return title; }
    public String getSubject() { return subject; }
    public int getTotalMarks() { return totalMarks; }
    public int getTimeMinutes() { return timeMinutes; }
    public List<String> getChapters() { return chapters; }
    public List<QuestionType> getAllowedTypes() { return allowedTypes; }
    public List<Difficulty> getAllowedDifficulties() { return allowedDifficulties; }
    public int getMaxMCQ() { return maxMCQ; }
    public int getMaxShortAnswer() { return maxShortAnswer; }
    public int getMaxLongAnswer() { return maxLongAnswer; }
}
