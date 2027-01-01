package com.example.tutormanager.models;

public class ScoreRecord {
    private double numberScore;
    private LetterScore letterScore;

    public ScoreRecord(double numberScore, LetterScore letterScore) {
        this.numberScore = numberScore;
        this.letterScore = letterScore;
    }

    public ScoreRecord() {}

    public double getNumberScore() {
        return numberScore;
    }

    public LetterScore getLetterScore() {
        return letterScore;
    }

    public void setNumberScore(double newScore) {
        numberScore = newScore;
    }

    public void setLetterScore(LetterScore newScore) {
        letterScore = newScore;
    }
}
