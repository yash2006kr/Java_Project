package com.dbit.quizmaster.models;

import java.io.Serializable;
import java.util.List;

public class QuizQuestion implements Serializable {
    private final String question;
    private final List<String> options;
    private final int correctIndex;
    private final String explanation;
    private final String source;
    private int userSelectedIndex = -1;

    public QuizQuestion(String question, List<String> options, int correctIndex, String explanation, String source) {
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.source = source;
    }

    public String getQuestion() { return question; }
    public List<String> getOptions() { return options; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }
    public String getSource() { return source; }

    public int getUserSelectedIndex() { return userSelectedIndex; }
    public void setUserSelectedIndex(int userSelectedIndex) { this.userSelectedIndex = userSelectedIndex; }

    public boolean isCorrect() {
        return userSelectedIndex == correctIndex;
    }
}
