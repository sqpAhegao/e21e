package com.example.java2;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AddFlowerActivity extends AppCompatActivity {

    private EditText etName, etCategory, etPrice, etDesc;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_flower);

        dbHelper = new DBHelper(this);

        etName = findViewById(R.id.etAddName);
        etCategory = findViewById(R.id.etAddCategory);
        etPrice = findViewById(R.id.etAddPrice);
        etDesc = findViewById(R.id.etAddDesc);

        Button btnSave = findViewById(R.id.btnSaveFlower);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();

            if (name.isEmpty() || category.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(this, "Заполните основные поля!", Toast.LENGTH_SHORT).show();
                return;
            }

            double price = Double.parseDouble(priceStr);
            if (dbHelper.addFlower(name, category, price, true, desc)) {
                Toast.makeText(this, "Товар добавлен в каталог!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}