package com.papersetter.bank;

import com.papersetter.model.Question;

/**
 * Observer pattern: gets notified when QuestionBank changes.
 * CLI can implement this to show live updates.
 */
public interface BankObserver {

    void onQuestionAdded(Question question);

    void onQuestionRemoved(int questionId);

    void onBankCleared();

    void onImportComplete(int count, String sourceFile);
}
