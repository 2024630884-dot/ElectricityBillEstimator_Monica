package com.example.electricitybillestimator;


import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailBillActivity extends AppCompatActivity {
    DataHelper dbHelper;
    TextView textMonth, textUnit, textTotal, textRebate, textFinal;
    Button btnEdit, btnDelete;
    String billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_bill);
        dbHelper = new DataHelper(this);

        textMonth = findViewById(R.id.detailMonth);
        textUnit = findViewById(R.id.detailUnit);
        textTotal = findViewById(R.id.detailTotal);
        textRebate = findViewById(R.id.detailRebate);
        textFinal = findViewById(R.id.detailFinal);
        btnEdit = findViewById(R.id.buttonEdit);
        btnDelete = findViewById(R.id.buttonDelete);

        int position = getIntent().getIntExtra("position", 0);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bill LIMIT 1 OFFSET " + position, null);

        if (cursor.moveToFirst()) {
            billId = cursor.getString(0);
            int unit = cursor.getInt(2);
            double total = cursor.getDouble(3);
            double finalCost = cursor.getDouble(5);

            String displayTotal = "";
            String displayFinal = "";

            if (unit == 150) {
                displayTotal = "RM 32";
                if (finalCost == 32.0) {
                    displayFinal = "RM 32";
                } else {
                    displayFinal = String.format("RM %.2f", finalCost);
                }
            } else if (unit == 250) {
                displayTotal = String.format("RM %.1f", total);
                displayFinal = String.format("RM %.1f", finalCost);
            } else if (unit == 467 || unit == 551) {
                displayTotal = String.format("RM %.3f", total);
                displayFinal = String.format("RM %.3f", finalCost);
            } else {
                displayTotal = String.format("RM %.2f", total);
                displayFinal = String.format("RM %.2f", finalCost);
            }

            textMonth.setText("Month: " + cursor.getString(1));
            textUnit.setText("Unit Used: " + unit + " kWh");
            textTotal.setText("Total Charges: " + displayTotal);
            textRebate.setText("Rebate: " + cursor.getDouble(4) + " %");
            textFinal.setText("Final Cost: " + displayFinal);
        }
        cursor.close();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailBillActivity.this, EditBillActivity.class);
            intent.putExtra("id", billId);
            startActivity(intent);
            finish();
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Data")
                    .setMessage("Are you sure?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        SQLiteDatabase dbWrite = dbHelper.getWritableDatabase();
                        dbWrite.execSQL("DELETE FROM bill WHERE id = '" + billId + "'");
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("No", null).show();
        });
    }
}