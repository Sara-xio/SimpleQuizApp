package com.example.simplequizapp.model;

/**
 * Summarizes accuracy for a single quiz category.
 */
public class TopicPerformance {
    private final String category;
    private final int totalQuestions;
    private final int correctAnswers;

    public TopicPerformance(String category, int totalQuestions, int correctAnswers) {
        this.category = category;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
    }

    public String getCategory() {
        return category;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getAccuracyPercentage() {
        if (totalQuestions <= 0) {
            return 0;
        }
        return Math.round((correctAnswers * 100f) / totalQuestions);
    }
}
