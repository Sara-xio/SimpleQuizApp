package com.example.simplequizapp;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String CORRECT_ANSWER = "Paris";

    private RadioGroup rgOptions;
    private Button btnSubmit;
    private TextView tvResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        rgOptions = findViewById(R.id.rgOptions);
        btnSubmit = findViewById(R.id.btnSubmit);
        tvResult = findViewById(R.id.tvResult);

        btnSubmit.setOnClickListener(v -> handleSubmit());
    }

    private void handleSubmit() {
        int selectedOptionId = rgOptions.getCheckedRadioButtonId();

        if (selectedOptionId == -1) {
            showResult(
                    getString(R.string.msg_select_answer),
                    R.color.quiz_warning_text,
                    R.color.quiz_warning_bg
            );
            return;
        }

        RadioButton selectedRadioButton = findViewById(selectedOptionId);
        String selectedAnswer = selectedRadioButton.getText().toString();

        if (CORRECT_ANSWER.equals(selectedAnswer)) {
            showResult(
                    getString(R.string.msg_correct),
                    R.color.quiz_correct_text,
                    R.color.quiz_correct_bg
            );
        } else {
            showResult(
                    getString(R.string.msg_incorrect),
                    R.color.quiz_incorrect_text,
                    R.color.quiz_incorrect_bg
            );
        }

        disableQuizInputs();
    }

    private void showResult(String message, int textColorRes, int backgroundColorRes) {
        tvResult.setText(message);
        tvResult.setTextColor(ContextCompat.getColor(this, textColorRes));
        tvResult.setBackgroundTintList(
                ColorStateList.valueOf(ContextCompat.getColor(this, backgroundColorRes))
        );
        tvResult.setVisibility(View.VISIBLE);
    }

    private void disableQuizInputs() {
        for (int i = 0; i < rgOptions.getChildCount(); i++) {
            rgOptions.getChildAt(i).setEnabled(false);
        }
        btnSubmit.setEnabled(false);
    }
}
