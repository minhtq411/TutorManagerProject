package com.example.tutormanager.models;

public class Subject {
    private String name;
    private String subjectId;
    public Subject(String name, String subjectId) {
        this.name = name;
        this.subjectId = subjectId;
    }

    public Subject() {}

    public String getName() {
        return name;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSubjectId(String newId) {
        this.subjectId = newId;
    }
}
