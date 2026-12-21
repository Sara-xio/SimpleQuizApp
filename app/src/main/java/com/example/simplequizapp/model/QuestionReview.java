package com.example.simplequizapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds the user's answer and evaluation details for a single question.
 */
public class QuestionReview {
    private final String questionText;
    private final List<String> options;
    private final int selectedOptionIndex;
    private final int correctOptionIndex;
    private final String explanation;
    private final String category;

    public QuestionReview(String questionText,
                          List<String> options,
                          int selectedOptionIndex,
                          int correctOptionIndex,
                          String explanation,
                          String category) {
        this.questionText = questionText;
        this.options = options != null ? new ArrayList<>(options) : new ArrayList<>();
        this.selectedOptionIndex = selectedOptionIndex;
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = explanation;
        this.category = category;
    }

    public String getQuestionText() {
        return questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getSelectedOptionIndex() {
        return selectedOptionIndex;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public String getCategory() {
        return category;
    }

    public boolean isUnanswered() {
        return selectedOptionIndex < 0 || selectedOptionIndex >= options.size();
    }

    public boolean isCorrect() {
        return !isUnanswered() && selectedOptionIndex == correctOptionIndex;
    }

    public String getSelectedAnswerText() {
        if (isUnanswered()) {
            return "Unanswered";
        }
        return options.get(selectedOptionIndex);
    }

    public String getCorrectAnswerText() {
        if (correctOptionIndex >= 0 && correctOptionIndex < options.size()) {
            return options.get(correctOptionIndex);
        }
        return "";
    }
}
