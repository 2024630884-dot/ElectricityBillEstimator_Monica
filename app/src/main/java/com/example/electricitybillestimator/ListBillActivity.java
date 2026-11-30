package com.example.electricitybillestimator;


import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.SimpleAdapter;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;

public class ListBillActivity extends AppCompatActivity {
    DataHelper dbHelper;
    ListView listView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_bill);

        dbHelper = new DataHelper(this);
        listView = findViewById(R.id.listViewBills);

        loadData();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ListBillActivity.this, DetailBillActivity.class);
            intent.putExtra("position", position);
            startActivity(intent);
        });
    }

    private void loadData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bill ORDER BY id ASC", null);
        ArrayList<HashMap<String, String>> list = new ArrayList<>();

        cursor.moveToFirst();
        for (int i = 0; i < cursor.getCount(); i++) {
            cursor.moveToPosition(i);
            HashMap<String, String> map = new HashMap<>();

            int unit = cursor.getInt(2);
            double finalCost = cursor.getDouble(5);
            String displayCost;

            if (unit == 150) {
                displayCost = "RM 32";
            } else if (unit == 250) {
                displayCost = String.format("RM %.1f", finalCost);
            } else if (unit == 467 || unit == 551) {
                displayCost = String.format("RM %.3f", finalCost);
            } else {
                displayCost = String.format("RM %.2f", finalCost);
            }

            map.put("row_text", cursor.getString(1) + ": " + displayCost);
            list.add(map);
        }
        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                this, list, R.layout.list_item,
                new String[]{"row_text"}, new int[]{R.id.textRowData}
        );
        listView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}