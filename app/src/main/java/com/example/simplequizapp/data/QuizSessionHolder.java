package com.example.simplequizapp.data;

import com.example.simplequizapp.model.QuizResult;

/**
 * Holds the most recent or selected QuizResult in memory for ResultActivity.
 */
public final class QuizSessionHolder {

    private static QuizResult currentResult;

    private QuizSessionHolder() {
    }

    public static void setCurrentResult(QuizResult result) {
        currentResult = result;
    }

    public static QuizResult getCurrentResult() {
        return currentResult;
    }
}
