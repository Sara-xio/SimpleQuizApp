package com.example.simplequizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simplequizapp.adapter.ReviewAdapter;
import com.example.simplequizapp.data.BuiltInQuestions;
import com.example.simplequizapp.data.QuizEvaluator;
import com.example.simplequizapp.data.QuizSessionHolder;
import com.example.simplequizapp.model.QuizResult;
import com.example.simplequizapp.model.TopicPerformance;

import java.util.List;

/**
 * Displays the Result Dashboard, Detailed Performance Analysis,
 * and Question-wise Answer Review.
 */
public class ResultActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "extra_category";
    public static final String EXTRA_FROM_HISTORY = "extra_from_history";

    private ScrollView resultScrollView;
    private TextView tvReviewSectionHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_result);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        QuizResult result = QuizSessionHolder.getCurrentResult();
        if (result == null) {
            Toast.makeText(this, "No quiz result found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        resultScrollView = findViewById(R.id.resultScrollView);
        tvReviewSectionHeader = findViewById(R.id.tvReviewSectionHeader);

        populateDashboard(result);
        populatePerformanceAnalysis(result);
        setupButtons(result);
    }

    private void populateDashboard(QuizResult result) {
        TextView tvCategory = findViewById(R.id.tvResultCategory);
        ProgressBar circularScore = findViewById(R.id.circularScoreProgress);
        TextView tvScorePercent = findViewById(R.id.tvScorePercent);
        TextView tvFinalFraction = findViewById(R.id.tvFinalScoreFraction);
        TextView tvPerformanceMsg = findViewById(R.id.tvPerformanceMessage);
        TextView tvCorrectCount = findViewById(R.id.tvCorrectCount);
        TextView tvIncorrectCount = findViewById(R.id.tvIncorrectCount);
        TextView tvUnansweredCount = findViewById(R.id.tvUnansweredCount);
        TextView tvTotalQuestions = findViewById(R.id.tvTotalQuestions);
        TextView tvAccuracyValue = findViewById(R.id.tvAccuracyValue);
        TextView tvTimeTaken = findViewById(R.id.tvTimeTakenValue);

        tvCategory.setText(result.getCategoryLabel());
        int score = result.getScorePercentage();
        circularScore.setProgress(score);
        tvScorePercent.setText(score + "%");
        tvFinalFraction.setText(result.getCorrectCount() + " / " + result.getTotalQuestions());

        String message = QuizEvaluator.getPerformanceMessage(score);
        tvPerformanceMsg.setText(message);
        if (score >= 75) {
            tvPerformanceMsg.setTextColor(ContextCompat.getColor(this, R.color.qm_correct_text));
        } else if (score >= 50) {
            tvPerformanceMsg.setTextColor(ContextCompat.getColor(this, R.color.qm_warning_text));
        } else {
            tvPerformanceMsg.setTextColor(ContextCompat.getColor(this, R.color.qm_incorrect_text));
        }

        tvCorrectCount.setText(String.valueOf(result.getCorrectCount()));
        tvIncorrectCount.setText(String.valueOf(result.getIncorrectCount()));
        tvUnansweredCount.setText(String.valueOf(result.getUnansweredCount()));
        tvTotalQuestions.setText(String.valueOf(result.getTotalQuestions()));
        tvAccuracyValue.setText(score + "%");
        tvTimeTaken.setText(QuizEvaluator.formatDuration(result.getTimeTakenSeconds()));
    }

    private void populatePerformanceAnalysis(QuizResult result) {
        TextView tvComparison = findViewById(R.id.tvComparisonSummary);
        View barCorrect = findViewById(R.id.barCorrect);
        View barIncorrect = findViewById(R.id.barIncorrect);
        View barUnanswered = findViewById(R.id.barUnanswered);
        TextView tvTimeSummary = findViewById(R.id.tvAnalysisTimeSummary);
        LinearLayout containerWell = findViewById(R.id.containerTopicsWell);
        LinearLayout containerImprove = findViewById(R.id.containerTopicsImprove);
        RecyclerView rvReview = findViewById(R.id.rvQuestionReview);

        tvComparison.setText("Correct vs Incorrect: "
                + result.getCorrectCount() + " Correct • "
                + result.getIncorrectCount() + " Incorrect • "
                + result.getUnansweredCount() + " Unanswered");

        setWeight(barCorrect, result.getCorrectCount());
        setWeight(barIncorrect, result.getIncorrectCount());
        setWeight(barUnanswered, result.getUnansweredCount());

        int total = Math.max(1, result.getTotalQuestions());
        long avgSeconds = result.getTimeTakenSeconds() / total;
        tvTimeSummary.setText("Total time spent: "
                + QuizEvaluator.formatDuration(result.getTimeTakenSeconds())
                + " (avg " + avgSeconds + "s per question)");

        // Topic breakdown
        List<TopicPerformance> breakdown = QuizEvaluator.calculateTopicBreakdown(result.getReviews());
        containerWell.removeAllViews();
        containerImprove.removeAllViews();

        int wellCount = 0;
        int improveCount = 0;
        for (TopicPerformance topic : breakdown) {
            int accuracy = topic.getAccuracyPercentage();
            TextView row = new TextView(this);
            row.setText("• " + topic.getCategory() + ": "
                    + topic.getCorrectAnswers() + "/" + topic.getTotalQuestions()
                    + " (" + accuracy + "%)");
            row.setTextSize(13f);
            row.setPadding(0, 4, 0, 4);

            if (accuracy >= 70) {
                row.setTextColor(ContextCompat.getColor(this, R.color.qm_correct_text));
                containerWell.addView(row);
                wellCount++;
            } else {
                row.setTextColor(ContextCompat.getColor(this, R.color.qm_incorrect_text));
                containerImprove.addView(row);
                improveCount++;
            }
        }

        if (wellCount == 0) {
            addFallbackTopicNote(containerWell, "No topics reached 70% yet. Keep practising!");
        }
        if (improveCount == 0) {
            addFallbackTopicNote(containerImprove, "Great job! You scored 70%+ in every topic.");
        }

        rvReview.setLayoutManager(new LinearLayoutManager(this));
        rvReview.setAdapter(new ReviewAdapter(result.getReviews()));
    }

    private void setWeight(View view, float weight) {
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
        params.weight = weight;
        view.setLayoutParams(params);
    }

    private void addFallbackTopicNote(LinearLayout container, String text) {
        TextView note = new TextView(this);
        note.setText(text);
        note.setTextSize(13f);
        note.setTextColor(ContextCompat.getColor(this, R.color.qm_text_secondary));
        container.addView(note);
    }

    private void setupButtons(QuizResult result) {
        Button btnRetake = findViewById(R.id.btnRetakeQuiz);
        Button btnReview = findViewById(R.id.btnReviewAnswers);
        Button btnBackHome = findViewById(R.id.btnBackHome);

        String category = getIntent().getStringExtra(EXTRA_CATEGORY);
        if (category == null || category.isEmpty()) {
            category = result.getCategoryLabel();
        }
        if (category == null || category.isEmpty()) {
            category = BuiltInQuestions.CATEGORY_ALL;
        }
        final String targetCategory = category;

        btnRetake.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra(QuizActivity.EXTRA_CATEGORY, targetCategory);
            startActivity(intent);
            finish();
        });

        btnReview.setOnClickListener(v ->
                resultScrollView.post(() ->
                        resultScrollView.smoothScrollTo(0, tvReviewSectionHeader.getTop())));

        btnBackHome.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }
}
