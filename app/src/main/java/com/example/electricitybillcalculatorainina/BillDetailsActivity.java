package com.example.electricitybillcalculatorainina;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailsActivity extends AppCompatActivity {

    TextView detailMonth, detailUnits, detailTotal;
    TextView detailRebate, detailFinalCost;

    Button editButton, deleteButton;

    DatabaseHelper dbHelper;
    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_details);

        // Connect XML components
        detailMonth = findViewById(R.id.detailMonth);
        detailUnits = findViewById(R.id.detailUnits);
        detailTotal = findViewById(R.id.detailTotal);
        detailRebate = findViewById(R.id.detailRebate);
        detailFinalCost = findViewById(R.id.detailFinalCost);

        editButton = findViewById(R.id.editButton);
        deleteButton = findViewById(R.id.deleteButton);

        // Initialise database
        dbHelper = new DatabaseHelper(this);

        // Get selected bill ID
        billId = getIntent().getIntExtra("bill_id", -1);

        // Edit Bill button
        editButton.setOnClickListener(v -> {

            Intent intent = new Intent(
                    BillDetailsActivity.this,
                    EditBillActivity.class
            );

            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        // Delete Bill button
        deleteButton.setOnClickListener(v -> {

            boolean deleted = dbHelper.deleteBill(billId);

            if (deleted) {
                Toast.makeText(
                        this,
                        "Bill deleted successfully",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {
                Toast.makeText(
                        this,
                        "Failed to delete bill",
                        Toast.LENGTH_SHORT
                ).show();
            }
        });
    }

    // Automatically refresh details when returning from Edit page
    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }

    // Load bill information from SQLite database
    private void loadBillDetails() {

        Cursor cursor = dbHelper.getBillById(billId);

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH));

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_UNITS));

                    double total = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_TOTAL));

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_REBATE));

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL));

                    detailMonth.setText("Month: " + month);

                    detailUnits.setText(
                            "Units Used: " + units + " kWh");

                    detailTotal.setText(String.format(
                            Locale.US,
                            "Total Charges: RM %.2f",
                            total
                    ));

                    detailRebate.setText(
                            "Rebate: " + rebate + "%");

                    detailFinalCost.setText(String.format(
                            Locale.US,
                            "Final Cost: RM %.2f",
                            finalCost
                    ));

                } else {
                    Toast.makeText(
                            this,
                            "Bill record not found",
                            Toast.LENGTH_SHORT
                    ).show();

                    finish();
                }

            } finally {
                cursor.close();
            }
        }
    }
}
