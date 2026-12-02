package com.example.electricitybillcalculatorainina;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView billListView;
    DatabaseHelper dbHelper;

    ArrayList<String> billMonths = new ArrayList<>();
    ArrayList<Double> billCosts = new ArrayList<>();
    ArrayList<Integer> billIds = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        billListView = findViewById(R.id.billListView);
        dbHelper = new DatabaseHelper(this);

        billListView.setOnItemClickListener((parent, view, position, id) -> {

            int selectedBillId = billIds.get(position);

            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailsActivity.class
            );

            intent.putExtra("bill_id", selectedBillId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billMonths.clear();
        billCosts.clear();
        billIds.clear();

        Cursor cursor = dbHelper.getAllBills();

        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));

                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

                    billIds.add(id);
                    billMonths.add(month);
                    billCosts.add(finalCost);
                }
            } finally {
                cursor.close();
            }
        }

        BillAdapter adapter = new BillAdapter();
        billListView.setAdapter(adapter);

        if (billMonths.isEmpty()) {
            Toast.makeText(this,
                    "No bill records found",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private class BillAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return billMonths.size();
        }

        @Override
        public Object getItem(int position) {
            return billMonths.get(position);
        }

        @Override
        public long getItemId(int position) {
            return billIds.get(position);
        }

        @Override
        public View getView(int position, View convertView,
                            ViewGroup parent) {

            View row = LayoutInflater.from(HistoryActivity.this)
                    .inflate(R.layout.item_bill_history, parent, false);

            TextView monthText = row.findViewById(R.id.historyMonth);
            TextView costText = row.findViewById(R.id.historyFinalCost);

            monthText.setText(billMonths.get(position));

            costText.setText(String.format(
                    Locale.US,
                    "RM %.2f",
                    billCosts.get(position)
            ));

            return row;
        }
    }
}
