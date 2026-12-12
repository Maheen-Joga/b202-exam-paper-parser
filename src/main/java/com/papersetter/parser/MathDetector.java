package com.papersetter.parser;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Detects mathematical notation and LaTeX/KaTeX formulas in text.
 * Flags questions that contain math so they can be handled specially.
 */
public class MathDetector {

    // LaTeX inline: $...$  or \(...\)
    private static final Pattern LATEX_INLINE = Pattern.compile(
            "\\$[^$]+\\$|\\\\\\([^)]+\\\\\\)");

    // LaTeX display: $$...$$ or \[...\]
    private static final Pattern LATEX_DISPLAY = Pattern.compile(
            "\\$\\$[^$]+\\$\\$|\\\\\\[[^]]+\\\\]");

    // Common math symbols in plain text
    private static final Pattern MATH_SYMBOLS = Pattern.compile(
            "[±√∑∫∏∞≠≤≥≈∝∂∇∆πθαβγδεφλμσω]");

    // Superscripts/subscripts patterns like x^2, a_n
    private static final Pattern SUPER_SUB = Pattern.compile(
            "\\w+[\\^_]\\{?\\w+\\}?");

    // Fraction patterns like \frac{}{} or a/b in math context
    private static final Pattern FRACTION = Pattern.compile(
            "\\\\frac\\{[^}]*\\}\\{[^}]*\\}");

    /**
     * Check if text contains any math notation.
     */
    public boolean containsMath(String text) {
        if (text == null || text.isBlank()) return false;

        return LATEX_INLINE.matcher(text).find()
                || LATEX_DISPLAY.matcher(text).find()
                || MATH_SYMBOLS.matcher(text).find()
                || SUPER_SUB.matcher(text).find()
                || FRACTION.matcher(text).find();
    }

    /**
     * Extract all math expressions found in text.
     * Returns the raw matched strings.
     */
    public List<String> extractFormulas(String text) {
        List<String> formulas = new ArrayList<>();
        if (text == null || text.isBlank()) return formulas;

        addMatches(LATEX_DISPLAY, text, formulas);
        addMatches(LATEX_INLINE, text, formulas);
        addMatches(FRACTION, text, formulas);
        addMatches(SUPER_SUB, text, formulas);

        return formulas;
    }

    private void addMatches(Pattern pattern, String text, List<String> results) {
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            results.add(matcher.group());
        }
    }
}
