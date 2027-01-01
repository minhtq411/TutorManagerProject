package com.example.tutormanager;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.tutormanager.databinding.ActivityMainBinding;
import com.example.tutormanager.ui.ErrorLogFragment;
import com.example.tutormanager.ui.ReviewAgendaFragment;
import com.example.tutormanager.ui.StudentListFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private String pendingStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment selected;
            if (id == R.id.nav_students) {
                selected = new StudentListFragment();
            } else if (id == R.id.nav_log_error) {
                selected = new ErrorLogFragment();
            } else if (id == R.id.nav_review) {
                selected = new ReviewAgendaFragment();
            } else {
                return false;
            }
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, selected)
                    .commit();
            return true;
        });

        if (savedInstanceState == null) {
            binding.bottomNav.setSelectedItemId(R.id.nav_students);
        }
    }

    public void openErrorLogForStudent(String studentId) {
        pendingStudentId = studentId;
        binding.bottomNav.setSelectedItemId(R.id.nav_log_error);
    }

    public String consumePreselectedStudentId() {
        String id = pendingStudentId;
        pendingStudentId = null;
        return id;
    }

    public void openReviewAgenda() {
        binding.bottomNav.setSelectedItemId(R.id.nav_review);
    }
}
