package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.exceptions.InvalidInputException;
import com.dbit.javalabrunner.models.Resume;
import com.dbit.javalabrunner.models.Student;
import com.dbit.javalabrunner.models.Teacher;

import com.google.android.material.appbar.MaterialToolbar;

public class ResumeLabActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resume_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        String[] roles = {"Student Resume", "Teacher Resume"};
        Spinner spRole = findViewById(R.id.spResumeRole);
        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, roles);
        roleAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spRole.setAdapter(roleAdapter);

        EditText etF1 = findViewById(R.id.etResumeField1);
        EditText etF2 = findViewById(R.id.etResumeField2);
        EditText etF3 = findViewById(R.id.etResumeField3);
        EditText etF4 = findViewById(R.id.etResumeField4);
        TextView tvOut = findViewById(R.id.tvResumeOutput);

        findViewById(R.id.btnGenerateResume).setOnClickListener(v -> {
            try {
                String f1 = requireNonEmpty(etF1.getText().toString(), "Name / Personal Info");
                String f2 = requireNonEmpty(etF2.getText().toString(), "USN / Qualification");
                String f3 = requireNonEmpty(etF3.getText().toString(), "Result / Experience");
                String f4 = requireNonEmpty(etF4.getText().toString(), "Discipline / Achievements");

                Resume resume;
                if (spRole.getSelectedItemPosition() == 0) {
                    resume = new Student(f2, f1, f4, "N/A", f3, f4);
                } else {
                    resume = new Teacher(f1, f2, f3, f4);
                }
                tvOut.setText(resume.biodata());
            } catch (InvalidInputException e) {
                tvOut.setText("Validation Error: " + e.getMessage());
            }
        });
    }

    private String requireNonEmpty(String val, String fieldName) throws InvalidInputException {
        if (val == null || val.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        return val.trim();
    }
}
