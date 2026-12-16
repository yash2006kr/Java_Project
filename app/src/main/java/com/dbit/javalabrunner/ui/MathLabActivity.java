package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.labs.MathLabs;

import com.google.android.material.appbar.MaterialToolbar;

public class MathLabActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_math_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        EditText etA = findViewById(R.id.etA);
        EditText etB = findViewById(R.id.etB);
        EditText etC = findViewById(R.id.etC);
        TextView tvQuad = findViewById(R.id.tvQuadraticResult);

        findViewById(R.id.btnSolveQuadratic).setOnClickListener(v -> {
            try {
                double a = Double.parseDouble(etA.getText().toString().trim());
                double b = Double.parseDouble(etB.getText().toString().trim());
                double c = Double.parseDouble(etC.getText().toString().trim());
                tvQuad.setText(MathLabs.solveQuadratic(a, b, c));
            } catch (NumberFormatException e) {
                tvQuad.setText("Please enter valid numbers for a, b, and c.");
            }
        });

        EditText etPrime = findViewById(R.id.etPrimeInput);
        TextView tvPrime = findViewById(R.id.tvPrimeResult);

        findViewById(R.id.btnCheckPrime).setOnClickListener(v -> {
            try {
                int n = Integer.parseInt(etPrime.getText().toString().trim());
                boolean prime = MathLabs.isPrime(n);
                tvPrime.setText(n + (prime ? " is a PRIME number." : " is NOT a prime number."));
            } catch (NumberFormatException e) {
                tvPrime.setText("Please enter a valid integer.");
            }
        });

        EditText etV1 = findViewById(R.id.etOverloadVal1);
        EditText etV2 = findViewById(R.id.etOverloadVal2);
        TextView tvOverload = findViewById(R.id.tvOverloadResult);

        findViewById(R.id.btnRunOverload).setOnClickListener(v -> {
            try {
                double v1 = Double.parseDouble(etV1.getText().toString().trim());
                String v2Text = etV2.getText().toString().trim();
                StringBuilder sb = new StringBuilder();
                sb.append("area(int side) [Square]: ").append(String.format("%.2f", MathLabs.area((int) v1))).append("\n");
                sb.append("area(double radius) [Circle]: ").append(String.format("%.2f", MathLabs.area(v1))).append("\n");
                if (!v2Text.isEmpty()) {
                    double v2 = Double.parseDouble(v2Text);
                    sb.append("area(double l, double w) [Rectangle]: ").append(String.format("%.2f", MathLabs.area(v1, v2)));
                }
                tvOverload.setText(sb.toString());
            } catch (NumberFormatException e) {
                tvOverload.setText("Please enter a valid number in the first field.");
            }
        });
    }
}
