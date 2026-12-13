package com.papersetter.generator;

import com.papersetter.bank.QuestionBank;
import com.papersetter.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Generates exam papers from the question bank.
 * Picks questions based on PaperConfig rules.
 * Tries to hit exact target marks total.
 */
public class PaperGenerator {

    private final QuestionBank bank;
    private final Random random;

    public PaperGenerator(QuestionBank bank) {
        this.bank = bank;
        this.random = new Random();
    }

    /**
     * Generate a paper based on config.
     * Returns ordered list of questions that fit the rules.
     */
    public List<Question> generate(PaperConfig config) {
        // Step 1: Get all candidate questions
        List<Question> pool = bank.getAll();

        // Step 2: Filter by config
        pool = filterPool(pool, config);

        if (pool.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 3: Shuffle for randomness
        Collections.shuffle(pool, random);

        // Step 4: Pick questions to hit target marks
        return pickQuestions(pool, config);
    }

    /**
     * Filter the pool based on config rules.
     */
    private List<Question> filterPool(List<Question> pool, PaperConfig config) {
        return pool.stream()
                .filter(q -> {
                    // Filter by chapter
                    if (!config.getChapters().isEmpty()
                            && !config.getChapters().contains(q.getChapter())) {
                        return false;
                    }
                    // Filter by type
                    if (!config.getAllowedTypes().isEmpty()) {
                        if (!config.getAllowedTypes().contains(q.getType())) return false;
                    }
                    // Filter by difficulty
                    if (!config.getAllowedDifficulties().isEmpty()) {
                        if (!config.getAllowedDifficulties().contains(q.getDifficulty())) return false;
                    }
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * Greedy pick: add questions until we hit total marks.
     * Tracks type counts to respect maximums.
     */
    private List<Question> pickQuestions(List<Question> pool, PaperConfig config) {
        List<Question> picked = new ArrayList<>();
        int currentMarks = 0;
        int target = config.getTotalMarks();

        // Track type counts
        Map<QuestionType, Integer> typeCounts = new EnumMap<>(QuestionType.class);

        for (Question q : pool) {
            if (currentMarks >= target) break;
            if (currentMarks + q.getMarks() > target) continue;

            // Check type limits
            if (!withinTypeLimit(q.getType(), typeCounts, config)) continue;

            picked.add(q);
            currentMarks += q.getMarks();
            typeCounts.merge(q.getType(), 1, Integer::sum);
        }

        // Sort picked questions: MCQs first, then short, then long
        picked.sort(Comparator.comparingInt(q -> q.getType().ordinal()));

        return picked;
    }

    /**
     * Check if adding one more of this type is within limits.
     */
    private boolean withinTypeLimit(QuestionType type, Map<QuestionType, Integer> counts, PaperConfig config) {
        int current = counts.getOrDefault(type, 0);

        switch (type) {
            case MCQ: return config.getMaxMCQ() == 0 || current < config.getMaxMCQ();
            case SHORT_ANSWER: return config.getMaxShortAnswer() == 0 || current < config.getMaxShortAnswer();
            case LONG_ANSWER: return config.getMaxLongAnswer() == 0 || current < config.getMaxLongAnswer();
            default: return true;
        }
    }

    /**
     * Format a generated paper as text output.
     */
    public String formatPaper(List<Question> questions, PaperConfig config) {
        StringBuilder sb = new StringBuilder();

        // Header
        sb.append("=".repeat(60)).append("\n");
        sb.append("  ").append(config.getTitle().toUpperCase()).append("\n");
        if (!config.getSubject().isEmpty()) {
            sb.append("  Subject: ").append(config.getSubject()).append("\n");
        }
        sb.append("  Total Marks: ").append(config.getTotalMarks());
        sb.append("  |  Time: ").append(config.getTimeMinutes()).append(" minutes\n");
        sb.append("=".repeat(60)).append("\n\n");

        // Questions
        int num = 1;
        QuestionType lastType = null;
        int sectionTotal = 0;

        for (Question q : questions) {
            // Section header when type changes
            if (lastType != q.getType()) {
                if (lastType != null) {
                    sb.append("  Section total: ").append(sectionTotal).append(" marks\n");
                    sb.append("-".repeat(40)).append("\n\n");
                    sectionTotal = 0;
                }
                sb.append("--- ").append(q.getType().getDisplayName().toUpperCase()).append(" ---\n");
                sb.append("  (").append(q.getType().getAnswerFormat()).append(")\n\n");
                lastType = q.getType();
            }

            sb.append(q.formatForPaper(num)).append("\n");
            sectionTotal += q.getMarks();
            num++;
        }

        // Final section total
        if (lastType != null) {
            sb.append("  Section total: ").append(sectionTotal).append(" marks\n");
        }

        // Footer
        int totalMarks = questions.stream().mapToInt(Question::getMarks).sum();
        sb.append("\n").append("=".repeat(60)).append("\n");
        sb.append("  TOTAL: ").append(totalMarks).append(" marks\n");
        sb.append("  Questions: ").append(questions.size()).append("\n");
        sb.append("=".repeat(60)).append("\n");

        return sb.toString();
    }
}
