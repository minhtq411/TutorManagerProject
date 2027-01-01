package com.example.tutormanager.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutormanager.R;
import com.example.tutormanager.databinding.ItemReviewMistakeBinding;
import com.example.tutormanager.models.Mistake;
import com.example.tutormanager.models.MistakeSeverity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    public interface OnReviewActionListener {
        void onRateMistake(Mistake mistake, int qualityScore);
    }

    private final List<Mistake> mistakes = new ArrayList<>();
    private final Map<String, String> studentNames = new HashMap<>();
    private final Map<String, String> subjectNames = new HashMap<>();
    private final OnReviewActionListener listener;
    private long todayEpochDay;

    public ReviewAdapter(OnReviewActionListener listener) {
        this.listener = listener;
    }

    public void submitData(
            List<Mistake> newMistakes,
            Map<String, String> newStudentNames,
            Map<String, String> newSubjectNames,
            long todayEpochDay
    ) {
        mistakes.clear();
        if (newMistakes != null) {
            mistakes.addAll(newMistakes);
        }
        studentNames.clear();
        if (newStudentNames != null) {
            studentNames.putAll(newStudentNames);
        }
        subjectNames.clear();
        if (newSubjectNames != null) {
            subjectNames.putAll(newSubjectNames);
        }
        this.todayEpochDay = todayEpochDay;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReviewMistakeBinding binding = ItemReviewMistakeBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new ReviewViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Mistake mistake = mistakes.get(position);
        String studentName = studentNames.get(mistake.getStudentId());
        String subjectName = subjectNames.get(mistake.getSubjectId());
        holder.bind(mistake, studentName, subjectName, todayEpochDay, listener);
    }

    @Override
    public int getItemCount() {
        return mistakes.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        private final ItemReviewMistakeBinding binding;

        ReviewViewHolder(ItemReviewMistakeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(
                Mistake mistake,
                String studentName,
                String subjectName,
                long todayEpochDay,
                OnReviewActionListener listener
        ) {
            Context ctx = binding.getRoot().getContext();
            binding.tvTopic.setText(mistake.getTopic());

            String safeStudent = studentName != null ? studentName : "-";
            String safeSubject = subjectName != null ? subjectName : "-";
            long daysOverdue = todayEpochDay - mistake.getNextReviewEpochDay();
            String dueText = daysOverdue > 0
                    ? ctx.getString(R.string.overdue_days_format, daysOverdue)
                    : ctx.getString(R.string.due_today);
            binding.tvMeta.setText(ctx.getString(R.string.review_meta_format, safeStudent, safeSubject, dueText));

            String lessonContext = mistake.getLessonContext();
            if (lessonContext == null || lessonContext.trim().isEmpty()) {
                binding.tvLessonContext.setVisibility(View.GONE);
            } else {
                binding.tvLessonContext.setVisibility(View.VISIBLE);
                binding.tvLessonContext.setText(lessonContext);
            }

            binding.tvErrorNote.setText(mistake.getErrorNote());
            binding.tvSrsStats.setText(ctx.getString(
                    R.string.review_srs_format,
                    mistake.getRepetitionCount(),
                    mistake.getEaseFactor(),
                    mistake.getIntervalDays()
            ));

            bindSeverityBadge(ctx, mistake.getMistakeSeverity());

            binding.btnAgain.setOnClickListener(v -> notifyRate(listener, mistake, 1));
            binding.btnHard.setOnClickListener(v -> notifyRate(listener, mistake, 3));
            binding.btnGood.setOnClickListener(v -> notifyRate(listener, mistake, 4));
            binding.btnEasy.setOnClickListener(v -> notifyRate(listener, mistake, 5));
        }

        private void notifyRate(OnReviewActionListener listener, Mistake mistake, int quality) {
            if (listener != null) {
                listener.onRateMistake(mistake, quality);
            }
        }

        private void bindSeverityBadge(Context ctx, MistakeSeverity severity) {
            if (severity == MistakeSeverity.HIGH) {
                binding.tvSeverity.setText(R.string.severity_high);
                binding.tvSeverity.setBackgroundColor(ContextCompat.getColor(ctx, R.color.severity_high_bg));
                binding.tvSeverity.setTextColor(ContextCompat.getColor(ctx, R.color.severity_high_text));
            } else if (severity == MistakeSeverity.LOW) {
                binding.tvSeverity.setText(R.string.severity_low);
                binding.tvSeverity.setBackgroundColor(ContextCompat.getColor(ctx, R.color.severity_low_bg));
                binding.tvSeverity.setTextColor(ContextCompat.getColor(ctx, R.color.severity_low_text));
            } else {
                binding.tvSeverity.setText(R.string.severity_average);
                binding.tvSeverity.setBackgroundColor(ContextCompat.getColor(ctx, R.color.severity_avg_bg));
                binding.tvSeverity.setTextColor(ContextCompat.getColor(ctx, R.color.severity_avg_text));
            }
        }
    }
}
