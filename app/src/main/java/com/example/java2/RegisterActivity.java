package com.example.java2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etPhone, etPassword, etName;
    private Button btnRegister;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DBHelper(this);

        etPhone = findViewById(R.id.etRegPhone);
        etPassword = findViewById(R.id.etRegPassword);
        etName = findViewById(R.id.etRegName);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String name = etName.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty() || name.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = dbHelper.registerUser(phone, password, name);
            if (success) {
                // Автоматически сохраняем сессию только что зарегистрированного пользователя
                SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
                SharedPreferences.Editor editor = pref.edit();
                editor.putString("phone", phone);
                editor.apply();

                Toast.makeText(this, "Регистрация завершена! Добро пожаловать ❤️", Toast.LENGTH_SHORT).show();

                // Переходим в главное приложение
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Пользователь с таким номером уже зарегистрирован!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}