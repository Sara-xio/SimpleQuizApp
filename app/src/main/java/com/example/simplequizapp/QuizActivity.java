package com.example.simplequizapp;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.simplequizapp.data.BuiltInQuestions;
import com.example.simplequizapp.data.QuizEvaluator;
import com.example.simplequizapp.data.QuizSessionHolder;
import com.example.simplequizapp.data.QuizStorage;
import com.example.simplequizapp.model.Question;
import com.example.simplequizapp.model.QuizResult;

import java.util.Arrays;
import java.util.List;

/**
 * Interactive Quiz Practice Screen supporting multiple questions, progress tracking,
 * Next/Previous navigation, single-submission lock per question, unanswered support,
 * and pre-submission review.
 */
public class QuizActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY = "extra_category";

    private QuizStorage storage;
    private String categoryName;
    private List<Question> questions;
    private int[] selectedAnswers;
    private boolean[] lockedQuestions;
    private int currentIndex = 0;

    private TextView tvQuizCategory;
    private TextView tvTimer;
    private TextView tvQuestionNumber;
    private TextView tvDifficultyBadge;
    private ProgressBar progressQuiz;
    private TextView tvQuestionTopic;
    private TextView tvQuestionText;
    private RadioGroup rgQuizOptions;
    private RadioButton[] optionButtons;
    private Button btnLockAnswer;
    private TextView tvQuestionFeedback;
    private Button btnPrevious;
    private Button btnNext;
    private Button btnReviewFinish;

    private final Handler timerHandler = new Handler(Looper.getMainLooper());
    private long elapsedSeconds = 0;
    private boolean isTimerRunning = false;

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (isTimerRunning) {
                elapsedSeconds++;
                tvTimer.setText(QuizEvaluator.formatDuration(elapsedSeconds));
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new QuizStorage(this);
        categoryName = getIntent().getStringExtra(EXTRA_CATEGORY);
        if (categoryName == null || categoryName.isEmpty()) {
            categoryName = BuiltInQuestions.CATEGORY_ALL;
        }

        questions = storage.getQuestionsForCategory(categoryName);
        if (questions.isEmpty()) {
            Toast.makeText(this, "No questions found for " + categoryName, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        selectedAnswers = new int[questions.size()];
        Arrays.fill(selectedAnswers, -1);
        lockedQuestions = new boolean[questions.size()];

        bindViews();
        setupListeners();
        displayCurrentQuestion();
        startTimer();
    }

    private void bindViews() {
        ImageButton btnBack = findViewById(R.id.btnBackQuiz);
        btnBack.setOnClickListener(v -> confirmExitQuiz());

        tvQuizCategory = findViewById(R.id.tvQuizCategory);
        tvTimer = findViewById(R.id.tvTimer);
        tvQuestionNumber = findViewById(R.id.tvQuestionNumber);
        tvDifficultyBadge = findViewById(R.id.tvDifficultyBadge);
        progressQuiz = findViewById(R.id.progressQuiz);
        tvQuestionTopic = findViewById(R.id.tvQuestionTopic);
        tvQuestionText = findViewById(R.id.tvQuestionText);
        rgQuizOptions = findViewById(R.id.rgQuizOptions);
        optionButtons = new RadioButton[]{
                findViewById(R.id.rbOption0),
                findViewById(R.id.rbOption1),
                findViewById(R.id.rbOption2),
                findViewById(R.id.rbOption3)
        };
        btnLockAnswer = findViewById(R.id.btnLockAnswer);
        tvQuestionFeedback = findViewById(R.id.tvQuestionFeedback);
        btnPrevious = findViewById(R.id.btnPrevious);
        btnNext = findViewById(R.id.btnNext);
        btnReviewFinish = findViewById(R.id.btnReviewFinish);

        tvQuizCategory.setText(categoryName);
        tvTimer.setText(QuizEvaluator.formatDuration(0));
    }

    private void setupListeners() {
        rgQuizOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (lockedQuestions[currentIndex]) {
                return;
            }
            int idx = getCheckedOptionIndex();
            selectedAnswers[currentIndex] = idx;
        });

        btnLockAnswer.setOnClickListener(v -> handleSubmitCurrentAnswer());

        btnPrevious.setOnClickListener(v -> {
            if (currentIndex > 0) {
                currentIndex--;
                displayCurrentQuestion();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                displayCurrentQuestion();
            }
        });

        btnReviewFinish.setOnClickListener(v -> showReviewBeforeSubmitDialog());
    }

    private void displayCurrentQuestion() {
        Question q = questions.get(currentIndex);
        int total = questions.size();

        tvQuestionNumber.setText("Question " + (currentIndex + 1) + " of " + total);
        tvDifficultyBadge.setText(q.getDifficulty());
        progressQuiz.setProgress(Math.round(((currentIndex + 1) * 100f) / total));

        tvQuestionTopic.setText(q.getCategory() + (q.isCustom() ? " (Custom)" : ""));
        tvQuestionText.setText(q.getQuestionText());

        // Temporarily detach listener while restoring state
        rgQuizOptions.setOnCheckedChangeListener(null);
        rgQuizOptions.clearCheck();

        List<String> opts = q.getOptions();
        for (int i = 0; i < optionButtons.length; i++) {
            if (i < opts.size()) {
                optionButtons[i].setVisibility(View.VISIBLE);
                optionButtons[i].setText(opts.get(i));
            } else {
                optionButtons[i].setVisibility(View.GONE);
            }
        }

        int savedSelection = selectedAnswers[currentIndex];
        if (savedSelection >= 0 && savedSelection < optionButtons.length) {
            optionButtons[savedSelection].setChecked(true);
        }

        boolean isLocked = lockedQuestions[currentIndex];
        for (RadioButton rb : optionButtons) {
            rb.setEnabled(!isLocked);
        }

        if (isLocked) {
            btnLockAnswer.setEnabled(false);
            btnLockAnswer.setText(R.string.btn_answer_locked);
            tvQuestionFeedback.setVisibility(View.VISIBLE);
            tvQuestionFeedback.setText("Answer locked: " + q.getOptions().get(savedSelection)
                    + ". Use Next/Previous or Review & Finish.");
            tvQuestionFeedback.setTextColor(ContextCompat.getColor(this, R.color.qm_primary_purple));
            tvQuestionFeedback.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.qm_purple_light)));
        } else {
            btnLockAnswer.setEnabled(true);
            btnLockAnswer.setText(R.string.btn_lock_answer);
            tvQuestionFeedback.setVisibility(View.GONE);
        }

        rgQuizOptions.setOnCheckedChangeListener((group, checkedId) -> {
            if (!lockedQuestions[currentIndex]) {
                selectedAnswers[currentIndex] = getCheckedOptionIndex();
            }
        });

        btnPrevious.setEnabled(currentIndex > 0);
        btnNext.setEnabled(currentIndex < total - 1);
    }

    private void handleSubmitCurrentAnswer() {
        if (lockedQuestions[currentIndex]) {
            Toast.makeText(this, R.string.msg_already_locked, Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedIdx = getCheckedOptionIndex();
        if (selectedIdx == -1) {
            tvQuestionFeedback.setVisibility(View.VISIBLE);
            tvQuestionFeedback.setText(R.string.msg_select_before_submit);
            tvQuestionFeedback.setTextColor(ContextCompat.getColor(this, R.color.qm_warning_text));
            tvQuestionFeedback.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(this, R.color.qm_warning_bg)));
            return;
        }

        selectedAnswers[currentIndex] = selectedIdx;
        lockedQuestions[currentIndex] = true;
        displayCurrentQuestion();
    }

    private int getCheckedOptionIndex() {
        int checkedId = rgQuizOptions.getCheckedRadioButtonId();
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].getId() == checkedId) {
                return i;
            }
        }
        return -1;
    }

    private void showReviewBeforeSubmitDialog() {
        String[] summaryLines = new String[questions.size()];
        int answeredCount = 0;
        for (int i = 0; i < questions.size(); i++) {
            int ans = selectedAnswers[i];
            if (ans >= 0 && ans < questions.get(i).getOptions().size()) {
                answeredCount++;
                String lockTag = lockedQuestions[i] ? " [Submitted]" : " [Selected]";
                summaryLines[i] = "Q" + (i + 1) + ": " + questions.get(i).getOptions().get(ans) + lockTag;
            } else {
                summaryLines[i] = "Q" + (i + 1) + ": Unanswered";
            }
        }

        int unansweredCount = questions.size() - answeredCount;
        String title = "Review Answers (" + answeredCount + "/" + questions.size() + " Answered)";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setItems(summaryLines, (dialog, which) -> {
                    // Allow jumping directly to any question from the review list
                    currentIndex = which;
                    displayCurrentQuestion();
                })
                .setNegativeButton("Keep Reviewing", null)
                .setPositiveButton("Final Submit Quiz", (dialog, which) -> {
                    if (unansweredCount > 0) {
                        new AlertDialog.Builder(this)
                                .setTitle("Unanswered Questions")
                                .setMessage("You have " + unansweredCount
                                        + " unanswered question(s). Submit the quiz anyway?")
                                .setNegativeButton("Go Back", null)
                                .setPositiveButton("Submit Now", (d, w) -> finishAndScoreQuiz())
                                .show();
                    } else {
                        finishAndScoreQuiz();
                    }
                })
                .show();
    }

    private void finishAndScoreQuiz() {
        stopTimer();
        QuizResult result = QuizEvaluator.evaluate(categoryName, questions, selectedAnswers, elapsedSeconds);
        storage.saveQuizResult(result);
        QuizSessionHolder.setCurrentResult(result);

        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_CATEGORY, categoryName);
        intent.putExtra(ResultActivity.EXTRA_FROM_HISTORY, false);
        startActivity(intent);
        finish();
    }

    private void confirmExitQuiz() {
        new AlertDialog.Builder(this)
                .setTitle("Exit Quiz?")
                .setMessage("Your current progress will not be saved.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Exit", (dialog, which) -> finish())
                .show();
    }

    private void startTimer() {
        isTimerRunning = true;
        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        isTimerRunning = false;
        timerHandler.removeCallbacks(timerRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopTimer();
    }
}
