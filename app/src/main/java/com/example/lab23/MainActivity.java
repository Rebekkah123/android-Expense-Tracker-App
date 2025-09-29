package com.example.lab23;

import android.database.Cursor;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
public class MainActivity extends AppCompatActivity {
    private EditText etItem, etAmount;
    private Button btnAdd;
    private ListView lvExpenses;
    private TextView tvTotal;
    private ExpenseDBHelper dbHelper;
    private ArrayList<String> expenseList;
    private ArrayAdapter<String> adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        etItem = findViewById(R.id.etItem);
        etAmount = findViewById(R.id.etAmount);
        btnAdd = findViewById(R.id.btnAdd);
        lvExpenses = findViewById(R.id.lvExpenses);
        tvTotal = findViewById(R.id.tvTotal);

        dbHelper = new ExpenseDBHelper(this);
        expenseList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, expenseList);
        lvExpenses.setAdapter(adapter);

        loadExpenses();
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String item = etItem.getText().toString();
                String amountStr = etAmount.getText().toString();

                if(!item.isEmpty() && !amountStr.isEmpty()) {
                    double amount = Double.parseDouble(amountStr);
                    dbHelper.addExpense(item, amount);
                    etItem.setText("");
                    etAmount.setText("");
                    loadExpenses();
                }
            }
        });
    }
    private void loadExpenses() {
        expenseList.clear();
        Cursor cursor = dbHelper.getExpenses();
        if(cursor.moveToFirst()) {
            do {
                String item = cursor.getString(cursor.getColumnIndex("item"));
                double amount = cursor.getDouble(cursor.getColumnIndex("amount"));
                expenseList.add(item + " : $" + amount);
            } while(cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
        tvTotal.setText("Total: $" + dbHelper.getTotal());
    }
}