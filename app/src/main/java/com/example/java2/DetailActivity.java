package com.example.java2;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private Flower flower;
    private String userPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        flower = (Flower) getIntent().getSerializableExtra("flower");

        TextView tvTitle = findViewById(R.id.tvDetailTitle);
        TextView tvCategory = findViewById(R.id.tvDetailCategory);
        TextView tvPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDescription = findViewById(R.id.tvDetailDescription);
        TextView tvStatus = findViewById(R.id.tvDetailStatus);
        Button btnAddToCart = findViewById(R.id.btnAddToCart);

        // Получаем телефон текущего пользователя из сессии
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        userPhone = pref.getString("phone", "");

        if (flower != null) {
            tvTitle.setText(flower.getName());
            tvCategory.setText("Категория: " + flower.getCategory());
            tvPrice.setText(String.format("%.0f ₸", flower.getPrice()));
            tvDescription.setText(flower.getDescription() + "\n\nЭтот изысканный букет собирается профессиональными флористами непосредственно перед отправкой. Используется только свежий срез растений.");

            if (flower.isAvailable()) {
                tvStatus.setText("✓ В наличии");
                btnAddToCart.setEnabled(true);
            } else {
                tvStatus.setText("✕ Нет в наличии");
                tvStatus.setTextColor(android.graphics.Color.parseColor("#D32F2F"));
                btnAddToCart.setEnabled(false);
                btnAddToCart.setAlpha(0.5f);
            }
        }

        // Кнопка добавления в корзину
        btnAddToCart.setOnClickListener(v -> {
            DBHelper dbHelper = new DBHelper(this);
            // Автоматически оформляем/добавляем в заказы
            boolean success = dbHelper.addOrder(userPhone, flower.getName(), flower.getPrice(), "Самовывоз / Стандартная доставка");

            if (success) {
                Toast.makeText(this, "Товар успешно добавлен в корзину!", Toast.LENGTH_SHORT).show();
                finish(); // Возврат в каталог
            } else {
                Toast.makeText(this, "Ошибка при добавлении в корзину", Toast.LENGTH_SHORT).show();
            }
        });
    }
}