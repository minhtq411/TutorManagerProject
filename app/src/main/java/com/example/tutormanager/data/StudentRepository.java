package com.example.tutormanager.data;

import com.example.tutormanager.models.Student;

import java.util.List;

public interface StudentRepository {
    List<Student> getAllStudents();
    Student getStudentById(String id);
    void addStudent(Student student);
    void deleteStudent(Student student);
    void updateStudent(Student student);
}
