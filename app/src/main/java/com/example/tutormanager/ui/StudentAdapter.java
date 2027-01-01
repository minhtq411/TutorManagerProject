package com.example.tutormanager.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tutormanager.R;
import com.example.tutormanager.databinding.ItemStudentBinding;
import com.example.tutormanager.models.Student;
import com.example.tutormanager.models.Subject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentActionListener {
        void onLogErrorClick(Student student);
    }

    private final List<Student> students = new ArrayList<>();
    private final Map<String, Integer> dueCounts = new HashMap<>();
    private final OnStudentActionListener listener;

    public StudentAdapter(OnStudentActionListener listener) {
        this.listener = listener;
    }

    public void submitData(List<Student> newStudents, Map<String, Integer> newDueCounts) {
        students.clear();
        if (newStudents != null) {
            students.addAll(newStudents);
        }
        dueCounts.clear();
        if (newDueCounts != null) {
            dueCounts.putAll(newDueCounts);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentBinding binding = ItemStudentBinding.inflate(
                LayoutInflater.from(parent.getContext()),
                parent,
                false
        );
        return new StudentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        int dueCount = dueCounts.getOrDefault(student.getId(), 0);
        holder.bind(student, dueCount, listener);
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemStudentBinding binding;

        StudentViewHolder(ItemStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Student student, int dueCount, OnStudentActionListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvStudentName.setText(student.getName());
            binding.tvStudentGrade.setText(ctx.getString(R.string.student_grade_format, student.getGrade()));
            binding.tvStudentSubjects.setText(formatSubjects(ctx, student.getSubjectList()));

            String notes = student.getNotes();
            if (notes == null || notes.trim().isEmpty()) {
                binding.tvStudentNotes.setVisibility(View.GONE);
            } else {
                binding.tvStudentNotes.setVisibility(View.VISIBLE);
                binding.tvStudentNotes.setText(notes);
            }

            if (dueCount > 0) {
                binding.tvDueBadge.setText(ctx.getString(R.string.student_due_count_format, dueCount));
                binding.tvDueBadge.setBackgroundColor(ContextCompat.getColor(ctx, R.color.due_badge_bg));
                binding.tvDueBadge.setTextColor(ContextCompat.getColor(ctx, R.color.due_badge_text));
            } else {
                binding.tvDueBadge.setText(R.string.student_no_due);
                binding.tvDueBadge.setBackgroundColor(ContextCompat.getColor(ctx, R.color.clear_badge_bg));
                binding.tvDueBadge.setTextColor(ContextCompat.getColor(ctx, R.color.clear_badge_text));
            }

            binding.btnLogError.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onLogErrorClick(student);
                }
            });
        }

        private String formatSubjects(Context ctx, List<Subject> subjects) {
            if (subjects == null || subjects.isEmpty()) {
                return ctx.getString(R.string.student_no_subjects);
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < subjects.size(); i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(subjects.get(i).getName());
            }
            return sb.toString();
        }
    }
}
