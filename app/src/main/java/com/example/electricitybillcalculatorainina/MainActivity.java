package com.example.electricitybillcalculatorainina;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner monthSpinner;
    private EditText unitsEditText;
    private SeekBar rebateSeekBar;
    private TextView rebateValueText;
    private TextView totalChargesText;
    private TextView finalCostText;

    private Button calculateButton;
    private Button historyButton;
    private Button aboutButton;

    private DatabaseHelper dbHelper;

    private int rebatePercentage = 0;

    private String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Connect XML components
        monthSpinner = findViewById(R.id.monthSpinner);
        unitsEditText = findViewById(R.id.unitsEditText);
        rebateSeekBar = findViewById(R.id.rebateSeekBar);
        rebateValueText = findViewById(R.id.rebateValueText);
        totalChargesText = findViewById(R.id.totalChargesText);
        finalCostText = findViewById(R.id.finalCostText);

        calculateButton = findViewById(R.id.calculateButton);
        historyButton = findViewById(R.id.historyButton);
        aboutButton = findViewById(R.id.aboutButton);

        // Setup month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        monthSpinner.setAdapter(adapter);

        // Setup rebate slider
        rebateSeekBar.setMax(5);
        rebateSeekBar.setProgress(0);

        rebateSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebatePercentage = progress;
                        rebateValueText.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        // Calculate bill button
        calculateButton.setOnClickListener(v -> calculateBill());

        // History button
        historyButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });

        // About button
        aboutButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );
            startActivity(intent);
        });
    }

    private void calculateBill() {

        String unitsInput = unitsEditText.getText().toString().trim();

        // Validate empty input
        if (unitsInput.isEmpty()) {
            unitsEditText.setError("Please enter electricity usage");
            unitsEditText.requestFocus();
            return;
        }

        int units;

        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            unitsEditText.setError("Please enter a valid number");
            unitsEditText.requestFocus();
            return;
        }

        // Validate electricity usage
        if (units < 1 || units > 1000) {
            unitsEditText.setError(
                    "Electricity usage must be between 1 and 1000 kWh"
            );
            unitsEditText.requestFocus();
            return;
        }

        // Get selected month
        String selectedMonth = monthSpinner.getSelectedItem().toString();

        // Calculate electricity charges using block rates
        double totalCharges;

        if (units <= 200) {

            totalCharges = units * 0.218;

        } else if (units <= 300) {

            totalCharges =
                    (200 * 0.218) +
                            ((units - 200) * 0.334);

        } else if (units <= 600) {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            ((units - 300) * 0.516);

        } else {

            totalCharges =
                    (200 * 0.218) +
                            (100 * 0.334) +
                            (300 * 0.516) +
                            ((units - 600) * 0.546);
        }

        // Calculate rebate
        double rebateAmount =
                totalCharges * rebatePercentage / 100.0;

        double finalCost = totalCharges - rebateAmount;

        // Display calculation results
        totalChargesText.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f", totalCharges)
        );

        finalCostText.setText(
                String.format(Locale.getDefault(),
                        "RM %.2f", finalCost)
        );

        // Save bill information into SQLite database
        boolean saved = dbHelper.insertBill(
                selectedMonth,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (saved) {
            Toast.makeText(
                    MainActivity.this,
                    "Electricity bill calculated and saved successfully!",
                    Toast.LENGTH_SHORT
            ).show();
        } else {
            Toast.makeText(
                    MainActivity.this,
                    "Calculation completed, but saving failed.",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
