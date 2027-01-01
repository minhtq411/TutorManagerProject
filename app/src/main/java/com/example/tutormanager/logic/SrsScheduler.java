package com.example.tutormanager.logic;

import com.example.tutormanager.models.Mistake;
import com.example.tutormanager.models.MistakeSeverity;
import com.example.tutormanager.models.Status;

public class SrsScheduler {
    // Quality score is from 0 to 5.
    public void calculateQuality(Mistake mistake, int qualityScore, long todayEpochDay) {
        int repetitionCount = mistake.getRepetitionCount();
        int q = Math.max(0, Math.min(5, qualityScore));
        double easeFactor = mistake.getEaseFactor() > 0 ? mistake.getEaseFactor() : 2.5;
        if(q < 3) {
            mistake.setIntervalDays(1);
            mistake.setStatus(Status.ACTIVE);
            mistake.setRepetitionCount(0);
        } else {
            if(repetitionCount == 0) {
                mistake.setIntervalDays(1);
            } else if(repetitionCount == 1) {
                mistake.setIntervalDays(6);
            } else {
                 mistake.setIntervalDays((int) Math.round(mistake.getIntervalDays() * easeFactor));
            }

            mistake.setRepetitionCount(mistake.getRepetitionCount() + 1);
        }

         mistake.setEaseFactor(Math.max(1.3, easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))));
        mistake.setNextReviewEpochDay(todayEpochDay + mistake.getIntervalDays());
    }
}
