package com.example.tutormanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.tutormanager.MainActivity;
import com.example.tutormanager.R;
import com.example.tutormanager.data.MistakeRepository;
import com.example.tutormanager.data.MockRepository;
import com.example.tutormanager.data.StudentRepository;
import com.example.tutormanager.databinding.FragmentStudentListBinding;
import com.example.tutormanager.models.Student;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentListFragment extends Fragment {

    private FragmentStudentListBinding binding;
    private StudentRepository studentRepository;
    private MistakeRepository mistakeRepository;
    private StudentAdapter adapter;

    public StudentListFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStudentListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MockRepository repo = MockRepository.getInstance();
        studentRepository = repo;
        mistakeRepository = repo;

        adapter = new StudentAdapter(student -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openErrorLogForStudent(student.getId());
            }
        });

        binding.rvStudents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvStudents.setAdapter(adapter);

        loadStudents();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (binding != null) {
            loadStudents();
        }
    }

    private void loadStudents() {
        List<Student> students = studentRepository.getAllStudents();
        long today = LocalDate.now().toEpochDay();

        Map<String, Integer> dueCounts = new HashMap<>();
        for (Student student : students) {
            dueCounts.put(student.getId(), mistakeRepository.getDueCountForStudent(student.getId(), today));
        }

        binding.tvStudentsSubtitle.setText(getString(R.string.subtitle_students, students.size()));

        if (students.isEmpty()) {
            binding.rvStudents.setVisibility(View.GONE);
            binding.tvEmptyStudents.setVisibility(View.VISIBLE);
        } else {
            binding.rvStudents.setVisibility(View.VISIBLE);
            binding.tvEmptyStudents.setVisibility(View.GONE);
            adapter.submitData(students, dueCounts);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
