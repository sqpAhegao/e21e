package com.example.java2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName, etPhone, etPassword;
    private Button btnSaveProfile, btnLogout;
    private DBHelper dbHelper;
    private String currentPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        dbHelper = new DBHelper(this);

        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        currentPhone = pref.getString("phone", "");

        etName = findViewById(R.id.etProfileName);
        etPhone = findViewById(R.id.etProfilePhone);
        etPassword = findViewById(R.id.etProfilePassword);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnLogout = findViewById(R.id.btnLogout);

        loadUserData();

        if (btnSaveProfile != null) {
            btnSaveProfile.setOnClickListener(v -> saveProfileChanges());
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(v -> {
                // Сбрасываем сохраненную сессию
                SharedPreferences.Editor editor = pref.edit();
                editor.clear();
                editor.apply();

                Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();

                // Возвращаемся на экран входа
                Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }
    }

    private void loadUserData() {
        if (currentPhone.isEmpty()) return;

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name, phone, password FROM users WHERE phone=?", new String[]{currentPhone});

        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            String phone = cursor.getString(1);
            String password = cursor.getString(2);

            if (etName != null) etName.setText(name);
            if (etPhone != null) etPhone.setText(phone);
            if (etPassword != null) etPassword.setText(password);
        }
        cursor.close();
    }

    private void saveProfileChanges() {
        String newName = etName != null ? etName.getText().toString().trim() : "";
        String newPhone = etPhone != null ? etPhone.getText().toString().trim() : "";
        String newPassword = etPassword != null ? etPassword.getText().toString().trim() : "";

        if (newName.isEmpty() || newPhone.isEmpty()) {
            Toast.makeText(this, "Заполните имя и номер телефона", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean updated = dbHelper.updateUser(currentPhone, newPhone, newName, newPassword);
        if (updated) {
            // Обновляем номер в сессии, если он изменился
            SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
            SharedPreferences.Editor editor = pref.edit();
            editor.putString("phone", newPhone);
            editor.apply();

            currentPhone = newPhone;
            Toast.makeText(this, "Профиль успешно обновлен! ✨", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Ошибка при обновлении профиля", Toast.LENGTH_SHORT).show();
        }
    }
}