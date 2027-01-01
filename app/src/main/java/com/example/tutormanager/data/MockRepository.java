package com.example.tutormanager.data;

import com.example.tutormanager.models.Mistake;
import com.example.tutormanager.models.MistakeSeverity;
import com.example.tutormanager.models.Status;
import com.example.tutormanager.models.Student;
import com.example.tutormanager.models.Subject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MockRepository implements StudentRepository, MistakeRepository {
    private static MockRepository instance;
    private final List<Student> students = new ArrayList<>();
    private final List<Mistake> mistakes = new ArrayList<>();

    // This is for testing
    private MockRepository() {
        Subject math = new Subject("Math", "sub-math");
        Subject physics = new Subject("Physics", "sub-physics");
        Subject english = new Subject("English", "sub-english");

        students.add(new Student("s1", "An Nguyen", Arrays.asList(math, physics), 8.5, "Strong in algebra, watch sign errors."));
        students.add(new Student("s2", "Binh Tran", Arrays.asList(math, english), 7.0, "Needs practice with word problems."));
        students.add(new Student("s3", "Chi Le", Arrays.asList(physics, english), 9.0, "Preparing for midterm."));

        long today = LocalDate.now().toEpochDay();

        // Overdue (today - 2)
        Mistake m1 = new Mistake("m1", "sub-math", "s1", "Quadratic Formula", MistakeSeverity.HIGH, "Dropped the minus sign in -b.");
        m1.setLessonContext("Chapter 3, p. 42");
        m1.setNextReviewEpochDay(today - 2);
        mistakes.add(m1);

        // Due today
        Mistake m2 = new Mistake("m2", "sub-physics", "s1", "Newton's Second Law", MistakeSeverity.AVERAGE, "Forgot to convert grams to kg.");
        m2.setLessonContext("Unit 2, p. 18");
        m2.setNextReviewEpochDay(today);
        mistakes.add(m2);

        Mistake m3 = new Mistake("m3", "sub-english", "s2", "Past Perfect Tense", MistakeSeverity.LOW, "Used 'went' instead of 'had gone'.");
        m3.setLessonContext("Grammar p. 11");
        m3.setNextReviewEpochDay(today);
        mistakes.add(m3);

        // Future (should NOT appear in today's Review Agenda)
        Mistake m4 = new Mistake("m4", "sub-math", "s2", "Linear Inequalities", MistakeSeverity.AVERAGE, "Forgot to flip sign when dividing by -2.");
        m4.setLessonContext("Chapter 1, p. 9");
        m4.setNextReviewEpochDay(today + 3);
        mistakes.add(m4);
    }

    public static MockRepository getInstance() {
        if(instance == null) {
            instance = new MockRepository();
        }
        return instance;
    }

    @Override
    public List<Mistake> getAllMistakes() {
        return new ArrayList<>(mistakes);
    }

    @Override
    public void addMistake(Mistake mistake) {
        if(mistake != null) {
            mistakes.add(mistake);
        }
    }

    @Override
    public List<Mistake> getDueMistakes(long todayEpochDay) {
        List<Mistake> lst = new ArrayList<>();
        for(Mistake mistake : mistakes) {
            if(mistake.getNextReviewEpochDay() <= todayEpochDay && mistake.getStatus() == Status.ACTIVE) {
                lst.add(mistake);
            }
        }

        return lst;
    }

    @Override
    public void deleteMistake(Mistake mistake) {
        if(mistake == null) {
            return;
        } else {
            String mistakeId = mistake.getId();
            Mistake want = null;
            for(int i = 0; i < mistakes.size(); i++) {
                Mistake cur = mistakes.get(i);
                if(cur.getId().equals(mistakeId)) {
                    want = cur;
                    break;
                }
            }

            if(want == null) {
                return;
            } else {
                mistakes.remove(want);
            }
        }

    }

    @Override
    public void updateMistake(Mistake mistake) {
        if(mistake == null) {
            return;
        }

        String mistakeId = mistake.getId();
        Mistake cur = null;
        for(Mistake mis : mistakes) {
            if(mis.getId().equals(mistakeId)) {
                cur = mis;
                break;
            }
        }

        if(cur == null) {
            return;
        } else {
            mistakes.remove(cur);
            mistakes.add(mistake);
        }
    }

    @Override
    public int getDueCountForStudent(String studentId, long todayEpochDay) {
        if(studentId == null) {
            return 0;
        }

        int count = 0;
        for(Mistake mistake : getDueMistakes(todayEpochDay)) {
            if(studentId.equals(mistake.getStudentId())) {
                count++;
            }
        }

        return count;
    }

    @Override
    public List<Student> getAllStudents() {
        return new ArrayList<>(students);
    }

    @Override
    public Student getStudentById(String id) {
        if(id == null) {
            return null;
        }

        for(Student student : students) {
            if(student.getId().equals(id)) {
                return student;
            }
        }

        return null;
    }

    @Override
    public void addStudent(Student student) {
        if(student != null) {
            students.add(student);
        }
    }

    @Override
    public void deleteStudent(Student student) {
        if(student == null) {
            return;
        }

        String findId = student.getId();
        Student cur = null;
        for(Student stu : students) {
            if(stu.getId().equals(findId)) {
                cur = stu;
                break;
            }
        }

        if(cur == null) {
            return;
        } else {
            students.remove(cur);
        }

    }
}
