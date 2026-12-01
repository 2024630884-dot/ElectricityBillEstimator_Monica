package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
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
        Button buttonBack = findViewById(R.id.buttonBackList);

        loadData();

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ListBillActivity.this, DetailBillActivity.class);
            intent.putExtra("position", position);
            startActivity(intent);
        });

        buttonBack.setOnClickListener(v -> {
            finish();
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

            double finalCost = cursor.getDouble(5);
            map.put("row_text", cursor.getString(1) + ": RM " + String.format("%.2f", finalCost));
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