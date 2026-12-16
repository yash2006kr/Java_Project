package com.dbit.quizmaster.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.dbit.quizmaster.R;
import com.dbit.quizmaster.models.QuizConfig;
import com.dbit.quizmaster.models.QuizQuestion;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private QuizConfig config;
    private ArrayList<QuizQuestion> questions;
    private String topicSummary;
    private String sourceNote;

    private int currentIndex = 0;
    private boolean answeredCurrent = false;
    private CountDownTimer timer;
    private long quizStartTimeMs;

    private TextView tvCounter, tvTimer, tvSourceTag, tvQuestion, tvFeedbackTitle, tvExplanation;
    private LinearProgressIndicator progressBar;
    private LinearLayout optionsContainer;
    private MaterialCardView cardExplanation;
    private MaterialButton btnNext;

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        config = (QuizConfig) getIntent().getSerializableExtra("config");
        questions = (ArrayList<QuizQuestion>) getIntent().getSerializableExtra("questions");
        topicSummary = getIntent().getStringExtra("summary");
        sourceNote = getIntent().getStringExtra("source");

        if (config == null || questions == null || questions.isEmpty()) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.quizToolbar);
        toolbar.setTitle(config.getTopic());
        toolbar.setNavigationOnClickListener(v -> finish());

        tvCounter = findViewById(R.id.tvQuestionCounter);
        tvTimer = findViewById(R.id.tvTimerBadge);
        tvSourceTag = findViewById(R.id.tvSourceTag);
        tvQuestion = findViewById(R.id.tvQuestionText);
        tvFeedbackTitle = findViewById(R.id.tvFeedbackTitle);
        tvExplanation = findViewById(R.id.tvExplanation);
        progressBar = findViewById(R.id.quizProgressBar);
        optionsContainer = findViewById(R.id.optionsContainer);
        cardExplanation = findViewById(R.id.cardExplanation);
        btnNext = findViewById(R.id.btnNextQuestion);

        quizStartTimeMs = System.currentTimeMillis();
        btnNext.setOnClickListener(v -> {
            if (currentIndex < questions.size() - 1) {
                currentIndex++;
                showQuestion();
            } else {
                finishQuiz();
            }
        });

        showQuestion();
    }

    private void showQuestion() {
        cancelTimer();
        answeredCurrent = false;
        cardExplanation.setVisibility(View.GONE);
        btnNext.setVisibility(View.GONE);

        QuizQuestion q = questions.get(currentIndex);
        int total = questions.size();

        tvCounter.setText("Question " + (currentIndex + 1) + " of " + total);
        progressBar.setMax(total);
        progressBar.setProgress(currentIndex + 1);
        tvSourceTag.setText(q.getSource());
        tvQuestion.setText(q.getQuestion());

        optionsContainer.removeAllViews();
        List<String> opts = q.getOptions();
        String[] prefixes = {"A. ", "B. ", "C. ", "D. "};

        for (int i = 0; i < opts.size(); i++) {
            final int optionIdx = i;
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dpToPx(10);
            card.setLayoutParams(lp);
            card.setRadius(dpToPx(12));
            card.setStrokeWidth(dpToPx(1));
            card.setStrokeColor(ContextCompat.getColor(this, R.color.card_stroke));
            card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_bg));
            card.setClickable(true);
            card.setFocusable(true);

            TextView tvOpt = new TextView(this);
            tvOpt.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
            String prefix = i < prefixes.length ? prefixes[i] : "";
            tvOpt.setText(prefix + opts.get(i));
            tvOpt.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tvOpt.setTextSize(15);

            card.addView(tvOpt);
            card.setOnClickListener(v -> onOptionSelected(optionIdx));
            optionsContainer.addView(card);
        }

        if (config.getTimerSeconds() > 0) {
            tvTimer.setVisibility(View.VISIBLE);
            startTimer(config.getTimerSeconds());
        } else {
            tvTimer.setVisibility(View.GONE);
        }
    }

    private void onOptionSelected(int selectedIdx) {
        if (answeredCurrent) return;
        answeredCurrent = true;
        cancelTimer();

        QuizQuestion q = questions.get(currentIndex);
        q.setUserSelectedIndex(selectedIdx);

        highlightOptions(q.getCorrectIndex(), selectedIdx);

        if (selectedIdx == q.getCorrectIndex()) {
            tvFeedbackTitle.setText("Correct!");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.correct_stroke));
        } else if (selectedIdx == -1) {
            tvFeedbackTitle.setText("Time's Up!");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.wrong_stroke));
        } else {
            tvFeedbackTitle.setText("Incorrect");
            tvFeedbackTitle.setTextColor(ContextCompat.getColor(this, R.color.wrong_stroke));
        }

        tvExplanation.setText(q.getExplanation());
        cardExplanation.setVisibility(View.VISIBLE);

        btnNext.setText(currentIndex < questions.size() - 1 ? "Next Question" : "Finish & View Results");
        btnNext.setVisibility(View.VISIBLE);
    }

    private void highlightOptions(int correctIdx, int selectedIdx) {
        int count = optionsContainer.getChildCount();
        for (int i = 0; i < count; i++) {
            MaterialCardView card = (MaterialCardView) optionsContainer.getChildAt(i);
            card.setClickable(false);
            if (i == correctIdx) {
                card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.correct_bg));
                card.setStrokeColor(ContextCompat.getColor(this, R.color.correct_stroke));
                card.setStrokeWidth(dpToPx(2));
            } else if (i == selectedIdx) {
                card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.wrong_bg));
                card.setStrokeColor(ContextCompat.getColor(this, R.color.wrong_stroke));
                card.setStrokeWidth(dpToPx(2));
            }
        }
    }

    private void startTimer(int seconds) {
        timer = new CountDownTimer(seconds * 1000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvTimer.setText((millisUntilFinished / 1000 + 1) + "s");
            }

            @Override
            public void onFinish() {
                tvTimer.setText("0s");
                onOptionSelected(-1);
            }
        }.start();
    }

    private void cancelTimer() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
    }

    private void finishQuiz() {
        cancelTimer();
        int elapsedSec = Math.max(1, (int) ((System.currentTimeMillis() - quizStartTimeMs) / 1000L));
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra("config", config);
        intent.putExtra("questions", questions);
        intent.putExtra("summary", topicSummary);
        intent.putExtra("source", sourceNote);
        intent.putExtra("elapsedSec", elapsedSec);
        startActivity(intent);
        finish();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        cancelTimer();
    }
}
