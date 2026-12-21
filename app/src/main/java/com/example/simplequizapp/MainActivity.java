package com.example.simplequizapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simplequizapp.adapter.CategoryAdapter;
import com.example.simplequizapp.data.BuiltInQuestions;
import com.example.simplequizapp.data.QuizStorage;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * QuizMaster Home Screen: entry point for starting quizzes, browsing categories,
 * creating custom questions, and viewing previous results.
 */
public class MainActivity extends AppCompatActivity {

    private QuizStorage storage;
    private TextView tvHomeStats;
    private RecyclerView rvCategories;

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

        storage = new QuizStorage(this);

        tvHomeStats = findViewById(R.id.tvHomeStats);
        Button btnStartQuiz = findViewById(R.id.btnStartQuiz);
        MaterialCardView cardCreateQuiz = findViewById(R.id.cardCreateQuiz);
        MaterialCardView cardViewHistory = findViewById(R.id.cardViewHistory);
        rvCategories = findViewById(R.id.rvCategories);
        rvCategories.setLayoutManager(new LinearLayoutManager(this));

        btnStartQuiz.setOnClickListener(v -> startQuizForCategory(BuiltInQuestions.CATEGORY_ALL));
        cardCreateQuiz.setOnClickListener(v ->
                startActivity(new Intent(this, CreateQuizActivity.class)));
        cardViewHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshHomeData();
    }

    private void refreshHomeData() {
        int totalQuestions = storage.getQuestionsForCategory(BuiltInQuestions.CATEGORY_ALL).size();
        int historyCount = storage.getQuizHistory().size();
        tvHomeStats.setText(totalQuestions + " Questions Available  •  "
                + historyCount + (historyCount == 1 ? " Quiz Taken" : " Quizzes Taken"));

        List<CategoryAdapter.CategoryItem> items = new ArrayList<>();
        for (String category : BuiltInQuestions.CATEGORIES) {
            int count = storage.getQuestionsForCategory(category).size();
            items.add(new CategoryAdapter.CategoryItem(category, count));
        }

        int customCount = storage.getCustomQuestions().size();
        if (customCount > 0) {
            items.add(new CategoryAdapter.CategoryItem(BuiltInQuestions.CATEGORY_CUSTOM, customCount));
        }

        CategoryAdapter adapter = new CategoryAdapter(items,
                item -> startQuizForCategory(item.name));
        rvCategories.setAdapter(adapter);
    }

    private void startQuizForCategory(String category) {
        if (storage.getQuestionsForCategory(category).isEmpty()) {
            Toast.makeText(this, "No questions available in this category yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, QuizActivity.class);
        intent.putExtra(QuizActivity.EXTRA_CATEGORY, category);
        startActivity(intent);
    }
}
