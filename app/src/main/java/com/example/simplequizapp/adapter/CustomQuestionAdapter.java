package com.example.simplequizapp.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.simplequizapp.R;
import com.example.simplequizapp.model.Question;

import java.util.List;

/**
 * Displays user-created custom questions with Edit and Delete actions.
 */
public class CustomQuestionAdapter extends RecyclerView.Adapter<CustomQuestionAdapter.CustomViewHolder> {

    public interface OnCustomQuestionActionListener {
        void onEdit(Question question);
        void onDelete(Question question);
    }

    private final List<Question> questions;
    private final OnCustomQuestionActionListener listener;

    public CustomQuestionAdapter(List<Question> questions, OnCustomQuestionActionListener listener) {
        this.questions = questions;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CustomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_custom_question, parent, false);
        return new CustomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CustomViewHolder holder, int position) {
        Question q = questions.get(position);
        holder.tvMeta.setText(q.getCategory() + " • " + q.getDifficulty());
        holder.tvQuestion.setText(q.getQuestionText());
        holder.tvCorrectAnswer.setText("Answer: " + q.getCorrectAnswer());
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(q));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(q));
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    static class CustomViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMeta;
        final TextView tvQuestion;
        final TextView tvCorrectAnswer;
        final Button btnEdit;
        final Button btnDelete;

        CustomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMeta = itemView.findViewById(R.id.tvCustomMeta);
            tvQuestion = itemView.findViewById(R.id.tvCustomQuestionText);
            tvCorrectAnswer = itemView.findViewById(R.id.tvCustomCorrectAnswer);
            btnEdit = itemView.findViewById(R.id.btnEditCustom);
            btnDelete = itemView.findViewById(R.id.btnDeleteCustom);
        }
    }
}
