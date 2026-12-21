package com.example.simplequizapp.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simplequizapp.R;
import com.example.simplequizapp.data.QuizEvaluator;
import com.example.simplequizapp.model.QuizResult;

import java.text.DateFormat;
import java.util.Date;
import java.util.List;

/**
 * Displays past quiz attempts in HistoryActivity.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    public interface OnHistoryClickListener {
        void onHistoryClick(QuizResult result);
    }

    private final List<QuizResult> history;
    private final OnHistoryClickListener listener;

    public HistoryAdapter(List<QuizResult> history, OnHistoryClickListener listener) {
        this.history = history;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history_result, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        Context ctx = holder.itemView.getContext();
        QuizResult result = history.get(position);

        holder.tvCategory.setText(result.getCategoryLabel());
        String formattedDate = DateFormat.getDateTimeInstance(
                DateFormat.MEDIUM, DateFormat.SHORT).format(new Date(result.getTimestamp()));
        holder.tvDate.setText(formattedDate);

        String details = result.getCorrectCount() + "/" + result.getTotalQuestions()
                + " Correct • " + result.getIncorrectCount() + " Incorrect"
                + " • Time: " + QuizEvaluator.formatDuration(result.getTimeTakenSeconds());
        holder.tvDetails.setText(details);

        int score = result.getScorePercentage();
        holder.tvScore.setText(score + "%");
        if (score >= 75) {
            holder.tvScore.setTextColor(ContextCompat.getColor(ctx, R.color.qm_correct_text));
            holder.tvScore.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_correct_bg)));
        } else if (score >= 50) {
            holder.tvScore.setTextColor(ContextCompat.getColor(ctx, R.color.qm_warning_text));
            holder.tvScore.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_warning_bg)));
        } else {
            holder.tvScore.setTextColor(ContextCompat.getColor(ctx, R.color.qm_incorrect_text));
            holder.tvScore.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_incorrect_bg)));
        }

        holder.itemView.setOnClickListener(v -> listener.onHistoryClick(result));
    }

    @Override
    public int getItemCount() {
        return history.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;
        final TextView tvDate;
        final TextView tvDetails;
        final TextView tvScore;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvHistoryCategory);
            tvDate = itemView.findViewById(R.id.tvHistoryDate);
            tvDetails = itemView.findViewById(R.id.tvHistoryDetails);
            tvScore = itemView.findViewById(R.id.tvHistoryScore);
        }
    }
}
