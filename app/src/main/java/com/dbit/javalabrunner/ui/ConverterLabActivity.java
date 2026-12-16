package com.dbit.javalabrunner.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.dbit.javalabrunner.R;
import com.dbit.javalabrunner.converters.CurrencyConverter;
import com.dbit.javalabrunner.converters.DistanceConverter;
import com.dbit.javalabrunner.converters.TimeConverter;

import com.google.android.material.appbar.MaterialToolbar;

public class ConverterLabActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_converter_lab);
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());

        String[] options = {
                "USD to INR", "INR to USD",
                "EUR to INR", "INR to EUR",
                "JPY to INR", "INR to JPY",
                "Meters to KM", "KM to Meters",
                "Miles to KM", "KM to Miles",
                "Hours to Minutes", "Minutes to Hours",
                "Hours to Seconds", "Seconds to Hours"
        };

        Spinner spinner = findViewById(R.id.spConversionType);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, options);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinner.setAdapter(adapter);

        EditText etValue = findViewById(R.id.etConvertValue);
        TextView tvResult = findViewById(R.id.tvConvertResult);

        findViewById(R.id.btnConvert).setOnClickListener(v -> {
            try {
                double val = Double.parseDouble(etValue.getText().toString().trim());
                int pos = spinner.getSelectedItemPosition();
                double out;
                String unit;
                switch (pos) {
                    case 0: out = CurrencyConverter.dollarToInr(val); unit = "INR"; break;
                    case 1: out = CurrencyConverter.inrToDollar(val); unit = "USD"; break;
                    case 2: out = CurrencyConverter.euroToInr(val); unit = "INR"; break;
                    case 3: out = CurrencyConverter.inrToEuro(val); unit = "EUR"; break;
                    case 4: out = CurrencyConverter.yenToInr(val); unit = "INR"; break;
                    case 5: out = CurrencyConverter.inrToYen(val); unit = "JPY"; break;
                    case 6: out = DistanceConverter.metersToKm(val); unit = "KM"; break;
                    case 7: out = DistanceConverter.kmToMeters(val); unit = "Meters"; break;
                    case 8: out = DistanceConverter.milesToKm(val); unit = "KM"; break;
                    case 9: out = DistanceConverter.kmToMiles(val); unit = "Miles"; break;
                    case 10: out = TimeConverter.hoursToMinutes(val); unit = "Minutes"; break;
                    case 11: out = TimeConverter.minutesToHours(val); unit = "Hours"; break;
                    case 12: out = TimeConverter.hoursToSeconds(val); unit = "Seconds"; break;
                    default: out = TimeConverter.secondsToHours(val); unit = "Hours"; break;
                }
                tvResult.setText(String.format("Result: %.4f %s", out, unit));
            } catch (NumberFormatException e) {
                tvResult.setText("Please enter a valid number.");
            }
        });
    }
}
