package com.example.tutormanager.models;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Student {
    private String name;
    private String id;
    private List<Subject> subjectList;
    private double grade;
    private String notes;

    public Student(String id, String name, List<Subject> subjectList, double grade, String notes) {
        this.id = id;
        this.name = name;
        if(subjectList != null) {
            this.subjectList = new ArrayList<>(subjectList);
        } else {
            this.subjectList = new ArrayList<>();
        }
        this.grade = grade;
        this.notes = notes;
    }

    public Student() {
        this.subjectList = new ArrayList<>();
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public List<Subject> getSubjectList() {
        if(subjectList != null) {
            return new ArrayList<>(subjectList);
        } else {
            return new ArrayList<>();
        }
    }

    public double getGrade() {
        return grade;
    }

    public String getNotes() {
        return notes;
    }

    public void setName(String newName) {
        this.name = newName;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setSubjectList(List<Subject> newList) {
        this.subjectList = Objects.requireNonNullElseGet(newList, ArrayList::new);
    }

    public void setGrade(double newGrade) {
        this.grade = newGrade;
    }

    public void setNotes(String newNote) {
        this.notes = newNote;
    }
}
