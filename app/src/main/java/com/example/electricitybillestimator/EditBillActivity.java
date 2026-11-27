package com.example.electricitybillestimator;

import android.database.Cursor;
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

public class EditBillActivity extends AppCompatActivity {
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editTextUnit;
    SeekBar seekBarRebate;
    TextView textRebateValue;
    Button btnUpdate;
    String billId;
    String[] months = {"January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);
        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnit = findViewById(R.id.editTextUnit);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textRebateValue = findViewById(R.id.textRebateValue);
        btnUpdate = findViewById(R.id.buttonUpdate);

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

        billId = getIntent().getStringExtra("id");

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bill WHERE id = '" + billId + "'", null);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            editTextUnit.setText(String.valueOf(cursor.getInt(2)));
            int rebate = (int) cursor.getDouble(4);

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) { spinnerMonth.setSelection(i); break; }
            }
            seekBarRebate.setProgress(rebate);
            textRebateValue.setText("Rebate: " + rebate + "%");
        }
        cursor.close();

        btnUpdate.setOnClickListener(v -> {
            int unit = Integer.parseInt(editTextUnit.getText().toString());
            double total = 0;
            if (unit > 0)   total += Math.min(unit, 200) * 0.218;
            if (unit > 200) total += Math.min(unit - 200, 100) * 0.334;
            if (unit > 300) total += Math.min(unit - 300, 300) * 0.516;
            if (unit > 600) total += Math.min(unit - 600, 400) * 0.546;

            double rebate = seekBarRebate.getProgress();
            double finalCost = total - (total * rebate / 100.0);

            SQLiteDatabase dbWrite = dbHelper.getWritableDatabase();
            dbWrite.execSQL("UPDATE bill SET month = '" + spinnerMonth.getSelectedItem().toString() + "', unit = " + unit + ", total = " + total + ", rebate = " + rebate + ", finalcost = " + finalCost + " WHERE id = '" + billId + "'");

            Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}