package com.example.tutormanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tutormanager.R;
import com.example.tutormanager.data.MistakeRepository;
import com.example.tutormanager.data.MockRepository;
import com.example.tutormanager.data.StudentRepository;
import com.example.tutormanager.databinding.FragmentReviewAgendaBinding;
import com.example.tutormanager.logic.SrsScheduler;
import com.example.tutormanager.models.Mistake;
import com.example.tutormanager.models.Student;
import com.example.tutormanager.models.Subject;
import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReviewAgendaFragment extends Fragment {

    private FragmentReviewAgendaBinding binding;
    private StudentRepository studentRepository;
    private MistakeRepository mistakeRepository;
    private SrsScheduler srsScheduler;
    private ReviewAdapter adapter;

    public ReviewAgendaFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentReviewAgendaBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MockRepository repo = MockRepository.getInstance();
        studentRepository = repo;
        mistakeRepository = repo;
        srsScheduler = new SrsScheduler();

        adapter = new ReviewAdapter(this::handleRateMistake);
        binding.rvReviewAgenda.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviewAgenda.setAdapter(adapter);

        loadDueMistakes();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            loadDueMistakes();
        }
    }

    private void handleRateMistake(Mistake mistake, int qualityScore) {
        long today = LocalDate.now().toEpochDay();
        srsScheduler.calculateQuality(mistake, qualityScore, today);
        mistakeRepository.updateMistake(mistake);

        int intervalDays = mistake.getIntervalDays();
        String msg = intervalDays <= 1
                ? getString(R.string.msg_review_scheduled_tomorrow)
                : getString(R.string.msg_review_scheduled_days, intervalDays);
        Snackbar.make(binding.getRoot(), msg, Snackbar.LENGTH_SHORT).show();

        loadDueMistakes();
    }

    private void loadDueMistakes() {
        long today = LocalDate.now().toEpochDay();
        List<Mistake> dueMistakes = mistakeRepository.getDueMistakes(today);
        dueMistakes.sort(Comparator.comparingLong(Mistake::getNextReviewEpochDay));

        Map<String, String> studentNames = new HashMap<>();
        Map<String, String> subjectNames = new HashMap<>();
        for (Student student : studentRepository.getAllStudents()) {
            studentNames.put(student.getId(), student.getName());
            for (Subject subject : student.getSubjectList()) {
                subjectNames.put(subject.getSubjectId(), subject.getName());
            }
        }

        binding.tvReviewSubtitle.setText(getString(R.string.subtitle_review_count, dueMistakes.size()));

        if (dueMistakes.isEmpty()) {
            binding.rvReviewAgenda.setVisibility(View.GONE);
            binding.tvEmptyReview.setVisibility(View.VISIBLE);
        } else {
            binding.rvReviewAgenda.setVisibility(View.VISIBLE);
            binding.tvEmptyReview.setVisibility(View.GONE);
            adapter.submitData(dueMistakes, studentNames, subjectNames, today);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
