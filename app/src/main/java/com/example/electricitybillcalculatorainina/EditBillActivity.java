package com.example.electricitybillcalculatorainina;

import android.database.Cursor;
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

public class EditBillActivity extends AppCompatActivity {

    Spinner editMonthSpinner;
    EditText editUnits;
    SeekBar editRebateSeekBar;
    TextView editRebateValue;
    Button updateBillButton;

    DatabaseHelper dbHelper;
    int billId;
    int rebatePercentage = 0;

    String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        editMonthSpinner = findViewById(R.id.editMonthSpinner);
        editUnits = findViewById(R.id.editUnits);
        editRebateSeekBar = findViewById(R.id.editRebateSeekBar);
        editRebateValue = findViewById(R.id.editRebateValue);
        updateBillButton = findViewById(R.id.updateBillButton);

        dbHelper = new DatabaseHelper(this);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        editMonthSpinner.setAdapter(adapter);

        billId = getIntent().getIntExtra("bill_id", -1);

        loadExistingBill();

        editRebateSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        rebatePercentage = progress;
                        editRebateValue.setText("Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );

        updateBillButton.setOnClickListener(v -> updateBill());
    }

    private void loadExistingBill() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));

                    for (int i = 0; i < months.length; i++) {
                        if (months[i].equals(month)) {
                            editMonthSpinner.setSelection(i);
                            break;
                        }
                    }

                    editUnits.setText(String.valueOf(units));
                    editRebateSeekBar.setProgress(rebate);
                    editRebateValue.setText("Rebate: " + rebate + "%");
                    rebatePercentage = rebate;
                }
            } finally {
                cursor.close();
            }
        }
    }

    private void updateBill() {

        String unitsText = editUnits.getText().toString().trim();

        if (unitsText.isEmpty()) {
            editUnits.setError("Please enter electricity units");
            return;
        }

        int units = Integer.parseInt(unitsText);

        if (units < 1 || units > 1000) {
            editUnits.setError("Enter between 1 and 1000 kWh");
            return;
        }

        double totalCharges = 0;

        if (units <= 200) {
            totalCharges = units * 0.218;
        } else if (units <= 300) {
            totalCharges = (200 * 0.218)
                    + ((units - 200) * 0.334);
        } else if (units <= 600) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((units - 300) * 0.516);
        } else if (units <= 900) {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((units - 600) * 0.546);
        } else {
            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + (300 * 0.546)
                    + ((units - 900) * 0.546);
        }

        double finalCost = totalCharges
                - (totalCharges * rebatePercentage / 100.0);

        String selectedMonth = editMonthSpinner.getSelectedItem().toString();

        boolean updated = dbHelper.updateBill(
                billId,
                selectedMonth,
                units,
                totalCharges,
                rebatePercentage,
                finalCost
        );

        if (updated) {
            Toast.makeText(this, "Bill updated successfully",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Unable to update bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
