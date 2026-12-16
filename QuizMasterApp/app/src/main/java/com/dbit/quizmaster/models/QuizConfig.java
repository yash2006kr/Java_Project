package com.dbit.quizmaster.models;

import java.io.Serializable;

public class QuizConfig implements Serializable {
    private final String topic;
    private final int numQuestions;
    private final String difficulty; // easy, medium, hard, mixed
    private final String questionType; // multiple, boolean, mixed
    private final int timerSeconds; // 0 = off, 15, 30, 60

    public QuizConfig(String topic, int numQuestions, String difficulty, String questionType, int timerSeconds) {
        this.topic = topic;
        this.numQuestions = numQuestions;
        this.difficulty = difficulty;
        this.questionType = questionType;
        this.timerSeconds = timerSeconds;
    }

    public String getTopic() { return topic; }
    public int getNumQuestions() { return numQuestions; }
    public String getDifficulty() { return difficulty; }
    public String getQuestionType() { return questionType; }
    public int getTimerSeconds() { return timerSeconds; }
}
