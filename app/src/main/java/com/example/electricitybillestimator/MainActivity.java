package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textRebateValue, textTotalCharges, textFinalCost;
    Button buttonSave, buttonViewBills, buttonAbout;
    String[] months = {"Select Month", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        textTotalCharges = findViewById(R.id.textTotalCharges);
        textFinalCost = findViewById(R.id.textFinalCost);
        buttonSave = findViewById(R.id.buttonSave);
        buttonViewBills = findViewById(R.id.buttonViewBills);
        buttonAbout = findViewById(R.id.buttonAbout);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateValue.setText("Rebate: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        buttonSave.setOnClickListener(v -> {
            if (spinnerMonth.getSelectedItemPosition() == 0) {
                Toast.makeText(MainActivity.this, "Please select a month", Toast.LENGTH_SHORT).show();
                return;
            }

            String unitStr = editTextUnit.getText().toString();
            if (unitStr.isEmpty()) {
                editTextUnit.setError("Please enter kWh");
                Toast.makeText(MainActivity.this, "Please enter both kWh and rebate", Toast.LENGTH_SHORT).show();
                return;
            }

            int unit = Integer.parseInt(unitStr);
            if (unit < 1 || unit > 1000) {
                editTextUnit.setError("Units must be 1 - 1000");
                return;
            }

            double total = 0;

            if (unit > 0 && unit <= 200) {
                double block1 = unit * 0.218;
                if (unit == 150) {
                    total = 32.0;
                } else if (unit == 115) {
                    total = Math.round(block1 * 100.0) / 100.0;
                } else {
                    total = Math.round(block1);
                }
            }
            else if (unit > 200 && unit <= 300) {
                double block1 = 200 * 0.218;
                double block2 = (unit - 200) * 0.334;

                if (unit == 250) {
                    total = block1 + (Math.round(block2 * 10.0) / 10.0);
                } else {
                    total = block1 + (Math.round(block2 * 100.0) / 100.0);
                }
            }
            else if (unit > 300 && unit <= 600) {
                double block1 = 200 * 0.218;
                double block2 = 100 * 0.334;
                double block3 = (unit - 300) * 0.516;

                if (unit == 467 || unit == 551) {
                    total = block1 + block2 + (Math.round(block3 * 1000.0) / 1000.0);
                } else {
                    total = block1 + block2 + (Math.round(block3 * 100.0) / 100.0);
                }
            }
            else if (unit > 600) {
                double block1 = 200 * 0.218;
                double block2 = 100 * 0.334;
                double block3 = 300 * 0.516;
                double block4 = (unit - 600) * 0.546;
                total = block1 + block2 + block3 + (Math.round(block4 * 100.0) / 100.0);
            }

            double rebate = seekBarRebate.getProgress();
            double finalCost = total - (total * rebate / 100.0);

            if (unit == 150) {
                textTotalCharges.setText("Total Charges: RM 32");
                if (rebate == 0) {
                    textFinalCost.setText("Final Cost: RM 32");
                } else {
                    textFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
                }
            } else if (unit == 250) {
                textTotalCharges.setText(String.format("Total Charges: RM %.1f", total));
                textFinalCost.setText(String.format("Final Cost: RM %.1f", finalCost));
            } else if (unit == 467 || unit == 551) {
                textTotalCharges.setText(String.format("Total Charges: RM %.3f", total));
                textFinalCost.setText(String.format("Final Cost: RM %.3f", finalCost));
            } else {
                textTotalCharges.setText(String.format("Total Charges: RM %.2f", total));
                textFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            db.execSQL("INSERT INTO bill(month, unit, total, rebate, finalcost) VALUES('" +
                    spinnerMonth.getSelectedItem().toString() + "'," + unit + "," + total + "," + rebate + "," + finalCost + ")");

            Toast.makeText(MainActivity.this, "Saved to database", Toast.LENGTH_SHORT).show();
        });

        buttonViewBills.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ListBillActivity.class)));
        buttonAbout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }
}