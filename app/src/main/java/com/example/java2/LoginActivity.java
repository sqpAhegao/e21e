package com.example.java2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etPhone, etPassword;
    private Button btnLogin, btnToRegister;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Проверяем сохраненную сессию при запуске приложения
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        String savedPhone = pref.getString("phone", "");

        // Если пользователь уже входил ранее — сразу открываем MainActivity
        if (!savedPhone.isEmpty()) {
            startMainActivity();
            return;
        }

        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);

        etPhone = findViewById(R.id.etLoginPhone);
        etPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnToRegister = findViewById(R.id.btnToRegister);

        // Кнопка входа
        btnLogin.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (phone.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Введите номер и пароль", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isValid = dbHelper.checkUser(phone, password);
            if (isValid) {
                // Сохраняем сессию авторизованного пользователя
                SharedPreferences.Editor editor = pref.edit();
                editor.putString("phone", phone);
                editor.apply();

                Toast.makeText(this, "Успешный вход!", Toast.LENGTH_SHORT).show();
                startMainActivity();
            } else {
                Toast.makeText(this, "Неверный номер телефона или пароль", Toast.LENGTH_SHORT).show();
            }
        });

        // Переход на страницу регистрации
        btnToRegister.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void startMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}