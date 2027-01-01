package com.example.tutormanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tutormanager.MainActivity;
import com.example.tutormanager.R;
import com.example.tutormanager.data.MistakeRepository;
import com.example.tutormanager.data.MockRepository;
import com.example.tutormanager.data.StudentRepository;
import com.example.tutormanager.databinding.FragmentErrorLogBinding;
import com.example.tutormanager.models.Mistake;
import com.example.tutormanager.models.MistakeSeverity;
import com.example.tutormanager.models.Student;
import com.example.tutormanager.models.Subject;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ErrorLogFragment extends Fragment {

    private FragmentErrorLogBinding binding;
    private StudentRepository studentRepository;
    private MistakeRepository mistakeRepository;

    private List<Student> students = new ArrayList<>();
    private List<Subject> currentSubjects = new ArrayList<>();
    private Student selectedStudent;
    private Subject selectedSubject;

    public ErrorLogFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentErrorLogBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MockRepository repo = MockRepository.getInstance();
        studentRepository = repo;
        mistakeRepository = repo;

        setupStudentDropdown();
        setupListeners();
    }

    private void setupStudentDropdown() {
        students = studentRepository.getAllStudents();
        List<String> studentNames = new ArrayList<>();
        for (Student s : students) {
            studentNames.add(s.getName());
        }

        ArrayAdapter<String> studentAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                studentNames
        );
        binding.actStudent.setAdapter(studentAdapter);

        binding.actStudent.setOnItemClickListener((parent, v, position, id) -> {
            if (position >= 0 && position < students.size()) {
                selectedStudent = students.get(position);
                binding.tilStudent.setError(null);
                setupSubjectDropdown(selectedStudent);
            }
        });

        String preselectedId = null;
        if (getActivity() instanceof MainActivity) {
            preselectedId = ((MainActivity) getActivity()).consumePreselectedStudentId();
        }

        if (!students.isEmpty()) {
            Student initial = students.get(0);
            if (preselectedId != null) {
                for (Student s : students) {
                    if (preselectedId.equals(s.getId())) {
                        initial = s;
                        break;
                    }
                }
            }
            selectedStudent = initial;
            binding.actStudent.setText(initial.getName(), false);
            setupSubjectDropdown(initial);
        }
    }

    private void setupSubjectDropdown(Student student) {
        currentSubjects = student != null ? student.getSubjectList() : new ArrayList<>();
        List<String> subjectNames = new ArrayList<>();
        for (Subject subject : currentSubjects) {
            subjectNames.add(subject.getName());
        }

        ArrayAdapter<String> subjectAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_dropdown_item_1line,
                subjectNames
        );
        binding.actSubject.setAdapter(subjectAdapter);

        binding.actSubject.setOnItemClickListener((parent, v, position, id) -> {
            if (position >= 0 && position < currentSubjects.size()) {
                selectedSubject = currentSubjects.get(position);
            }
        });

        if (!currentSubjects.isEmpty()) {
            selectedSubject = currentSubjects.get(0);
            binding.actSubject.setText(selectedSubject.getName(), false);
        } else {
            selectedSubject = null;
            binding.actSubject.setText("", false);
        }
    }

    private void setupListeners() {
        View.OnClickListener photoPlaceholderListener = v ->
                Snackbar.make(binding.getRoot(), R.string.msg_photo_coming_soon, Snackbar.LENGTH_SHORT).show();
        binding.btnMistakePhoto.setOnClickListener(photoPlaceholderListener);
        binding.btnLessonPhoto.setOnClickListener(photoPlaceholderListener);

        binding.btnSaveMistake.setOnClickListener(v -> saveMistake());
    }

    private void saveMistake() {
        String topic = getText(binding.etTopic.getText());
        String lessonContext = getText(binding.etLessonContext.getText());
        String errorNote = getText(binding.etErrorNote.getText());

        boolean valid = true;
        if (selectedStudent == null) {
            binding.tilStudent.setError(getString(R.string.error_student_required));
            valid = false;
        } else {
            binding.tilStudent.setError(null);
        }

        if (topic.isEmpty()) {
            binding.tilTopic.setError(getString(R.string.error_topic_required));
            valid = false;
        } else {
            binding.tilTopic.setError(null);
        }

        if (errorNote.isEmpty()) {
            binding.tilErrorNote.setError(getString(R.string.error_note_required));
            valid = false;
        } else {
            binding.tilErrorNote.setError(null);
        }

        if (!valid) {
            return;
        }

        MistakeSeverity severity = getSelectedSeverity();
        String subjectId = selectedSubject != null ? selectedSubject.getSubjectId() : "";

        Mistake mistake = new Mistake(
                UUID.randomUUID().toString(),
                subjectId,
                selectedStudent.getId(),
                topic,
                severity,
                errorNote
        );
        if (!lessonContext.isEmpty()) {
            mistake.setLessonContext(lessonContext);
        }

        mistakeRepository.addMistake(mistake);
        clearForm();

        Snackbar.make(binding.getRoot(), R.string.msg_mistake_saved, Snackbar.LENGTH_LONG)
                .setAction(R.string.action_view_agenda, v -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).openReviewAgenda();
                    }
                })
                .show();
    }

    private MistakeSeverity getSelectedSeverity() {
        int checkedId = binding.cgSeverity.getCheckedChipId();
        if (checkedId == R.id.chip_low) {
            return MistakeSeverity.LOW;
        } else if (checkedId == R.id.chip_high) {
            return MistakeSeverity.HIGH;
        }
        return MistakeSeverity.AVERAGE;
    }

    private void clearForm() {
        binding.etTopic.setText("");
        binding.etLessonContext.setText("");
        binding.etErrorNote.setText("");
        binding.chipAverage.setChecked(true);
    }

    private String getText(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
