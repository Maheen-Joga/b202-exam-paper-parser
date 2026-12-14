package com.papersetter.cli;

import com.papersetter.bank.BankObserver;
import com.papersetter.bank.QuestionBank;
import com.papersetter.generator.PaperConfig;
import com.papersetter.generator.PaperGenerator;
import com.papersetter.model.*;
import com.papersetter.parser.PdfParser;
import com.papersetter.parser.QuestionExtractor;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Console-based UI for the Exam Paper Parser.
 * Main menu loop. Implements BankObserver for live feedback.
 */
public class ConsoleUI implements BankObserver {

    private final Scanner scanner;
    private final QuestionBank bank;
    private final PdfParser pdfParser;
    private final QuestionExtractor extractor;
    private final PaperGenerator generator;

    public ConsoleUI(QuestionBank bank) {
        this.scanner = new Scanner(System.in);
        this.bank = bank;
        this.pdfParser = new PdfParser();
        this.extractor = new QuestionExtractor();
        this.generator = new PaperGenerator(bank);

        // Register as observer
        bank.addObserver(this);
    }

    /**
     * Main menu loop.
     */
    public void run() {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Choose").strip();
            if (choice.isEmpty() && !scanner.hasNextLine()) break; // end of input

            switch (choice) {
                case "1": importPdf(); break;
                case "2": viewBank(); break;
                case "3": searchBank(); break;
                case "4": generatePaper(); break;
                case "5": bankStats(); break;
                case "6": browseByChapter(); break;
                case "7": removeQuestion(); break;
                case "0": running = false; break;
                default: System.out.println("  Bad choice. Try again.");
            }
        }

        System.out.println("\nBye.");
    }

    private void printBanner() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     EXAM PAPER PARSER & GENERATOR       ║");
        System.out.println("║     Question Bank Manager v1.0          ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println("  Bank has " + bank.count() + " questions.\n");
    }

    private void printMenu() {
        System.out.println("\n--- MENU ---");
        System.out.println("  1. Import PDF exam paper");
        System.out.println("  2. View all questions");
        System.out.println("  3. Search questions");
        System.out.println("  4. Generate new paper");
        System.out.println("  5. Bank statistics");
        System.out.println("  6. Browse by chapter");
        System.out.println("  7. Remove a question");
        System.out.println("  0. Exit");
    }

    // --- Menu actions ---

    private void importPdf() {
        String path = prompt("PDF file path");
        if (path.isBlank()) return;
        // Strip quotes user may paste from Finder
        path = path.replace("'", "").replace("\"", "").strip();

        String subject = prompt("Subject (or enter to skip)");
        String chapter = prompt("Chapter (or enter to skip)");

        try {
            System.out.println("  Reading PDF...");
            String text = pdfParser.extractText(path);
            System.out.println("  Got " + pdfParser.getLastPageCount()
                    + " pages, " + text.length() + " chars.");

            System.out.println("  Extracting questions...");
            List<Question> questions = extractor.extract(text, path, 1);

            // Set metadata on all
            for (Question q : questions) {
                if (!subject.isBlank()) q.setSubject(subject);
                if (!chapter.isBlank()) q.setChapter(chapter);
            }

            System.out.println("  Found " + questions.size() + " questions."
                    + (extractor.getSkipped() > 0
                        ? " Skipped " + extractor.getSkipped() + " unreadable (figures or broken text)."
                        : ""));

            if (!questions.isEmpty()) {
                String confirm = prompt("Add all to bank? (y/n)");
                if (confirm.equalsIgnoreCase("y")) {
                    int added = bank.addAll(questions, path);
                    int dupes = questions.size() - added;
                    if (dupes > 0) System.out.println("  Skipped " + dupes + " already in bank.");
                }
            }

        } catch (IOException e) {
            System.out.println("  Error: " + e.getMessage());
        }
    }

    private void viewBank() {
        List<Question> all = bank.getAll();
        if (all.isEmpty()) {
            System.out.println("  Bank is empty. Import a PDF first.");
            return;
        }

        System.out.println("\n  All questions (" + all.size() + "):");
        for (Question q : all) {
            System.out.println("  #" + q.getId() + " " + q.summary());
        }
    }

    private void searchBank() {
        String keyword = prompt("Search keyword");
        if (keyword.isBlank()) return;

        List<Question> results = bank.search(keyword);
        System.out.println("  Found " + results.size() + " matches:");
        for (Question q : results) {
            System.out.println("  #" + q.getId() + " " + q.summary());
        }
    }

    private void generatePaper() {
        System.out.println("\n  --- Paper Generator ---");

        PaperConfig config = new PaperConfig();

        String title = prompt("Paper title (or enter for default)");
        if (!title.isBlank()) config.title(title);

        String subject = prompt("Subject (or enter for any)");
        if (!subject.isBlank()) config.subject(subject);

        String marksStr = prompt("Total marks (default 100)");
        if (!marksStr.isBlank()) {
            try { config.totalMarks(Integer.parseInt(marksStr)); }
            catch (NumberFormatException e) { /* keep default */ }
        }

        String timeStr = prompt("Time in minutes (default 180)");
        if (!timeStr.isBlank()) {
            try { config.timeMinutes(Integer.parseInt(timeStr)); }
            catch (NumberFormatException e) { /* keep default */ }
        }

        // Chapter filter
        List<String> chapters = bank.getChapters();
        if (!chapters.isEmpty()) {
            System.out.println("  Available chapters: " + chapters);
            String ch = prompt("Filter by chapter (or enter for all)");
            if (!ch.isBlank()) config.addChapter(ch);
        }

        // Generate
        System.out.println("\n  Generating paper...");
        List<Question> paper = generator.generate(config);

        if (paper.isEmpty()) {
            System.out.println("  No questions match your criteria. Try broader filters.");
            return;
        }

        // Show the paper
        String output = generator.formatPaper(paper, config);
        System.out.println("\n" + output);

        // Save option
        String save = prompt("Save to file? (y/n)");
        if (save.equalsIgnoreCase("y")) {
            String filename = prompt("Filename (e.g. paper.txt)");
            if (!filename.isBlank()) {
                try {
                    java.io.FileWriter fw = new java.io.FileWriter(filename);
                    fw.write(output);
                    fw.close();
                    System.out.println("  Saved to " + filename);
                } catch (IOException e) {
                    System.out.println("  Error saving: " + e.getMessage());
                }
            }
        }
    }

    private void bankStats() {
        System.out.println("\n  --- Bank Statistics ---");
        System.out.println("  Total questions: " + bank.count());

        for (QuestionType type : QuestionType.values()) {
            int c = bank.countByType(type);
            if (c > 0) {
                System.out.println("  " + type.getDisplayName() + ": " + c);
            }
        }

        List<String> chapters = bank.getChapters();
        if (!chapters.isEmpty()) {
            System.out.println("  Chapters: " + chapters.size());
            for (String ch : chapters) {
                System.out.println("    - " + ch + " (" + bank.getByChapter(ch).size() + " questions)");
            }
        }
    }

    private void browseByChapter() {
        List<String> chapters = bank.getChapters();
        if (chapters.isEmpty()) {
            System.out.println("  No chapters yet. Import a PDF and set chapter metadata.");
            return;
        }

        System.out.println("  Chapters:");
        for (int i = 0; i < chapters.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + chapters.get(i));
        }

        String choice = prompt("Pick chapter number");
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < chapters.size()) {
                List<Question> qs = bank.getByChapter(chapters.get(idx));
                System.out.println("  " + qs.size() + " questions in '" + chapters.get(idx) + "':");
                for (Question q : qs) {
                    System.out.println("  #" + q.getId() + " " + q.summary());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("  Bad number.");
        }
    }

    private void removeQuestion() {
        String idStr = prompt("Question ID to remove");
        try {
            int id = Integer.parseInt(idStr);
            Question q = bank.getById(id);
            if (q == null) {
                System.out.println("  Not found.");
                return;
            }
            System.out.println("  " + q.summary());
            String confirm = prompt("Remove? (y/n)");
            if (confirm.equalsIgnoreCase("y")) {
                bank.remove(id);
                System.out.println("  Removed.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  Bad ID.");
        }
    }

    // --- Helper ---

    private String prompt(String label) {
        System.out.print("  " + label + ": ");
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }

    // --- Observer callbacks ---

    @Override
    public void onQuestionAdded(Question question) {
        // silent during bulk import
    }

    @Override
    public void onQuestionRemoved(int questionId) {
        System.out.println("  [Bank] Question #" + questionId + " removed.");
    }

    @Override
    public void onBankCleared() {
        System.out.println("  [Bank] All questions cleared.");
    }

    @Override
    public void onImportComplete(int count, String sourceFile) {
        System.out.println("  [Bank] Imported " + count + " questions from " + sourceFile);
    }
}
