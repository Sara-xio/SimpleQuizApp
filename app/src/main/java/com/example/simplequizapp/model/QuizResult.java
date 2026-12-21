package com.example.simplequizapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the complete result of a finished quiz attempt.
 */
public class QuizResult {
    private String id;
    private long timestamp;
    private String categoryLabel;
    private int totalQuestions;
    private int correctCount;
    private int incorrectCount;
    private int unansweredCount;
    private int scorePercentage;
    private long timeTakenSeconds;
    private List<QuestionReview> reviews;

    public QuizResult(String id,
                      long timestamp,
                      String categoryLabel,
                      int totalQuestions,
                      int correctCount,
                      int incorrectCount,
                      int unansweredCount,
                      int scorePercentage,
                      long timeTakenSeconds,
                      List<QuestionReview> reviews) {
        this.id = id;
        this.timestamp = timestamp;
        this.categoryLabel = categoryLabel;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.incorrectCount = incorrectCount;
        this.unansweredCount = unansweredCount;
        this.scorePercentage = scorePercentage;
        this.timeTakenSeconds = timeTakenSeconds;
        this.reviews = reviews != null ? new ArrayList<>(reviews) : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getCategoryLabel() {
        return categoryLabel;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public int getIncorrectCount() {
        return incorrectCount;
    }

    public int getUnansweredCount() {
        return unansweredCount;
    }

    public int getScorePercentage() {
        return scorePercentage;
    }

    public long getTimeTakenSeconds() {
        return timeTakenSeconds;
    }

    public List<QuestionReview> getReviews() {
        return reviews;
    }
}
