package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.labs.StringListManager;
import java.util.List;

import com.google.android.material.appbar.MaterialToolbar;

public class StringListLabActivity extends AppCompatActivity {
    private final StringListManager manager = new StringListManager();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_string_list_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        EditText etValue = findViewById(R.id.etStringValue);
        EditText etIndex = findViewById(R.id.etStringIndex);
        TextView tvStatus = findViewById(R.id.tvStringStatus);
        TextView tvList = findViewById(R.id.tvStringList);

        refreshList(tvList);

        findViewById(R.id.btnAppend).setOnClickListener(v -> {
            String val = etValue.getText().toString().trim();
            if (val.isEmpty()) {
                tvStatus.setText("Enter a string to append.");
                return;
            }
            manager.append(val);
            tvStatus.setText("Appended: \"" + val + "\"");
            etValue.setText("");
            refreshList(tvList);
        });

        findViewById(R.id.btnInsert).setOnClickListener(v -> {
            String val = etValue.getText().toString().trim();
            String idxStr = etIndex.getText().toString().trim();
            if (val.isEmpty() || idxStr.isEmpty()) {
                tvStatus.setText("Enter both string and index.");
                return;
            }
            try {
                int idx = Integer.parseInt(idxStr);
                manager.insertAt(idx, val);
                tvStatus.setText("Inserted \"" + val + "\" at index " + idx);
                etValue.setText("");
                refreshList(tvList);
            } catch (Exception e) {
                tvStatus.setText("Error: " + e.getMessage());
            }
        });

        findViewById(R.id.btnSearch).setOnClickListener(v -> {
            String val = etValue.getText().toString().trim();
            if (val.isEmpty()) {
                tvStatus.setText("Enter a string to search.");
                return;
            }
            int idx = manager.search(val);
            tvStatus.setText(idx >= 0
                    ? "Found \"" + val + "\" at index " + idx
                    : "\"" + val + "\" not found in ArrayList.");
        });

        findViewById(R.id.btnPrefix).setOnClickListener(v -> {
            String val = etValue.getText().toString().trim();
            if (val.isEmpty()) {
                tvStatus.setText("Enter a starting letter.");
                return;
            }
            char ch = val.charAt(0);
            List<String> matches = manager.listStartingWith(ch);
            tvStatus.setText("Starts with '" + ch + "': " + (matches.isEmpty() ? "None" : matches.toString()));
        });
    }

    private void refreshList(TextView tvList) {
        List<String> items = manager.getAll();
        StringBuilder sb = new StringBuilder("ArrayList (" + items.size() + " items):\n");
        for (int i = 0; i < items.size(); i++) {
            sb.append("[").append(i).append("] ").append(items.get(i)).append("\n");
        }
        tvList.setText(sb.toString());
    }
}
