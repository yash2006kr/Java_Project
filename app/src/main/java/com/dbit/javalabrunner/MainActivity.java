package com.dbit.javalabrunner;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.ui.ConverterLabActivity;
import com.dbit.javalabrunner.ui.DirectoryLabActivity;
import com.dbit.javalabrunner.ui.MathLabActivity;
import com.dbit.javalabrunner.ui.ResumeLabActivity;
import com.dbit.javalabrunner.ui.StringListLabActivity;
import com.dbit.javalabrunner.ui.ThreadExceptionLabActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        findViewById(R.id.cardMathLab).setOnClickListener(v ->
                startActivity(new Intent(this, MathLabActivity.class)));

        findViewById(R.id.cardConverterLab).setOnClickListener(v ->
                startActivity(new Intent(this, ConverterLabActivity.class)));

        findViewById(R.id.cardDirectoryLab).setOnClickListener(v ->
                startActivity(new Intent(this, DirectoryLabActivity.class)));

        findViewById(R.id.cardResumeLab).setOnClickListener(v ->
                startActivity(new Intent(this, ResumeLabActivity.class)));

        findViewById(R.id.cardStringLab).setOnClickListener(v ->
                startActivity(new Intent(this, StringListLabActivity.class)));

        findViewById(R.id.cardThreadExceptionLab).setOnClickListener(v ->
                startActivity(new Intent(this, ThreadExceptionLabActivity.class)));
    }
}
