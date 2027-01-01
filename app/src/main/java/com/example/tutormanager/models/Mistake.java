package com.example.tutormanager.models;

import java.time.LocalDate;
import java.util.Date;

public class Mistake {
    private String id;
    private String studentId;
    private String topic;
    private String lessonContext;
    private MistakeSeverity mistakeSeverity;
    private String errorNote;
    private Date createdAt;
    private long nextReviewEpochDay;
    private int intervalDays;
    private int repetitionCount;
    private double easeFactor;
    private Status status;
    private String subjectId;

    public Mistake(String id, String subjectId, String studentId, String topic, MistakeSeverity severity, String errorNote) {
        this();
        this.id = id;
        this.studentId = studentId;
        this.topic = topic;
        this.mistakeSeverity = severity;
        this.errorNote = errorNote;
        this.createdAt = new Date();
        this.subjectId = subjectId;
        intervalDays = 0;
        nextReviewEpochDay = LocalDate.now().toEpochDay();
        repetitionCount = 0;
        easeFactor = 2.5;
        status = Status.ACTIVE;
    }
    public Mistake() {}

    public int getIntervalDays() {
        return intervalDays;
    }

    public String getSubjectId() { return subjectId; }

    public double getEaseFactor() {
        return easeFactor;
    }

    public long getNextReviewEpochDay() {
        return nextReviewEpochDay;
    }

    public Status getStatus() {
        return status;
    }

    public int getRepetitionCount() {
        return repetitionCount;
    }

    public MistakeSeverity getMistakeSeverity() {
        return mistakeSeverity;
    }

    public String getId() {
        return id;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getTopic() {
        return topic;
    }

    public String getLessonContext() {
        return lessonContext;
    }

    public String getErrorNote() {
        return errorNote;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setErrorNote(String newErrorNote) {
        this.errorNote = newErrorNote;
    }

    public void setTopic(String newTopic) {
        this.topic = newTopic;
    }

    public void setLessonContext(String newLessonContext) {
        this.lessonContext = newLessonContext;
    }

    public void setMistakeSeverity(MistakeSeverity newSeverity) {
        this.mistakeSeverity = newSeverity;
    }

    public void setSubjectId(String newId) {
        this.subjectId = newId;
    }

    public void setCreatedAt(Date newDate) {
        this.createdAt = newDate;
    }

    public void setEaseFactor(double newFactor) {
        easeFactor = newFactor;
    }

    public void setStatus(Status newStatus) {
        status = newStatus;
    }

    public void setNextReviewEpochDay(long newDay) {
        nextReviewEpochDay = newDay;
    }

    public void setIntervalDays(int newDay) {
        intervalDays = newDay;
    }

    public void setRepetitionCount(int newCount) {
        repetitionCount = newCount;
    }

    public void setId(String newId) {
        this.id = newId;
    }

    public void setStudentId(String newId) {
        this.studentId = newId;
    }
}
