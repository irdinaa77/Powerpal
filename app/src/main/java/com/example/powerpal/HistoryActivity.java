package com.example.powerpal;

import android.os.Bundle;
import android.database.Cursor;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView listViewHistory;
    private TextView txtEmptyHistory;

    private ArrayList<String> billList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        // Initialize database
        databaseHelper = new DatabaseHelper(this);

        // Connect XML components
        listViewHistory = findViewById(R.id.listViewHistory);
        txtEmptyHistory = findViewById(R.id.txtEmptyHistory);

        // Create bill list
        billList = new ArrayList<>();

        adapter = new ArrayAdapter<>(
                this,
                R.layout.item_bill_history,
                billList
        );

        listViewHistory.setAdapter(adapter);

        // Open Bill Details when an item is clicked
        listViewHistory.setOnItemClickListener((parent, view, position, id) -> {

            Cursor cursor = databaseHelper.getAllBills();

            if (cursor != null) {
                try {
                    if (cursor.moveToPosition(position)) {

                        int billId = cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                        DatabaseHelper.COL_ID));

                        Intent intent = new Intent(
                                HistoryActivity.this,
                                BillDetailActivity.class
                        );

                        intent.putExtra("BILL_ID", billId);

                        startActivity(intent);
                    }
                } finally {
                    cursor.close();
                }
            }
        });

        // Load saved bills
        loadBillHistory();

        // Back to Main Screen
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillHistory();
    }

    private void loadBillHistory() {

        billList.clear();

        Cursor cursor = databaseHelper.getAllBills();

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    do {
                        String month = cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                        DatabaseHelper.COL_MONTH));

                        double finalCost = cursor.getDouble(
                                cursor.getColumnIndexOrThrow(
                                        DatabaseHelper.COL_FINAL));

                        String bill = month + " - RM "
                                + String.format(
                                java.util.Locale.US,
                                "%.2f",
                                finalCost
                        );

                        billList.add(bill);

                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }

        // Refresh ListView
        adapter.notifyDataSetChanged();

        // Show empty message if no records
        if (billList.isEmpty()) {
            txtEmptyHistory.setVisibility(View.VISIBLE);
            listViewHistory.setVisibility(View.GONE);
        } else {
            txtEmptyHistory.setVisibility(View.GONE);
            listViewHistory.setVisibility(View.VISIBLE);
        }
    }
}
