package com.example.tutormanager.data;

import com.example.tutormanager.models.Mistake;

import java.util.List;

public interface MistakeRepository {
    List<Mistake> getAllMistakes();
    void addMistake(Mistake mistake);
    List<Mistake> getDueMistakes(long todayEpochDay);
    void deleteMistake(Mistake mistake);
    void updateMistake(Mistake mistake);
    int getDueCountForStudent(String studentId, long todayEpochDay);
}
