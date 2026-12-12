package com.papersetter.parser;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.util.PDFTextStripper;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

/**
 * Extracts raw text from PDF files.
 *
 * Uses the poppler command-line tool pdftotext when available, because it
 * handles modern PDF features (cross-reference streams) that the bundled
 * PDFBox 1.8 library cannot. PDFBox is kept as a pure-Java fallback so the
 * application still works on machines without poppler.
 *
 * The parser reads each file exactly once; the page count of the last
 * extraction is cached and exposed via getLastPageCount().
 */
public class PdfParser {

    /** Located pdftotext command; null = not searched yet, "" = not installed. */
    private String pdftotextCmd;

    /** Page count of the most recent extractText() call. */
    private int lastPageCount;

    /**
     * Extract all text from a PDF file.
     *
     * @throws IOException if the file is missing or neither backend can read it
     */
    public String extractText(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) {
            throw new IOException("File not found: " + filePath);
        }

        if (locatePdftotext()) {
            String text = runPdftotext(filePath);
            if (!text.isBlank()) {
                System.out.println("  [pdftotext]");
                // pdftotext ends every page with a form feed character
                lastPageCount = countChar(text, '\f');
                return text;
            }
        }

        System.out.println("  [PDFBox fallback]");
        String text = extractWithPdfBox(filePath);
        if (text.isBlank()) {
            throw new IOException("Could not read this PDF. PDFBox 1.8 is too old for it. "
                    + "Install poppler (Mac: 'brew install poppler') so pdftotext is available.");
        }
        return text;
    }

    /** Page count of the most recent extraction (0 if nothing extracted yet). */
    public int getLastPageCount() {
        return lastPageCount;
    }

    /**
     * Find pdftotext once and cache the result. Checks common install
     * locations first because GUI-launched apps often have a minimal PATH.
     */
    private boolean locatePdftotext() {
        if (pdftotextCmd != null) {
            return !pdftotextCmd.isEmpty();
        }
        String[] dirs = {"/opt/homebrew/bin", "/usr/local/bin", "/opt/local/bin", "/usr/bin", ""};
        for (String dir : dirs) {
            String cmd = dir.isEmpty() ? "pdftotext" : dir + "/pdftotext";
            try {
                Process p = new ProcessBuilder(cmd, "-v")
                        .redirectErrorStream(true)
                        .start();
                p.getInputStream().readAllBytes();
                p.waitFor();
                pdftotextCmd = cmd;
                return true;
            } catch (Exception e) {
                // not here — try the next location
            }
        }
        pdftotextCmd = "";
        return false;
    }

    /** Run pdftotext and capture its output; warnings on stderr are discarded. */
    private String runPdftotext(String filePath) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(pdftotextCmd, "-layout", filePath, "-");
        pb.redirectError(ProcessBuilder.Redirect.DISCARD);
        Process proc = pb.start();

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(proc.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        }
        try {
            proc.waitFor();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return sb.toString();
    }

    /** Pure-Java extraction with PDFBox 1.8; works for simple, older PDFs. */
    private String extractWithPdfBox(String filePath) throws IOException {
        PDDocument doc = PDDocument.load(new File(filePath));
        try {
            lastPageCount = doc.getNumberOfPages();
            return new PDFTextStripper().getText(doc);
        } finally {
            doc.close();
        }
    }

    private static int countChar(String s, char c) {
        int n = 0;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) == c) n++;
        }
        return n;
    }
}
