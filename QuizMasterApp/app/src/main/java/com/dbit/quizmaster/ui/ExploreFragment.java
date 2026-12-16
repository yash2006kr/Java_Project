package com.dbit.quizmaster.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.dbit.quizmaster.R;
import com.dbit.quizmaster.models.QuizConfig;
import com.dbit.quizmaster.models.QuizQuestion;
import com.dbit.quizmaster.network.OnlineQuizFetcher;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import java.util.ArrayList;
import java.util.List;

public class ExploreFragment extends Fragment {

    private EditText etSearchTopic;
    private ChipGroup cgCount, cgDifficulty, cgType, cgTimer;
    private MaterialButton btnStart;
    private View layoutLoading;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_explore, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etSearchTopic = view.findViewById(R.id.etSearchTopic);
        cgCount = view.findViewById(R.id.chipGroupCount);
        cgDifficulty = view.findViewById(R.id.chipGroupDifficulty);
        cgType = view.findViewById(R.id.chipGroupType);
        cgTimer = view.findViewById(R.id.chipGroupTimer);
        btnStart = view.findViewById(R.id.btnStartQuiz);
        layoutLoading = view.findViewById(R.id.layoutLoading);

        int[] trendingIds = {
                R.id.chipTopicJava, R.id.chipTopicComputers, R.id.chipTopicSpace,
                R.id.chipTopicHistory, R.id.chipTopicScience, R.id.chipTopicAI
        };
        for (int id : trendingIds) {
            Chip chip = view.findViewById(id);
            chip.setOnClickListener(v -> etSearchTopic.setText(chip.getText().toString()));
        }

        btnStart.setOnClickListener(v -> startOnlineQuiz());
    }

    private void startOnlineQuiz() {
        String topic = etSearchTopic.getText().toString().trim();
        if (topic.isEmpty()) {
            etSearchTopic.setError("Enter any topic to search online");
            return;
        }

        int count = getSelectedCount();
        String difficulty = getSelectedDifficulty();
        String type = getSelectedType();
        int timerSec = getSelectedTimer();

        QuizConfig config = new QuizConfig(topic, count, difficulty, type, timerSec);

        setLoading(true);
        OnlineQuizFetcher.fetchQuiz(config, new OnlineQuizFetcher.Callback() {
            @Override
            public void onSuccess(List<QuizQuestion> questions, String topicSummary, String sourceNote) {
                if (!isAdded()) return;
                setLoading(false);
                Intent intent = new Intent(requireContext(), QuizActivity.class);
                intent.putExtra("config", config);
                intent.putExtra("questions", new ArrayList<>(questions));
                intent.putExtra("summary", topicSummary);
                intent.putExtra("source", sourceNote);
                startActivity(intent);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                setLoading(false);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        btnStart.setEnabled(!loading);
        layoutLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private int getSelectedCount() {
        int id = cgCount.getCheckedChipId();
        if (id == R.id.chipQ10) return 10;
        if (id == R.id.chipQ15) return 15;
        if (id == R.id.chipQ20) return 20;
        return 5;
    }

    private String getSelectedDifficulty() {
        int id = cgDifficulty.getCheckedChipId();
        if (id == R.id.chipDiffEasy) return "easy";
        if (id == R.id.chipDiffHard) return "hard";
        if (id == R.id.chipDiffMixed) return "mixed";
        return "medium";
    }

    private String getSelectedType() {
        int id = cgType.getCheckedChipId();
        if (id == R.id.chipTypeMcq) return "multiple";
        if (id == R.id.chipTypeTf) return "boolean";
        return "mixed";
    }

    private int getSelectedTimer() {
        int id = cgTimer.getCheckedChipId();
        if (id == R.id.chipTimerOff) return 0;
        if (id == R.id.chipTimer15) return 15;
        if (id == R.id.chipTimer60) return 60;
        return 30;
    }
}
