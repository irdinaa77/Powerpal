
package com.example.powerpal;

import android.os.Bundle;
import android.database.Cursor;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillDetailActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private int billId;

    private TextView txtDetailMonth;
    private TextView txtDetailFinal;
    private TextView txtDetailUnits;
    private TextView txtDetailTotal;
    private TextView txtDetailRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_bill_detail);

        databaseHelper = new DatabaseHelper(this);

        // Connect TextViews
        txtDetailMonth = findViewById(R.id.txtDetailMonth);
        txtDetailFinal = findViewById(R.id.txtDetailFinal);
        txtDetailUnits = findViewById(R.id.txtDetailUnits);
        txtDetailTotal = findViewById(R.id.txtDetailTotal);
        txtDetailRebate = findViewById(R.id.txtDetailRebate);

        // Get selected bill ID
        billId = getIntent().getIntExtra("BILL_ID", -1);

        loadBillDetails();

        // Delete Bill Button
        Button btnDeleteBill = findViewById(R.id.btnDeleteBill);

        btnDeleteBill.setOnClickListener(v -> {

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Delete Bill")
                    .setMessage("Are you sure you want to delete this bill?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        boolean deleted = databaseHelper.deleteBill(billId);

                        if (deleted) {

                            Toast.makeText(this,
                                    "Bill deleted successfully!",
                                    Toast.LENGTH_SHORT).show();

                            finish();

                        } else {

                            Toast.makeText(this,
                                    "Failed to delete bill!",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        // Edit Bill Button
        Button btnEditBill = findViewById(R.id.btnEditBill);

        btnEditBill.setOnClickListener(v -> {

            android.content.Intent intent =
                    new android.content.Intent(
                            BillDetailActivity.this,
                            MainActivity.class
                    );

            intent.putExtra("EDIT_BILL_ID", billId);

            startActivity(intent);
        });
    }

    private void loadBillDetails() {

        Cursor cursor = databaseHelper.getBillById(billId);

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

                    txtDetailMonth.setText(month);

                    txtDetailFinal.setText(
                            String.format(Locale.US, "RM %.2f", finalCost));

                    txtDetailUnits.setText(units + " kWh");

                    txtDetailTotal.setText(
                            String.format(Locale.US, "RM %.2f", total));

                    txtDetailRebate.setText(rebate + "%");

                } else {
                    Toast.makeText(this, "Bill not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }

            } finally {
                cursor.close();
            }
        }
    }
}
