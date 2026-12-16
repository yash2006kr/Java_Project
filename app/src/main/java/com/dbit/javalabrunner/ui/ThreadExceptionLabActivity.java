package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.exceptions.DivisionByZeroException;
import com.dbit.javalabrunner.labs.MathLabs;
import com.dbit.javalabrunner.labs.MultiThreadRunner;

import com.google.android.material.appbar.MaterialToolbar;

public class ThreadExceptionLabActivity extends AppCompatActivity {
    private MultiThreadRunner threadRunner;
    private final StringBuilder logBuffer = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thread_exception_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        TextView tvLog = findViewById(R.id.tvThreadLog);

        threadRunner = new MultiThreadRunner(new MultiThreadRunner.Listener() {
            @Override
            public void onLog(String line) {
                runOnUiThread(() -> {
                    logBuffer.append(line).append("\n");
                    if (logBuffer.length() > 3000) {
                        logBuffer.delete(0, logBuffer.length() - 2500);
                    }
                    tvLog.setText(logBuffer.toString());
                });
            }

            @Override
            public void onStateChanged(boolean running) {
                runOnUiThread(() -> {
                    if (running) {
                        logBuffer.setLength(0);
                        tvLog.setText("Threads started...\n");
                    } else {
                        logBuffer.append("--- Threads Stopped ---\n");
                        tvLog.setText(logBuffer.toString());
                    }
                });
            }
        });

        findViewById(R.id.btnStartThreads).setOnClickListener(v -> threadRunner.start());
        findViewById(R.id.btnStopThreads).setOnClickListener(v -> threadRunner.stop());

        EditText etA = findViewById(R.id.etDividend);
        EditText etB = findViewById(R.id.etDivisor);
        TextView tvDivide = findViewById(R.id.tvDivideResult);

        findViewById(R.id.btnDivide).setOnClickListener(v -> {
            try {
                int a = Integer.parseInt(etA.getText().toString().trim());
                int b = Integer.parseInt(etB.getText().toString().trim());
                int res = MathLabs.safeDivide(a, b);
                tvDivide.setText(a + " / " + b + " = " + res);
            } catch (DivisionByZeroException e) {
                tvDivide.setText("Caught Custom Exception:\n" + e.getMessage()
                        + "\nChained Cause: " + (e.getCause() != null ? e.getCause().getMessage() : "None"));
            } catch (NumberFormatException e) {
                tvDivide.setText("Please enter valid integers for a and b.");
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (threadRunner != null) {
            threadRunner.stop();
        }
    }
}
