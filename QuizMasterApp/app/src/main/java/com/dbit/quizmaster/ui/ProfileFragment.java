package com.dbit.quizmaster.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dbit.quizmaster.R;
import com.dbit.quizmaster.data.QuizStatsDbHelper;
import com.dbit.quizmaster.models.QuizAttempt;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private QuizStatsDbHelper dbHelper;
    private TextView tvAvatar, tvName, tvLevel, tvQuizzes, tvAccuracy, tvBest, tvQuestions;
    private TextView tvBreakdown, tvHistory;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        dbHelper = new QuizStatsDbHelper(requireContext());

        tvAvatar = view.findViewById(R.id.tvAvatar);
        tvName = view.findViewById(R.id.tvProfileName);
        tvLevel = view.findViewById(R.id.tvProfileLevel);
        tvQuizzes = view.findViewById(R.id.tvStatQuizzes);
        tvAccuracy = view.findViewById(R.id.tvStatAccuracy);
        tvBest = view.findViewById(R.id.tvStatBest);
        tvQuestions = view.findViewById(R.id.tvStatQuestions);
        tvBreakdown = view.findViewById(R.id.tvPerformanceBreakdown);
        tvHistory = view.findViewById(R.id.tvRecentHistory);

        view.findViewById(R.id.btnEditName).setOnClickListener(v -> showEditNameDialog());
        view.findViewById(R.id.btnResetStats).setOnClickListener(v -> showResetDialog());

        refreshStats();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (dbHelper != null) {
            refreshStats();
        }
    }

    private void refreshStats() {
        String name = dbHelper.getUserName();
        tvName.setText(name);
        tvAvatar.setText(buildInitials(name));

        QuizStatsDbHelper.UserStats stats = dbHelper.getUserStats();
        tvLevel.setText("Level " + stats.level + " • " + stats.totalXp + " XP");
        tvQuizzes.setText(String.valueOf(stats.totalQuizzes));
        tvAccuracy.setText(stats.overallAccuracy + "%");
        tvBest.setText(stats.bestScorePercent + "%");
        tvQuestions.setText(String.valueOf(stats.totalQuestions));

        if (stats.totalQuizzes == 0) {
            tvBreakdown.setText("Play your first online quiz to unlock accuracy insights!");
            tvHistory.setText("No quizzes attempted yet.");
            return;
        }

        StringBuilder sbBreak = new StringBuilder();
        sbBreak.append("• Most Played Topic: ").append(stats.favoriteTopic).append("\n");
        sbBreak.append("• Total Correct Answers: ").append(stats.totalCorrect)
                .append(" / ").append(stats.totalQuestions).append("\n");
        sbBreak.append("• Accuracy by Difficulty:\n");
        for (Map.Entry<String, Integer> e : stats.difficultyAccuracy.entrySet()) {
            String d = e.getKey().substring(0, 1).toUpperCase(Locale.ROOT) + e.getKey().substring(1);
            sbBreak.append("   - ").append(d).append(": ").append(e.getValue()).append("%\n");
        }
        tvBreakdown.setText(sbBreak.toString().trim());

        List<QuizAttempt> recent = dbHelper.getRecentAttempts(8);
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault());
        StringBuilder sbHist = new StringBuilder();
        for (QuizAttempt a : recent) {
            sbHist.append("• ").append(a.getTopic())
                    .append(" [").append(a.getDifficulty().toUpperCase(Locale.ROOT)).append("]\n")
                    .append("  Score: ").append(a.getCorrectCount()).append("/").append(a.getTotalQuestions())
                    .append(" (").append(a.getAccuracyPercent()).append("%)")
                    .append(" • +").append(a.getXpEarned()).append(" XP")
                    .append(" • ").append(sdf.format(new Date(a.getTimestamp())))
                    .append("\n\n");
        }
        tvHistory.setText(sbHist.toString().trim());
    }

    private String buildInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length >= 2) {
            return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase(Locale.ROOT);
        }
        return name.length() >= 2
                ? name.substring(0, 2).toUpperCase(Locale.ROOT)
                : name.toUpperCase(Locale.ROOT);
    }

    private void showEditNameDialog() {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setText(dbHelper.getUserName());
        new AlertDialog.Builder(requireContext())
                .setTitle("Update Display Name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    dbHelper.setUserName(input.getText().toString());
                    refreshStats();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showResetDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reset All Stats?")
                .setMessage("This will clear your quiz history, accuracy stats, and XP.")
                .setPositiveButton("Reset", (d, w) -> {
                    dbHelper.clearAllStats();
                    refreshStats();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
