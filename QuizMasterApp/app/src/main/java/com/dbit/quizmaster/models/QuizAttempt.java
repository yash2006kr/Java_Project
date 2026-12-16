package com.dbit.quizmaster.models;

public class QuizAttempt {
    private final long id;
    private final String topic;
    private final String difficulty;
    private final int totalQuestions;
    private final int correctCount;
    private final int timeTakenSeconds;
    private final int xpEarned;
    private final long timestamp;

    public QuizAttempt(long id, String topic, String difficulty, int totalQuestions,
                       int correctCount, int timeTakenSeconds, int xpEarned, long timestamp) {
        this.id = id;
        this.topic = topic;
        this.difficulty = difficulty;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.timeTakenSeconds = timeTakenSeconds;
        this.xpEarned = xpEarned;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public String getTopic() { return topic; }
    public String getDifficulty() { return difficulty; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getCorrectCount() { return correctCount; }
    public int getTimeTakenSeconds() { return timeTakenSeconds; }
    public int getXpEarned() { return xpEarned; }
    public long getTimestamp() { return timestamp; }

    public int getAccuracyPercent() {
        return totalQuestions == 0 ? 0 : Math.round((correctCount * 100f) / totalQuestions);
    }
}
