package com.papersetter.bank;

import com.papersetter.model.*;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * QuestionBank: stores and retrieves questions using file-based persistence.
 * Questions saved as a simple delimited text file.
 * Implements Observer pattern to notify listeners of changes.
 */
public class QuestionBank {

    private final String storePath;
    private final List<Question> questions;
    private final List<BankObserver> observers;
    private int nextId;

    private static final String FIELD_SEP = "|||";
    private static final String OPTION_SEP = "~~~";

    public QuestionBank(String storePath) {
        this.storePath = storePath;
        this.questions = new ArrayList<>();
        this.observers = new ArrayList<>();
        this.nextId = 1;
        load();
    }

    // --- Observer pattern ---

    public void addObserver(BankObserver observer) {
        observers.add(observer);
    }

    public void removeObserver(BankObserver observer) {
        observers.remove(observer);
    }

    private void notifyAdded(Question q) {
        for (BankObserver o : observers) o.onQuestionAdded(q);
    }

    private void notifyRemoved(int id) {
        for (BankObserver o : observers) o.onQuestionRemoved(id);
    }

    private void notifyCleared() {
        for (BankObserver o : observers) o.onBankCleared();
    }

    private void notifyImportDone(int count, String source) {
        for (BankObserver o : observers) o.onImportComplete(count, source);
    }

    // --- CRUD operations ---

    /**
     * Add a question to the bank. Returns its new ID.
     */
    public int addQuestion(Question q) {
        q.setId(nextId++);
        questions.add(q);
        save();
        notifyAdded(q);
        return q.getId();
    }

    /**
     * Bulk add questions from an import.
     */
    public int addAll(List<Question> newQuestions, String sourceFile) {
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (Question existing : questions) seen.add(duplicateKey(existing));

        int count = 0;
        for (Question q : newQuestions) {
            if (!seen.add(duplicateKey(q))) continue; // same question already in bank
            q.setId(nextId++);
            questions.add(q);
            count++;
        }
        save();
        notifyImportDone(count, sourceFile);
        return count;
    }

    /**
     * Same text and same options (ignoring case, spaces, punctuation) = same question.
     */
    private static String duplicateKey(Question q) {
        StringBuilder key = new StringBuilder(q.getText());
        if (q instanceof MCQ) {
            for (String opt : ((MCQ) q).getOptions()) key.append('|').append(opt);
        }
        return key.toString().toLowerCase().replaceAll("[^\\p{L}\\p{N}]", "");
    }

    /**
     * Get all questions in the bank.
     */
    public List<Question> getAll() {
        return new ArrayList<>(questions);
    }

    /**
     * Get a question by ID.
     */
    public Question getById(int id) {
        return questions.stream()
                .filter(q -> q.getId() == id)
                .findFirst()
                .orElse(null);
    }

    /**
     * Filter questions by chapter.
     */
    public List<Question> getByChapter(String chapter) {
        return questions.stream()
                .filter(q -> chapter.equals(q.getChapter()))
                .collect(Collectors.toList());
    }

    /**
     * Filter questions by type.
     */
    public List<Question> getByType(QuestionType type) {
        return questions.stream()
                .filter(q -> q.getType() == type)
                .collect(Collectors.toList());
    }

    /**
     * Filter questions by difficulty.
     */
    public List<Question> getByDifficulty(Difficulty difficulty) {
        return questions.stream()
                .filter(q -> q.getDifficulty() == difficulty)
                .collect(Collectors.toList());
    }

    /**
     * Filter by marks range.
     */
    public List<Question> getByMarksRange(int min, int max) {
        return questions.stream()
                .filter(q -> q.getMarks() >= min && q.getMarks() <= max)
                .collect(Collectors.toList());
    }

    /**
     * Search questions by text content.
     */
    public List<Question> search(String keyword) {
        String lower = keyword.toLowerCase();
        return questions.stream()
                .filter(q -> q.getText().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /**
     * Remove a question by ID.
     */
    public boolean remove(int id) {
        boolean removed = questions.removeIf(q -> q.getId() == id);
        if (removed) {
            save();
            notifyRemoved(id);
        }
        return removed;
    }

    /**
     * Get total count of questions.
     */
    public int count() {
        return questions.size();
    }

    /**
     * Get count by type.
     */
    public int countByType(QuestionType type) {
        return (int) questions.stream()
                .filter(q -> q.getType() == type)
                .count();
    }

    /**
     * Clear all questions.
     */
    public void clearAll() {
        questions.clear();
        nextId = 1;
        save();
        notifyCleared();
    }

    /**
     * Get distinct chapters in the bank.
     */
    public List<String> getChapters() {
        return questions.stream()
                .map(Question::getChapter)
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    // --- File persistence ---

    /**
     * Save all questions to file.
     * Format: one line per question, fields separated by |||
     */
    private void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(storePath))) {
            for (Question q : questions) {
                pw.println(serialise(q));
            }
        } catch (IOException e) {
            System.err.println("Warning: could not save bank: " + e.getMessage());
        }
    }

    /**
     * Load questions from file.
     */
    private void load() {
        File file = new File(storePath);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                Question q = deserialise(line);
                if (q != null) {
                    questions.add(q);
                    if (q.getId() >= nextId) {
                        nextId = q.getId() + 1;
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Warning: could not load bank: " + e.getMessage());
        }
    }

    /**
     * Serialise a question to one line.
     * Fields: id|type|text|subject|chapter|topic|marks|difficulty|answer|hasMath|options|sourceFile|sourcePage
     */
    private String serialise(Question q) {
        StringBuilder sb = new StringBuilder();
        sb.append(q.getId()).append(FIELD_SEP);
        sb.append(q.getType().name()).append(FIELD_SEP);
        sb.append(escape(q.getText())).append(FIELD_SEP);
        sb.append(safe(q.getSubject())).append(FIELD_SEP);
        sb.append(safe(q.getChapter())).append(FIELD_SEP);
        sb.append(safe(q.getTopic())).append(FIELD_SEP);
        sb.append(q.getMarks()).append(FIELD_SEP);
        sb.append(q.getDifficulty().name()).append(FIELD_SEP);
        sb.append(safe(q.getAnswer())).append(FIELD_SEP);
        sb.append(q.hasMath() ? "1" : "0").append(FIELD_SEP);

        // Options for MCQ
        if (q instanceof MCQ) {
            List<String> opts = new ArrayList<>();
            for (String opt : ((MCQ) q).getOptions()) opts.add(escape(opt));
            sb.append(String.join(OPTION_SEP, opts));
        }
        sb.append(FIELD_SEP);

        sb.append(safe(q.getSourceFile())).append(FIELD_SEP);
        sb.append(q.getSourcePage());

        return sb.toString();
    }

    /**
     * Deserialise a line back into a Question.
     */
    private Question deserialise(String line) {
        // Split using literal string, not regex
        String[] parts = splitFields(line);
        if (parts.length < 13) return null;

        try {
            int id = Integer.parseInt(parts[0]);
            QuestionType type = QuestionType.valueOf(parts[1]);
            String text = unescape(parts[2]);
            String subject = unSafe(parts[3]);
            String chapter = unSafe(parts[4]);
            String topic = unSafe(parts[5]);
            int marks = Integer.parseInt(parts[6]);
            Difficulty diff = Difficulty.valueOf(parts[7]);
            String answer = unSafe(parts[8]);
            boolean hasMath = "1".equals(parts[9]);
            String optionsStr = parts[10];
            String sourceFile = unSafe(parts[11]);
            int sourcePage = Integer.parseInt(parts[12]);

            Question q;
            if (type == QuestionType.MCQ) {
                MCQ mcq = new MCQ(text, marks);
                if (!optionsStr.isEmpty()) {
                    for (String opt : optionsStr.split(java.util.regex.Pattern.quote(OPTION_SEP))) {
                        mcq.addOption(unescape(opt));
                    }
                }
                q = mcq;
            } else {
                q = QuestionFactory.create(type, text, marks);
            }

            q.setId(id);
            q.setSubject(subject);
            q.setChapter(chapter);
            q.setTopic(topic);
            q.setDifficulty(diff);
            q.setAnswer(answer);
            q.setHasMath(hasMath);
            q.setSourceFile(sourceFile);
            q.setSourcePage(sourcePage);

            return q;

        } catch (Exception e) {
            System.err.println("Warning: could not parse question line: " + e.getMessage());
            return null;
        }
    }

    /**
     * Split by ||| without regex issues.
     */
    private String[] splitFields(String line) {
        List<String> parts = new ArrayList<>();
        int start = 0;
        int idx;
        while ((idx = line.indexOf(FIELD_SEP, start)) >= 0) {
            parts.add(line.substring(start, idx));
            start = idx + FIELD_SEP.length();
        }
        parts.add(line.substring(start));
        return parts.toArray(new String[0]);
    }

    // Escape newlines and keep the field/option separators out of stored text
    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "")
                .replace(FIELD_SEP, "| | |").replace(OPTION_SEP, "~ ~ ~");
    }

    // One left-to-right pass, so a stored "\\nabla" reads back as \nabla, not a line break
    private String unescape(String s) {
        if (s == null || s.isEmpty()) return s;
        StringBuilder out = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char next = s.charAt(i + 1);
                if (next == 'n') { out.append('\n'); i++; continue; }
                if (next == '\\') { out.append('\\'); i++; continue; }
            }
            out.append(c);
        }
        return out.toString();
    }

    private String safe(String s) { return s == null ? "" : escape(s); }
    private String unSafe(String s) { return (s == null || s.isEmpty()) ? null : unescape(s); }
}
