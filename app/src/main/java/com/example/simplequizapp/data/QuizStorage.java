package com.example.simplequizapp.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.simplequizapp.model.Question;
import com.example.simplequizapp.model.QuestionReview;
import com.example.simplequizapp.model.QuizResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Persists custom questions and quiz history locally using SharedPreferences and JSON.
 */
public class QuizStorage {

    private static final String PREFS_NAME = "quiz_master_prefs";
    private static final String KEY_CUSTOM_QUESTIONS = "custom_questions_json";
    private static final String KEY_QUIZ_HISTORY = "quiz_history_json";

    private final SharedPreferences prefs;

    public QuizStorage(Context context) {
        this.prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // ==================== CUSTOM QUESTIONS ====================

    public List<Question> getCustomQuestions() {
        List<Question> list = new ArrayList<>();
        String raw = prefs.getString(KEY_CUSTOM_QUESTIONS, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                JSONArray optArray = obj.getJSONArray("options");
                List<String> options = new ArrayList<>();
                for (int j = 0; j < optArray.length(); j++) {
                    options.add(optArray.getString(j));
                }
                list.add(new Question(
                        obj.getString("id"),
                        obj.getString("questionText"),
                        options,
                        obj.getInt("correctOptionIndex"),
                        obj.optString("explanation", ""),
                        obj.optString("category", BuiltInQuestions.CAT_GK),
                        obj.optString("difficulty", "Easy"),
                        true
                ));
            }
        } catch (JSONException ignored) {
            // Return whatever parsed cleanly
        }
        return list;
    }

    public void saveCustomQuestion(Question question) {
        List<Question> existing = getCustomQuestions();
        boolean updated = false;
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getId().equals(question.getId())) {
                existing.set(i, question);
                updated = true;
                break;
            }
        }
        if (!updated) {
            existing.add(0, question);
        }
        persistCustomQuestions(existing);
    }

    public void deleteCustomQuestion(String questionId) {
        List<Question> existing = getCustomQuestions();
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getId().equals(questionId)) {
                existing.remove(i);
                break;
            }
        }
        persistCustomQuestions(existing);
    }

    private void persistCustomQuestions(List<Question> questions) {
        JSONArray array = new JSONArray();
        for (Question q : questions) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", q.getId());
                obj.put("questionText", q.getQuestionText());
                JSONArray opts = new JSONArray();
                for (String opt : q.getOptions()) {
                    opts.put(opt);
                }
                obj.put("options", opts);
                obj.put("correctOptionIndex", q.getCorrectOptionIndex());
                obj.put("explanation", q.getExplanation());
                obj.put("category", q.getCategory());
                obj.put("difficulty", q.getDifficulty());
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_CUSTOM_QUESTIONS, array.toString()).apply();
    }

    /**
     * Returns questions for the requested category (built-in + custom).
     */
    public List<Question> getQuestionsForCategory(String category) {
        List<Question> builtIn = BuiltInQuestions.getAll();
        List<Question> custom = getCustomQuestions();
        List<Question> result = new ArrayList<>();

        if (BuiltInQuestions.CATEGORY_ALL.equals(category)) {
            result.addAll(builtIn);
            result.addAll(custom);
            return result;
        }

        if (BuiltInQuestions.CATEGORY_CUSTOM.equals(category)) {
            result.addAll(custom);
            return result;
        }

        for (Question q : builtIn) {
            if (q.getCategory().equalsIgnoreCase(category)) {
                result.add(q);
            }
        }
        for (Question q : custom) {
            if (q.getCategory().equalsIgnoreCase(category)) {
                result.add(q);
            }
        }
        return result;
    }

    // ==================== QUIZ HISTORY ====================

    public void saveQuizResult(QuizResult result) {
        List<QuizResult> history = getQuizHistory();
        history.add(0, result);
        // Keep last 50 results to keep storage compact
        if (history.size() > 50) {
            history = history.subList(0, 50);
        }
        persistQuizHistory(history);
    }

    public List<QuizResult> getQuizHistory() {
        List<QuizResult> list = new ArrayList<>();
        String raw = prefs.getString(KEY_QUIZ_HISTORY, "[]");
        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                List<QuestionReview> reviews = new ArrayList<>();
                JSONArray reviewArr = obj.optJSONArray("reviews");
                if (reviewArr != null) {
                    for (int j = 0; j < reviewArr.length(); j++) {
                        JSONObject rObj = reviewArr.getJSONObject(j);
                        JSONArray optArr = rObj.getJSONArray("options");
                        List<String> opts = new ArrayList<>();
                        for (int k = 0; k < optArr.length(); k++) {
                            opts.add(optArr.getString(k));
                        }
                        reviews.add(new QuestionReview(
                                rObj.getString("questionText"),
                                opts,
                                rObj.getInt("selectedOptionIndex"),
                                rObj.getInt("correctOptionIndex"),
                                rObj.optString("explanation", ""),
                                rObj.optString("category", "")
                        ));
                    }
                }
                list.add(new QuizResult(
                        obj.getString("id"),
                        obj.getLong("timestamp"),
                        obj.optString("categoryLabel", BuiltInQuestions.CATEGORY_ALL),
                        obj.getInt("totalQuestions"),
                        obj.getInt("correctCount"),
                        obj.getInt("incorrectCount"),
                        obj.optInt("unansweredCount", 0),
                        obj.getInt("scorePercentage"),
                        obj.getLong("timeTakenSeconds"),
                        reviews
                ));
            }
        } catch (JSONException ignored) {
        }
        return list;
    }

    public void clearQuizHistory() {
        prefs.edit().remove(KEY_QUIZ_HISTORY).apply();
    }

    private void persistQuizHistory(List<QuizResult> history) {
        JSONArray array = new JSONArray();
        for (QuizResult r : history) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", r.getId());
                obj.put("timestamp", r.getTimestamp());
                obj.put("categoryLabel", r.getCategoryLabel());
                obj.put("totalQuestions", r.getTotalQuestions());
                obj.put("correctCount", r.getCorrectCount());
                obj.put("incorrectCount", r.getIncorrectCount());
                obj.put("unansweredCount", r.getUnansweredCount());
                obj.put("scorePercentage", r.getScorePercentage());
                obj.put("timeTakenSeconds", r.getTimeTakenSeconds());

                JSONArray reviewArr = new JSONArray();
                for (QuestionReview rev : r.getReviews()) {
                    JSONObject rObj = new JSONObject();
                    rObj.put("questionText", rev.getQuestionText());
                    JSONArray opts = new JSONArray();
                    for (String opt : rev.getOptions()) {
                        opts.put(opt);
                    }
                    rObj.put("options", opts);
                    rObj.put("selectedOptionIndex", rev.getSelectedOptionIndex());
                    rObj.put("correctOptionIndex", rev.getCorrectOptionIndex());
                    rObj.put("explanation", rev.getExplanation());
                    rObj.put("category", rev.getCategory());
                    reviewArr.put(rObj);
                }
                obj.put("reviews", reviewArr);
                array.put(obj);
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString(KEY_QUIZ_HISTORY, array.toString()).apply();
    }
}
