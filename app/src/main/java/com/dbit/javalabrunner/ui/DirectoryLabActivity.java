package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.models.ContractStaff;
import com.dbit.javalabrunner.models.Staff;
import com.dbit.javalabrunner.models.Student;
import com.dbit.javalabrunner.models.TeachingStaff;
import com.dbit.javalabrunner.models.TechnicalStaff;
import java.util.ArrayList;

import com.google.android.material.appbar.MaterialToolbar;

public class DirectoryLabActivity extends AppCompatActivity {
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Staff> staffList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_directory_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        // Pre-populate sample records (Labs #2 & #4)
        students.add(new Student("1DB25IS001", "Aarav Sharma", "ISE", "9876543210"));
        staffList.add(new TeachingStaff("T101", "Dr. Kavitha R", "9845011122", 85000, "Java & AI", 14));
        staffList.add(new TechnicalStaff("TC201", "Ramesh K", "9845022233", 45000, "Linux, Networking"));
        staffList.add(new ContractStaff("C301", "Sneha M", "9845033344", 35000, "12 Months"));

        String[] types = {"Student", "Teaching Staff", "Technical Staff", "Contract Staff"};
        Spinner spType = findViewById(R.id.spRecordType);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, types);
        typeAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        EditText etId = findViewById(R.id.etIdOrUsn);
        EditText etName = findViewById(R.id.etPersonName);
        EditText etPhone = findViewById(R.id.etPhone);
        EditText etExtra1 = findViewById(R.id.etExtra1);
        EditText etExtra2 = findViewById(R.id.etExtra2);
        EditText etExtra3 = findViewById(R.id.etExtra3);
        TextView tvList = findViewById(R.id.tvDirectoryList);

        renderRecords(tvList);

        findViewById(R.id.btnAddRecord).setOnClickListener(v -> {
            String id = etId.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String ex1 = etExtra1.getText().toString().trim();
            String ex2 = etExtra2.getText().toString().trim();
            String ex3 = etExtra3.getText().toString().trim();

            if (id.isEmpty() || name.isEmpty()) {
                tvList.setText("ID/USN and Name are required!\n\n" + buildRecordsText());
                return;
            }

            int pos = spType.getSelectedItemPosition();
            try {
                if (pos == 0) {
                    students.add(new Student(id, name, ex1.isEmpty() ? "ISE" : ex1, phone));
                } else {
                    double salary = ex1.isEmpty() ? 30000 : Double.parseDouble(ex1);
                    if (pos == 1) {
                        int pubs = ex3.isEmpty() ? 0 : Integer.parseInt(ex3);
                        staffList.add(new TeachingStaff(id, name, phone, salary, ex2, pubs));
                    } else if (pos == 2) {
                        staffList.add(new TechnicalStaff(id, name, phone, salary, ex2));
                    } else {
                        staffList.add(new ContractStaff(id, name, phone, salary, ex2));
                    }
                }
                etId.setText("");
                etName.setText("");
                etPhone.setText("");
                etExtra1.setText("");
                etExtra2.setText("");
                etExtra3.setText("");
                renderRecords(tvList);
            } catch (NumberFormatException e) {
                tvList.setText("Salary / Publications must be numeric.\n\n" + buildRecordsText());
            }
        });
    }

    private void renderRecords(TextView tv) {
        tv.setText(buildRecordsText());
    }

    private String buildRecordsText() {
        StringBuilder sb = new StringBuilder();
        sb.append("--- STUDENTS (").append(students.size()).append(") ---\n");
        for (Student s : students) {
            sb.append(s.getSummary()).append("\n\n");
        }
        sb.append("--- STAFF (Dynamic Dispatch) (").append(staffList.size()).append(") ---\n");
        for (Staff st : staffList) {
            sb.append(st.getDetails()).append("\n\n");
        }
        return sb.toString();
    }
}
