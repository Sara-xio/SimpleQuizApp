package com.example.simplequizapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simplequizapp.adapter.CustomQuestionAdapter;
import com.example.simplequizapp.data.BuiltInQuestions;
import com.example.simplequizapp.data.QuizStorage;
import com.example.simplequizapp.model.Question;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Allows users to create, edit, and delete custom quiz questions saved in SharedPreferences.
 */
public class CreateQuizActivity extends AppCompatActivity {

    private QuizStorage storage;
    private EditText etQuestionText;
    private EditText etOptionA;
    private EditText etOptionB;
    private EditText etOptionC;
    private EditText etOptionD;
    private EditText etExplanation;
    private RadioGroup rgCorrectOption;
    private Spinner spinnerCategory;
    private Spinner spinnerDifficulty;
    private Button btnSaveQuestion;
    private Button btnCancelEdit;
    private TextView tvEmptyCustom;
    private RecyclerView rvCustomQuestions;

    private String editingQuestionId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_create_quiz);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new QuizStorage(this);

        ImageButton btnBack = findViewById(R.id.btnBackCreate);
        btnBack.setOnClickListener(v -> finish());

        etQuestionText = findViewById(R.id.etQuestionText);
        etOptionA = findViewById(R.id.etOptionA);
        etOptionB = findViewById(R.id.etOptionB);
        etOptionC = findViewById(R.id.etOptionC);
        etOptionD = findViewById(R.id.etOptionD);
        etExplanation = findViewById(R.id.etExplanation);
        rgCorrectOption = findViewById(R.id.rgCorrectOption);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
        btnSaveQuestion = findViewById(R.id.btnSaveQuestion);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        tvEmptyCustom = findViewById(R.id.tvEmptyCustom);
        rvCustomQuestions = findViewById(R.id.rvCustomQuestions);

        rvCustomQuestions.setLayoutManager(new LinearLayoutManager(this));

        setupSpinners();
        btnSaveQuestion.setOnClickListener(v -> saveOrUpdateQuestion());
        btnCancelEdit.setOnClickListener(v -> resetForm());

        loadCustomQuestions();
    }

    private void setupSpinners() {
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, BuiltInQuestions.CATEGORIES);
        spinnerCategory.setAdapter(catAdapter);

        ArrayAdapter<String> diffAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, BuiltInQuestions.DIFFICULTIES);
        spinnerDifficulty.setAdapter(diffAdapter);
    }

    private void saveOrUpdateQuestion() {
        String qText = etQuestionText.getText().toString().trim();
        String optA = etOptionA.getText().toString().trim();
        String optB = etOptionB.getText().toString().trim();
        String optC = etOptionC.getText().toString().trim();
        String optD = etOptionD.getText().toString().trim();
        String explanation = etExplanation.getText().toString().trim();

        if (qText.isEmpty()) {
            etQuestionText.setError("Question cannot be empty");
            etQuestionText.requestFocus();
            return;
        }
        if (optA.isEmpty()) {
            etOptionA.setError("Option A is required");
            etOptionA.requestFocus();
            return;
        }
        if (optB.isEmpty()) {
            etOptionB.setError("Option B is required");
            etOptionB.requestFocus();
            return;
        }
        if (optC.isEmpty()) {
            etOptionC.setError("Option C is required");
            etOptionC.requestFocus();
            return;
        }
        if (optD.isEmpty()) {
            etOptionD.setError("Option D is required");
            etOptionD.requestFocus();
            return;
        }

        int correctIndex = getSelectedCorrectIndex();
        if (correctIndex == -1) {
            Toast.makeText(this, "Please select the correct answer (A, B, C, or D).", Toast.LENGTH_SHORT).show();
            return;
        }

        String category = (String) spinnerCategory.getSelectedItem();
        String difficulty = (String) spinnerDifficulty.getSelectedItem();
        String id = editingQuestionId != null ? editingQuestionId : "custom_" + UUID.randomUUID().toString();

        Question question = new Question(
                id,
                qText,
                Arrays.asList(optA, optB, optC, optD),
                correctIndex,
                explanation,
                category,
                difficulty,
                true
        );

        storage.saveCustomQuestion(question);
        Toast.makeText(this,
                editingQuestionId != null ? "Question updated!" : "Question saved!",
                Toast.LENGTH_SHORT).show();

        resetForm();
        loadCustomQuestions();
    }

    private int getSelectedCorrectIndex() {
        int checkedId = rgCorrectOption.getCheckedRadioButtonId();
        if (checkedId == R.id.rbCorrectA) return 0;
        if (checkedId == R.id.rbCorrectB) return 1;
        if (checkedId == R.id.rbCorrectC) return 2;
        if (checkedId == R.id.rbCorrectD) return 3;
        return -1;
    }

    private void populateFormForEdit(Question q) {
        editingQuestionId = q.getId();
        etQuestionText.setText(q.getQuestionText());
        List<String> opts = q.getOptions();
        if (opts.size() >= 4) {
            etOptionA.setText(opts.get(0));
            etOptionB.setText(opts.get(1));
            etOptionC.setText(opts.get(2));
            etOptionD.setText(opts.get(3));
        }
        etExplanation.setText(q.getExplanation());

        switch (q.getCorrectOptionIndex()) {
            case 0:
                rgCorrectOption.check(R.id.rbCorrectA);
                break;
            case 1:
                rgCorrectOption.check(R.id.rbCorrectB);
                break;
            case 2:
                rgCorrectOption.check(R.id.rbCorrectC);
                break;
            case 3:
                rgCorrectOption.check(R.id.rbCorrectD);
                break;
            default:
                rgCorrectOption.clearCheck();
        }

        selectSpinnerItem(spinnerCategory, BuiltInQuestions.CATEGORIES, q.getCategory());
        selectSpinnerItem(spinnerDifficulty, BuiltInQuestions.DIFFICULTIES, q.getDifficulty());

        btnSaveQuestion.setText(R.string.btn_update_question);
        btnCancelEdit.setVisibility(View.VISIBLE);
    }

    private void selectSpinnerItem(Spinner spinner, String[] items, String target) {
        for (int i = 0; i < items.length; i++) {
            if (items[i].equalsIgnoreCase(target)) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void resetForm() {
        editingQuestionId = null;
        etQuestionText.setText("");
        etOptionA.setText("");
        etOptionB.setText("");
        etOptionC.setText("");
        etOptionD.setText("");
        etExplanation.setText("");
        rgCorrectOption.clearCheck();
        spinnerCategory.setSelection(0);
        spinnerDifficulty.setSelection(0);
        btnSaveQuestion.setText(R.string.btn_save_question);
        btnCancelEdit.setVisibility(View.GONE);
    }

    private void loadCustomQuestions() {
        List<Question> customQuestions = storage.getCustomQuestions();
        if (customQuestions.isEmpty()) {
            tvEmptyCustom.setVisibility(View.VISIBLE);
            rvCustomQuestions.setVisibility(View.GONE);
        } else {
            tvEmptyCustom.setVisibility(View.GONE);
            rvCustomQuestions.setVisibility(View.VISIBLE);
            CustomQuestionAdapter adapter = new CustomQuestionAdapter(customQuestions,
                    new CustomQuestionAdapter.OnCustomQuestionActionListener() {
                        @Override
                        public void onEdit(Question question) {
                            populateFormForEdit(question);
                        }

                        @Override
                        public void onDelete(Question question) {
                            confirmDeleteQuestion(question);
                        }
                    });
            rvCustomQuestions.setAdapter(adapter);
        }
    }

    private void confirmDeleteQuestion(Question question) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Question")
                .setMessage("Are you sure you want to delete this custom question?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    storage.deleteCustomQuestion(question.getId());
                    if (question.getId().equals(editingQuestionId)) {
                        resetForm();
                    }
                    loadCustomQuestions();
                    Toast.makeText(this, "Question deleted.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
