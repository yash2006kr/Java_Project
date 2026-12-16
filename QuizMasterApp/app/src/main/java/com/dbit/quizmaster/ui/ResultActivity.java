package com.dbit.quizmaster.ui;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.dbit.quizmaster.R;
import com.dbit.quizmaster.data.QuizStatsDbHelper;
import com.dbit.quizmaster.models.QuizConfig;
import com.dbit.quizmaster.models.QuizQuestion;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import java.util.ArrayList;
import java.util.List;

public class ResultActivity extends AppCompatActivity {

    @SuppressWarnings("unchecked")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        QuizConfig config = (QuizConfig) getIntent().getSerializableExtra("config");
        ArrayList<QuizQuestion> questions = (ArrayList<QuizQuestion>) getIntent().getSerializableExtra("questions");
        String topicSummary = getIntent().getStringExtra("summary");
        String sourceNote = getIntent().getStringExtra("source");
        int elapsedSec = getIntent().getIntExtra("elapsedSec", 1);

        if (config == null || questions == null || questions.isEmpty()) {
            finish();
            return;
        }

        MaterialToolbar toolbar = findViewById(R.id.resultToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        int correctCount = 0;
        for (QuizQuestion q : questions) {
            if (q.isCorrect()) correctCount++;
        }
        int total = questions.size();
        int percent = Math.round((correctCount * 100f) / total);
        int xpEarned = correctCount * 10 + (percent >= 80 ? 20 : 0);

        // Persist attempt to SQLite stats DB
        QuizStatsDbHelper db = new QuizStatsDbHelper(this);
        db.recordAttempt(config.getTopic(), config.getDifficulty(), total, correctCount, elapsedSec, xpEarned);

        TextView tvBadge = findViewById(R.id.tvResultBadge);
        TextView tvScoreBig = findViewById(R.id.tvScoreBig);
        TextView tvResultMeta = findViewById(R.id.tvResultMeta);
        TextView tvSummaryHeader = findViewById(R.id.tvSummaryHeader);
        TextView tvTopicSummary = findViewById(R.id.tvTopicSummary);
        LinearLayout reviewContainer = findViewById(R.id.reviewContainer);

        if (percent >= 80) tvBadge.setText("Quiz Master!");
        else if (percent >= 50) tvBadge.setText("Good Effort!");
        else tvBadge.setText("Keep Practicing!");

        tvScoreBig.setText(correctCount + " / " + total + " (" + percent + "%)");
        tvResultMeta.setText("Time: " + elapsedSec + "s • +" + xpEarned + " XP Earned");

        tvSummaryHeader.setText("Online Brief: " + config.getTopic() + " (" + sourceNote + ")");
        tvTopicSummary.setText(topicSummary);

        for (int i = 0; i < total; i++) {
            QuizQuestion q = questions.get(i);
            MaterialCardView card = new MaterialCardView(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = dpToPx(10);
            card.setLayoutParams(lp);
            card.setRadius(dpToPx(12));
            card.setStrokeWidth(dpToPx(1));
            card.setCardBackgroundColor(ContextCompat.getColor(this,
                    q.isCorrect() ? R.color.correct_bg : R.color.wrong_bg));
            card.setStrokeColor(ContextCompat.getColor(this,
                    q.isCorrect() ? R.color.correct_stroke : R.color.wrong_stroke));

            LinearLayout inner = new LinearLayout(this);
            inner.setOrientation(LinearLayout.VERTICAL);
            inner.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));

            TextView tvQ = new TextView(this);
            tvQ.setText("Q" + (i + 1) + ". " + q.getQuestion());
            tvQ.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tvQ.setTextSize(14);
            tvQ.setTypeface(null, android.graphics.Typeface.BOLD);

            List<String> opts = q.getOptions();
            String userAns = q.getUserSelectedIndex() >= 0 && q.getUserSelectedIndex() < opts.size()
                    ? opts.get(q.getUserSelectedIndex()) : "Timed out / Unanswered";
            String corrAns = opts.get(q.getCorrectIndex());

            TextView tvAns = new TextView(this);
            tvAns.setPadding(0, dpToPx(6), 0, 0);
            tvAns.setText("Your Answer: " + userAns + "\nCorrect Answer: " + corrAns);
            tvAns.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tvAns.setTextSize(13);

            inner.addView(tvQ);
            inner.addView(tvAns);
            card.addView(inner);
            reviewContainer.addView(card);
        }

        findViewById(R.id.btnBackHome).setOnClickListener(v -> finish());
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
