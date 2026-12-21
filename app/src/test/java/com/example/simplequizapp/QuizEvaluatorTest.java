package com.example.simplequizapp;

import com.example.simplequizapp.data.BuiltInQuestions;
import com.example.simplequizapp.data.QuizEvaluator;
import com.example.simplequizapp.model.Question;
import com.example.simplequizapp.model.QuizResult;
import com.example.simplequizapp.model.TopicPerformance;

import org.junit.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests verifying built-in questions, scoring logic, and topic analysis.
 */
public class QuizEvaluatorTest {

    @Test
    public void builtInQuestions_hasAtLeast20AndCoversAll7Categories() {
        List<Question> all = BuiltInQuestions.getAll();
        assertTrue("Expected at least 20 built-in questions", all.size() >= 20);

        Set<String> categories = new HashSet<>();
        for (Question q : all) {
            categories.add(q.getCategory());
            assertEquals(4, q.getOptions().size());
            assertTrue(q.getCorrectOptionIndex() >= 0 && q.getCorrectOptionIndex() < 4);
        }

        for (String expected : BuiltInQuestions.CATEGORIES) {
            assertTrue("Missing category: " + expected, categories.contains(expected));
        }
    }

    @Test
    public void evaluate_countsCorrectIncorrectAndUnansweredProperly() {
        List<Question> sample = BuiltInQuestions.getAll().subList(0, 4);
        // 2 correct, 1 incorrect, 1 unanswered (-1)
        int[] selected = new int[]{
                sample.get(0).getCorrectOptionIndex(),
                sample.get(1).getCorrectOptionIndex(),
                (sample.get(2).getCorrectOptionIndex() + 1) % 4,
                -1
        };

        QuizResult result = QuizEvaluator.evaluate("Sample", sample, selected, 65);

        assertEquals(4, result.getTotalQuestions());
        assertEquals(2, result.getCorrectCount());
        assertEquals(1, result.getIncorrectCount());
        assertEquals(1, result.getUnansweredCount());
        assertEquals(50, result.getScorePercentage());
        assertEquals(65, result.getTimeTakenSeconds());
    }

    @Test
    public void performanceMessages_matchRequiredThresholds() {
        assertEquals("Excellent Performance!", QuizEvaluator.getPerformanceMessage(100));
        assertEquals("Excellent Performance!", QuizEvaluator.getPerformanceMessage(90));
        assertEquals("Very Good!", QuizEvaluator.getPerformanceMessage(89));
        assertEquals("Very Good!", QuizEvaluator.getPerformanceMessage(75));
        assertEquals("Good Effort! Keep Practising.", QuizEvaluator.getPerformanceMessage(74));
        assertEquals("Good Effort! Keep Practising.", QuizEvaluator.getPerformanceMessage(50));
        assertEquals("Keep Learning and Try Again.", QuizEvaluator.getPerformanceMessage(49));
        assertEquals("Keep Learning and Try Again.", QuizEvaluator.getPerformanceMessage(0));
    }

    @Test
    public void topicBreakdown_computesPerCategoryAccuracy() {
        List<Question> all = BuiltInQuestions.getAll();
        int[] selected = new int[all.size()];
        for (int i = 0; i < all.size(); i++) {
            // Answer General Knowledge correctly, everything else wrong
            if (BuiltInQuestions.CAT_GK.equals(all.get(i).getCategory())) {
                selected[i] = all.get(i).getCorrectOptionIndex();
            } else {
                selected[i] = (all.get(i).getCorrectOptionIndex() + 1) % 4;
            }
        }

        QuizResult result = QuizEvaluator.evaluate(BuiltInQuestions.CATEGORY_ALL, all, selected, 120);
        List<TopicPerformance> breakdown = QuizEvaluator.calculateTopicBreakdown(result.getReviews());

        assertEquals(BuiltInQuestions.CATEGORIES.length, breakdown.size());
        for (TopicPerformance tp : breakdown) {
            if (BuiltInQuestions.CAT_GK.equals(tp.getCategory())) {
                assertEquals(100, tp.getAccuracyPercentage());
            } else {
                assertEquals(0, tp.getAccuracyPercentage());
            }
        }
    }
}
