package com.papersetter.parser;

import com.papersetter.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Extracts individual questions from raw PDF text.
 *
 * Steps: cut off the answer key / OMR sheet, split into questions by
 * counting 1, 2, 3 ..., clean out header and watermark noise, then
 * split MCQ options. Questions that are too broken to use are skipped.
 */
public class QuestionExtractor {

    private static final int MIN_TEXT_LENGTH = 15;

    // Everything from the first of these onwards is not question text.
    private static final String[] END_MARKERS = {
            "OMR ANSWER SHEET", "Universal_QueId"
    };

    // Question number at line start: "12.", "12.)", "Q12."
    private static final Pattern QUESTION_START = Pattern.compile(
            "^\\s*(?:Q\\.?\\s*)?(\\d{1,3})\\s*[.):]\\)?\\s*(.*)$");

    // Header lines: "Each carries 4 Marks"
    private static final Pattern SECTION_MARKS = Pattern.compile(
            "Each carries\\s+(\\d+)\\s+Marks?", Pattern.CASE_INSENSITIVE);

    // Lines that are page furniture, not question text.
    private static final Pattern NOISE_LINE = Pattern.compile(
            "(?i)^\\s*(welcome to future.*|wish you.*|rising tutor.*|syntax error.*|//x|•"
                    + "|section \\[.*"
                    + "|chapters\\s*:.*|total marks.*|jee neet.*"
                    + "|choose correct answer.*|write the answer of the following.*"
                    + "|\\[\\d+\\])\\s*$"
                    + "|^\\s*[A-Z]{1,3}(\\s+[A-Z]{1,3}){0,3}\\s*$");  // watermark letters

    // Marks pattern: [2 marks], [2], (2 marks), (2M)
    private static final Pattern MARKS_PATTERN = Pattern.compile(
            "[\\[(]\\s*(\\d+)\\s*(?:marks?|M)?\\s*[\\])]", Pattern.CASE_INSENSITIVE);

    // MCQ options on their own lines: A) or (A) or a.
    private static final Pattern OPTION_PATTERN = Pattern.compile(
            "(?m)^\\s*[\\(]?([A-Da-d])[.)\\)]\\s*(.+)$");

    private final MathDetector mathDetector;
    private int skipped;

    public QuestionExtractor() {
        this.mathDetector = new MathDetector();
    }

    /** How many question-like blocks the last extract() threw away as unusable. */
    public int getSkipped() { return skipped; }

    /**
     * Extract questions from raw text of one page or full document.
     */
    public List<Question> extract(String rawText, String sourceFile, int startPage) {
        skipped = 0;
        List<Question> questions = new ArrayList<>();

        for (Block block : splitIntoBlocks(cutAtEnd(rawText))) {
            Question q = parseBlock(block);
            if (q != null && q.isValid()) {
                q.setSourceFile(sourceFile);
                q.setSourcePage(startPage);
                q.setHasMath(mathDetector.containsMath(block.text));
                questions.add(q);
            } else {
                skipped++;
            }
        }
        return questions;
    }

    private String cutAtEnd(String text) {
        int end = text.length();
        for (String marker : END_MARKERS) {
            int i = text.indexOf(marker);
            if (i >= 0 && i < end) end = i;
        }
        // back up to the start of that line so a half header does not stay behind
        if (end < text.length()) end = text.lastIndexOf('\n', end) + 1;
        return text.substring(0, end);
    }

    /** One numbered question: its raw text and the marks its section gives. */
    private static class Block {
        final StringBuilder sb = new StringBuilder();
        String text;
        int sectionMarks;
    }

    /**
     * Split by counting: a line starting "N." only opens a question when N is the
     * next number expected. A fresh "1." after the first question opens a new section.
     */
    private List<Block> splitIntoBlocks(String text) {
        List<Block> blocks = new ArrayList<>();
        Block current = null;
        int expected = 1;
        int sectionMarks = 0;

        for (String line : text.split("\\R")) {
            Matcher marks = SECTION_MARKS.matcher(line);
            if (marks.find()) sectionMarks = Integer.parseInt(marks.group(1));

            Matcher m = QUESTION_START.matcher(line);
            if (m.matches()) {
                int n = Integer.parseInt(m.group(1));
                boolean next = (n == expected);
                boolean newSection = (n == 1 && expected > 2);
                if (next || newSection) {
                    current = new Block();
                    current.sectionMarks = sectionMarks;
                    blocks.add(current);
                    expected = n + 1;
                    line = m.group(2);
                }
            }
            if (current != null && !NOISE_LINE.matcher(line).matches()) {
                current.sb.append(line).append('\n');
            }
        }
        for (Block b : blocks) b.text = b.sb.toString().strip();
        return blocks;
    }

    /**
     * Real question text has several real words, or is a short direct
     * question ("What is 15% of 200?"). Rules out figure leftovers
     * like "5 5 Nm 2 Nm 2".
     */
    private static boolean looksLikeText(String s) {
        if (s.length() < MIN_TEXT_LENGTH) return false;
        Matcher w = Pattern.compile("\\p{L}{3,}").matcher(s);
        int words = 0;
        while (w.find()) words++;
        return words >= 4 || s.endsWith("?");
    }

    private Question parseBlock(Block block) {
        int marks = extractMarks(block.text);
        if (marks == 0) marks = block.sectionMarks;
        String cleanText = MARKS_PATTERN.matcher(block.text).replaceAll("").strip();

        MCQ mcq = parseMCQ(cleanText, marks);
        if (mcq != null) {
            // An option that came out empty means a formula or figure was lost
            boolean allFilled = mcq.getOptions().stream().noneMatch(String::isBlank);
            return allFilled && looksLikeText(mcq.getText()) ? mcq : null;
        }

        if (!looksLikeText(cleanText)) return null;
        return QuestionFactory.create(QuestionFactory.guessType(cleanText), cleanText, marks);
    }

    /**
     * Find (A) (B) (C) (D) in order, even when several sit on one line.
     * Falls back to option-per-line style "A) ..." for simple papers.
     * Returns null when fewer than two options are found.
     */
    private MCQ parseMCQ(String text, int marks) {
        int[] starts = new int[4];
        int[] ends = new int[4];
        int found = 0;
        int from = 0;
        for (char label = 'A'; label <= 'D'; label++) {
            int at = text.indexOf("(" + label + ")", from);
            if (at < 0) break;
            starts[found] = at;
            ends[found] = at + 3;
            from = ends[found];
            found++;
        }

        if (found >= 2 && starts[0] > 0) {
            MCQ mcq = new MCQ(squash(text.substring(0, starts[0])), marks > 0 ? marks : 1);
            for (int i = 0; i < found; i++) {
                int stop = (i + 1 < found) ? starts[i + 1] : text.length();
                String piece = text.substring(ends[i], stop);
                // Last option: stop at the first line break, the rest is figure junk
                if (i == found - 1) piece = piece.split("\\R", 2)[0];
                mcq.addOption(squash(piece));
            }
            return mcq;
        }

        List<String> options = new ArrayList<>();
        Matcher opt = OPTION_PATTERN.matcher(text);
        int firstStart = -1;
        while (opt.find()) {
            if (firstStart < 0) firstStart = opt.start();
            options.add(opt.group(2).strip());
        }
        if (options.size() >= 2 && firstStart > 0) {
            MCQ mcq = new MCQ(squash(text.substring(0, firstStart)), marks > 0 ? marks : 1);
            for (String o : options) mcq.addOption(o);
            return mcq;
        }
        return null;
    }

    private static String squash(String s) {
        return s.replaceAll("\\s+", " ").strip();
    }

    /**
     * Extract marks from text. Returns 0 if not found.
     */
    private int extractMarks(String text) {
        Matcher m = MARKS_PATTERN.matcher(text);
        if (m.find()) {
            try {
                return Integer.parseInt(m.group(1));
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }
}
