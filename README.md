# Exam Paper Parser & Generator

A console Java application that reads PDF exam papers, extracts the questions
into a persistent question bank, and generates new exam papers from that bank.

Built as the individual project for **B202 Advanced Programming**
(BSc Computer Science, Gisma University of Applied Sciences).

## What it does

1. **Import** — point the app at a PDF exam paper. It extracts the text,
   detects individual questions (MCQ, short answer, true/false, fill in the
   blank), reads their marks, and stores them in the question bank.
   Unreadable questions (lost figures/formulas) are counted and skipped,
   and questions already in the bank are not added twice.
2. **Manage** — view, search, browse by chapter, and remove questions.
   The bank persists between runs in a plain text file (`questionbank.dat`).
3. **Generate** — build a new paper with a target total of marks, optional
   chapter filter, and per-type limits. The paper is printed in sections
   (MCQ first, then short answer, ...) and can be saved to a text file.

## Requirements

- **Java 11 or newer** (JDK to compile, JRE to run)
- **poppler** (`pdftotext`) — strongly recommended. Modern PDFs use features
  the bundled PDFBox 1.8 fallback cannot parse.
  - macOS: `brew install poppler`
  - Debian/Ubuntu: `sudo apt install poppler-utils`
  - Windows: https://github.com/oschwartz10612/poppler-windows
- PDFBox 1.8.16 jars are included in `lib/` — no download needed.

## Build and run

```bash
./compile.sh          # compiles src/ into build/
./run.sh              # starts the app (run.bat on Windows)
```

Or with Maven: `mvn package`.

Try it with the included `sample_paper.pdf`:

```
Choose: 1
PDF file path: sample_paper.pdf
Subject: Science
Chapter: Demo
...
Found 8 questions.
Add all to bank? (y/n): y
```

## Architecture

```
com.papersetter
├── model       Question (abstract) ← MCQ, ShortAnswer, LongAnswer,
│               TrueFalse, FillBlank; QuestionType, Difficulty,
│               QuestionFactory
├── parser      PdfParser (PDF → text), QuestionExtractor (text →
│               Question objects), MathDetector
├── bank        QuestionBank (storage, search, persistence),
│               BankObserver (notification interface)
├── generator   PaperConfig (builder-style config), PaperGenerator
└── cli         Main (entry point), ConsoleUI (menu loop, implements
                BankObserver)
```

Data flows one way: `PdfParser → QuestionExtractor → QuestionBank →
PaperGenerator → console/file`. Each package has one job and the UI
talks to the rest only through public methods.

## OOP principles in the code

| Principle | Where |
|---|---|
| **Abstraction** | `Question` is abstract: `getType()`, `formatForPaper()`, `isValid()` are declared but not implemented there. |
| **Inheritance** | `MCQ`, `ShortAnswer`, `LongAnswer`, `TrueFalse`, `FillBlank` all extend `Question`. |
| **Polymorphism** | `PaperGenerator.formatPaper()` calls `formatForPaper()` on a `List<Question>` without knowing the concrete types — each subclass renders itself. |
| **Encapsulation** | All fields are private; `QuestionBank` hides its file format completely behind add/search/remove methods. |

### Design patterns

- **Factory** — `QuestionFactory.create()` builds the right subclass from a
  `QuestionType`; `guessType()` infers the type from raw text.
- **Observer** — `QuestionBank` notifies `BankObserver`s on add/remove/import;
  `ConsoleUI` subscribes and prints the events.
- **Builder-style configuration** — `PaperConfig` uses chainable setters
  (`config.title("...").totalMarks(100)`).
- **Template method** — `Question.formatHeader()` gives every subclass the
  same question header; subclasses add their own body.

## Design decisions

- **pdftotext first, PDFBox as fallback.** Real exam PDFs from modern
  generators use cross-reference streams that PDFBox 1.8 cannot read
  (it returns 0 pages). Poppler handles them. Keeping PDFBox means the
  app still works, on simple PDFs, with no external tool installed.
- **Counting-based question splitting.** A line starting with `12.` only
  starts question 12 if question 11 came before it. This stops numbers
  inside question text from being mistaken for new questions.
- **Skip rather than keep broken questions.** A question whose options or
  text were lost (figures, formula images) is skipped and counted. A smaller
  clean bank beats a bigger dirty one.
- **Plain-text persistence.** One line per question with `|||` field
  separators keeps the storage layer dependency-free and debuggable with
  any text editor. A database would be the natural next step (see below).

## Known limitations

- Questions whose formulas or figures are stored as images in the PDF cannot
  be recovered from text extraction; they are skipped and reported.
- Correct answers are not read from the paper's answer key, so generated
  papers have no marking key yet.
- Watermarked PDFs can leave stray characters inside the extracted question text.

## Future work

- Parse the answer-key section so MCQs store their correct option.
- Export generated papers as PDF.
- Swap file persistence for SQLite behind the same `QuestionBank` interface.

## Author

Maheen Joga — BSc Computer Science, Gisma University of Applied Sciences.
