package com.example.simplequizapp.data;

import com.example.simplequizapp.model.Question;
import com.example.simplequizapp.model.QuestionReview;
import com.example.simplequizapp.model.QuizResult;
import com.example.simplequizapp.model.TopicPerformance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Pure Java evaluator that scores a quiz attempt and computes topic-level analysis.
 */
public final class QuizEvaluator {

    private QuizEvaluator() {
        // Utility class
    }

    public static QuizResult evaluate(String categoryLabel,
                                      List<Question> questions,
                                      int[] selectedAnswers,
                                      long timeTakenSeconds) {
        int total = questions != null ? questions.size() : 0;
        int correct = 0;
        int incorrect = 0;
        int unanswered = 0;
        List<QuestionReview> reviews = new ArrayList<>();

        for (int i = 0; i < total; i++) {
            Question question = questions.get(i);
            int selected = (selectedAnswers != null && i < selectedAnswers.length)
                    ? selectedAnswers[i]
                    : -1;

            QuestionReview review = new QuestionReview(
                    question.getQuestionText(),
                    question.getOptions(),
                    selected,
                    question.getCorrectOptionIndex(),
                    question.getExplanation(),
                    question.getCategory()
            );
            reviews.add(review);

            if (review.isUnanswered()) {
                unanswered++;
            } else if (review.isCorrect()) {
                correct++;
            } else {
                incorrect++;
            }
        }

        int scorePercentage = total > 0 ? Math.round((correct * 100f) / total) : 0;

        return new QuizResult(
                UUID.randomUUID().toString(),
                System.currentTimeMillis(),
                categoryLabel,
                total,
                correct,
                incorrect,
                unanswered,
                scorePercentage,
                Math.max(0, timeTakenSeconds),
                reviews
        );
    }

    /**
     * Returns the performance message matching the score percentage tier.
     */
    public static String getPerformanceMessage(int scorePercentage) {
        if (scorePercentage >= 90) {
            return "Excellent Performance!";
        } else if (scorePercentage >= 75) {
            return "Very Good!";
        } else if (scorePercentage >= 50) {
            return "Good Effort! Keep Practising.";
        } else {
            return "Keep Learning and Try Again.";
        }
    }

    /**
     * Computes accuracy per topic/category from question reviews.
     */
    public static List<TopicPerformance> calculateTopicBreakdown(List<QuestionReview> reviews) {
        Map<String, int[]> countsByCategory = new LinkedHashMap<>();
        if (reviews != null) {
            for (QuestionReview review : reviews) {
                String cat = review.getCategory() != null && !review.getCategory().isEmpty()
                        ? review.getCategory()
                        : "General";
                int[] counts = countsByCategory.get(cat);
                if (counts == null) {
                    counts = new int[]{0, 0}; // [total, correct]
                    countsByCategory.put(cat, counts);
                }
                counts[0]++;
                if (review.isCorrect()) {
                    counts[1]++;
                }
            }
        }

        List<TopicPerformance> result = new ArrayList<>();
        for (Map.Entry<String, int[]> entry : countsByCategory.entrySet()) {
            result.add(new TopicPerformance(entry.getKey(), entry.getValue()[0], entry.getValue()[1]));
        }
        return result;
    }

    public static String formatDuration(long seconds) {
        long mins = seconds / 60;
        long secs = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", mins, secs);
    }
}
