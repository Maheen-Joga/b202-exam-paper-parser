package com.papersetter.cli;

import com.papersetter.bank.QuestionBank;

/**
 * Entry point. Sets up the bank and launches the console UI.
 */
public class Main {

    private static final String STORE_FILE = "questionbank.dat";

    public static void main(String[] args) {
        // Allow custom store path via argument
        String storePath = args.length > 0 ? args[0] : STORE_FILE;

        QuestionBank bank = new QuestionBank(storePath);
        ConsoleUI ui = new ConsoleUI(bank);
        ui.run();
    }
}
