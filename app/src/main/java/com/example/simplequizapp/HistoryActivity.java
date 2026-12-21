package com.example.simplequizapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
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

import com.example.simplequizapp.adapter.HistoryAdapter;
import com.example.simplequizapp.data.QuizSessionHolder;
import com.example.simplequizapp.data.QuizStorage;
import com.example.simplequizapp.model.QuizResult;

import java.util.List;

/**
 * Displays all past quiz results saved locally in SharedPreferences.
 */
public class HistoryActivity extends AppCompatActivity {

    private QuizStorage storage;
    private TextView tvEmptyHistory;
    private RecyclerView rvHistory;
    private Button btnClearHistory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        storage = new QuizStorage(this);

        ImageButton btnBack = findViewById(R.id.btnBackHistory);
        btnBack.setOnClickListener(v -> finish());

        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        rvHistory = findViewById(R.id.rvHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        btnClearHistory.setOnClickListener(v -> confirmClearHistory());

        loadHistory();
    }

    private void loadHistory() {
        List<QuizResult> history = storage.getQuizHistory();
        if (history.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            rvHistory.setVisibility(View.GONE);
            btnClearHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            rvHistory.setVisibility(View.VISIBLE);
            btnClearHistory.setVisibility(View.VISIBLE);

            HistoryAdapter adapter = new HistoryAdapter(history, result -> {
                QuizSessionHolder.setCurrentResult(result);
                Intent intent = new Intent(this, ResultActivity.class);
                intent.putExtra(ResultActivity.EXTRA_CATEGORY, result.getCategoryLabel());
                intent.putExtra(ResultActivity.EXTRA_FROM_HISTORY, true);
                startActivity(intent);
            });
            rvHistory.setAdapter(adapter);
        }
    }

    private void confirmClearHistory() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Delete all saved quiz results?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Clear", (dialog, which) -> {
                    storage.clearQuizHistory();
                    loadHistory();
                    Toast.makeText(this, "Quiz history cleared.", Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
