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
import com.example.simplequizapp.model.QuestionReview;

import java.util.List;

/**
 * Displays question-wise answer review with explanation on the Result screen.
 */
public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final List<QuestionReview> reviews;

    public ReviewAdapter(List<QuestionReview> reviews) {
        this.reviews = reviews;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review_question, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Context ctx = holder.itemView.getContext();
        QuestionReview review = reviews.get(position);

        holder.tvIndex.setText("Q" + (position + 1) + " • " + review.getCategory());
        holder.tvQuestion.setText(review.getQuestionText());
        holder.tvUserAnswer.setText("Your Answer: " + review.getSelectedAnswerText());
        holder.tvCorrectAnswer.setText("Correct Answer: " + review.getCorrectAnswerText());

        String explanation = review.getExplanation();
        if (explanation == null || explanation.trim().isEmpty()) {
            holder.tvExplanation.setVisibility(View.GONE);
        } else {
            holder.tvExplanation.setVisibility(View.VISIBLE);
            holder.tvExplanation.setText("Explanation: " + explanation);
        }

        if (review.isUnanswered()) {
            holder.tvStatusBadge.setText("Unanswered");
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.qm_unanswered_text));
            holder.tvStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_unanswered_bg)));
            holder.tvUserAnswer.setTextColor(ContextCompat.getColor(ctx, R.color.qm_unanswered_text));
        } else if (review.isCorrect()) {
            holder.tvStatusBadge.setText("Correct");
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.qm_correct_text));
            holder.tvStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_correct_bg)));
            holder.tvUserAnswer.setTextColor(ContextCompat.getColor(ctx, R.color.qm_correct_text));
        } else {
            holder.tvStatusBadge.setText("Incorrect");
            holder.tvStatusBadge.setTextColor(ContextCompat.getColor(ctx, R.color.qm_incorrect_text));
            holder.tvStatusBadge.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.qm_incorrect_bg)));
            holder.tvUserAnswer.setTextColor(ContextCompat.getColor(ctx, R.color.qm_incorrect_text));
        }
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        final TextView tvIndex;
        final TextView tvStatusBadge;
        final TextView tvQuestion;
        final TextView tvUserAnswer;
        final TextView tvCorrectAnswer;
        final TextView tvExplanation;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIndex = itemView.findViewById(R.id.tvReviewIndex);
            tvStatusBadge = itemView.findViewById(R.id.tvReviewStatusBadge);
            tvQuestion = itemView.findViewById(R.id.tvReviewQuestion);
            tvUserAnswer = itemView.findViewById(R.id.tvReviewUserAnswer);
            tvCorrectAnswer = itemView.findViewById(R.id.tvReviewCorrectAnswer);
            tvExplanation = itemView.findViewById(R.id.tvReviewExplanation);
        }
    }
}
