package com.example.powerpal;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;
import android.content.Intent;
import android.database.Cursor;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    private int editingBillId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);

        // History Button
        Button btnHistory = findViewById(R.id.btnHistory);

        btnHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        });

        // About Button
        Button btnAbout = findViewById(R.id.btnAbout);

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });

        // Month Dropdown
        Spinner spinnerMonth = findViewById(R.id.spinnerMonth);

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate Slider
        SeekBar seekRebate = findViewById(R.id.seekRebate);
        TextView txtRebate = findViewById(R.id.txtRebate);

        seekRebate.setMax(5);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        txtRebate.setText(progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );


// Calculate Bill
        EditText editUnits = findViewById(R.id.editUnits);
        Button btnCalculate = findViewById(R.id.btnCalculate);

        TextView txtTotalCharges = findViewById(R.id.txtTotalCharges);
        TextView txtFinalCost = findViewById(R.id.txtFinalCost);

        // Check whether user is editing an existing bill
        if (getIntent().hasExtra("EDIT_BILL_ID")) {

            editingBillId = getIntent().getIntExtra("EDIT_BILL_ID", -1);

            loadBillForEditing();

            btnCalculate.setText("Update Bill");
        }

        btnCalculate.setOnClickListener(v -> {

            // Get user inputs
            String unitsInput = editUnits.getText().toString().trim();

            // Validate empty input
            if (unitsInput.isEmpty()) {
                editUnits.setError("Please enter electricity usage");
                editUnits.requestFocus();
                Toast.makeText(this, "Please enter electricity units",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            int units;

            try {
                units = Integer.parseInt(unitsInput);
            } catch (NumberFormatException e) {
                editUnits.setError("Please enter a valid number");
                return;
            }

            // Validate electricity usage
            if (units < 1 || units > 1000) {
                editUnits.setError("Usage must be between 1 and 1000 kWh");
                Toast.makeText(this, "Electricity usage must be 1–1000 kWh",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            // Get rebate percentage
            int rebate = seekRebate.getProgress();

            // Calculate electricity charges using block tariff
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

            } else {

                totalCharges = (200 * 0.218)
                        + (100 * 0.334)
                        + (300 * 0.516)
                        + ((units - 600) * 0.546);

            }

            // Calculate final cost after rebate
            double rebateAmount = totalCharges * (rebate / 100.0);

            double finalCost = totalCharges - rebateAmount;

            // Save bill into SQLite database
            String selectedMonth = spinnerMonth.getSelectedItem().toString();


            boolean saved;

            if (editingBillId != -1) {

                // Update existing bill
                saved = databaseHelper.updateBill(
                        editingBillId,
                        selectedMonth,
                        units,
                        totalCharges,
                        rebate,
                        finalCost
                );

            } else {

                // Insert new bill
                saved = databaseHelper.insertBill(
                        selectedMonth,
                        units,
                        totalCharges,
                        rebate,
                        finalCost
                );
            }

            if (saved) {
                if (editingBillId != -1) {
                    Toast.makeText(this,
                            "Bill updated successfully!",
                            Toast.LENGTH_SHORT).show();

                    editingBillId = -1;

                    btnCalculate.setText("Calculate Bill");

                } else {
                    Toast.makeText(this,
                            "Bill saved successfully!",
                            Toast.LENGTH_SHORT).show();
                }

            } else {
                Toast.makeText(this,
                        "Failed to save bill!",
                        Toast.LENGTH_SHORT).show();
            }
            // Display calculation results
            txtTotalCharges.setText(
                    String.format(java.util.Locale.US, "RM %.2f", totalCharges)
            );

            txtFinalCost.setText(
                    String.format(java.util.Locale.US, "RM %.2f", finalCost)
            );
        });
    }

    private void loadBillForEditing() {

        Cursor cursor = databaseHelper.getBillById(editingBillId);

        if (cursor != null) {

            try {
                if (cursor.moveToFirst()) {

                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH));

                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_UNITS));

                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_REBATE));

                    // Populate billing month
                    Spinner spinnerMonth = findViewById(R.id.spinnerMonth);

                    int position = ((ArrayAdapter<String>)
                            spinnerMonth.getAdapter()).getPosition(month);

                    spinnerMonth.setSelection(position);

                    // Populate electricity usage
                    EditText editUnits = findViewById(R.id.editUnits);
                    editUnits.setText(String.valueOf(units));

                    // Populate rebate percentage
                    SeekBar seekRebate = findViewById(R.id.seekRebate);
                    seekRebate.setProgress(rebate);

                } else {
                    Toast.makeText(this, "Bill not found!",
                            Toast.LENGTH_SHORT).show();
                }

            } finally {
                cursor.close();
            }
        }
    }

}
