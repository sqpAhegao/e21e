package com.example.java2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FlowerAdapter adapter;
    private DBHelper dbHelper;
    private List<Flower> allFlowers;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private EditText etSearch;

    private double minPriceFilter = 0;
    private double maxPriceFilter = Double.MAX_VALUE;
    private int sortType = 0;
    private String selectedCategory = "Все";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Проверка сессии: если телефон пустой, перенаправляем на LoginActivity
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        String phone = pref.getString("phone", "");
        if (phone.isEmpty()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        etSearch = findViewById(R.id.etSearch);

        recyclerView = findViewById(R.id.recyclerViewFlowers);
        if (recyclerView != null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
        }

        loadFlowers();
        updateNavHeader();

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    applyAllFilters();
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        ImageButton btnOpenMenu = findViewById(R.id.btnOpenMenu);
        if (btnOpenMenu != null) {
            btnOpenMenu.setOnClickListener(v -> {
                updateNavHeader();
                if (drawerLayout != null) {
                    drawerLayout.openDrawer(GravityCompat.START);
                }
            });
        }

        ImageButton btnHeaderCart = findViewById(R.id.btnHeaderCart);
        if (btnHeaderCart != null) {
            btnHeaderCart.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, CartActivity.class)));
        }

        ImageButton btnFilter = findViewById(R.id.btnFilter);
        if (btnFilter != null) {
            btnFilter.setOnClickListener(v -> showFilterDialog());
        }

        setupClickListeners();
    }

    private void setupClickListeners() {
        safeSetClickListener(R.id.cardCatAll, v -> { selectedCategory = "Все"; applyAllFilters(); });
        safeSetClickListener(R.id.cardCatFlowers, v -> { selectedCategory = "Цветы"; applyAllFilters(); });
        safeSetClickListener(R.id.cardCatStrawberry, v -> { selectedCategory = "Клубника"; applyAllFilters(); });
        safeSetClickListener(R.id.cardCatEdible, v -> { selectedCategory = "Съедобные"; applyAllFilters(); });
        safeSetClickListener(R.id.cardCatBakery, v -> { selectedCategory = "Кондитерские"; applyAllFilters(); });

        safeNavClickListener(R.id.btnNavCart, v -> { closeDrawerAndStart(CartActivity.class); });
        safeNavClickListener(R.id.btnNavHistory, v -> { closeDrawerAndStart(HistoryActivity.class); });
        safeNavClickListener(R.id.btnNavAddProduct, v -> { closeDrawerAndStart(AddFlowerActivity.class); });
        safeNavClickListener(R.id.btnNavProfile, v -> { closeDrawerAndStart(ProfileActivity.class); });
        safeNavClickListener(R.id.btnNavFavorites, v -> { closeDrawerAndStart(FavoritesActivity.class); });
    }

    private void closeDrawerAndStart(Class<?> targetActivity) {
        if (drawerLayout != null) {
            drawerLayout.closeDrawer(GravityCompat.START);
        }
        startActivity(new Intent(MainActivity.this, targetActivity));
    }

    private void safeSetClickListener(int id, View.OnClickListener listener) {
        View view = findViewById(id);
        if (view != null) view.setOnClickListener(listener);
    }

    private void safeNavClickListener(int id, View.OnClickListener listener) {
        if (navigationView != null) {
            View view = navigationView.findViewById(id);
            if (view != null) view.setOnClickListener(listener);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFlowers();
        updateNavHeader();
    }

    private void updateNavHeader() {
        if (navigationView == null) return;
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        String phone = pref.getString("phone", "");

        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvNavName = headerView.findViewById(R.id.tvNavName);
            TextView tvNavPhone = headerView.findViewById(R.id.tvNavPhone);

            if (!phone.isEmpty()) {
                String userName = dbHelper.getUserName(phone);
                if (tvNavName != null) tvNavName.setText(userName);
                if (tvNavPhone != null) tvNavPhone.setText(phone);
            }
        }
    }

    private void loadFlowers() {
        allFlowers = dbHelper.getAllFlowers();
        adapter = new FlowerAdapter(this, allFlowers, flower -> {
            Intent intent = new Intent(MainActivity.this, DetailActivity.class);
            intent.putExtra("flower", flower);
            startActivity(intent);
        });
        if (recyclerView != null) {
            recyclerView.setAdapter(adapter);
        }
    }

    private void showFilterDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_filter, null);

        EditText etMinPrice = view.findViewById(R.id.etMinPrice);
        EditText etMaxPrice = view.findViewById(R.id.etMaxPrice);
        RadioGroup rgSort = view.findViewById(R.id.rgSort);

        builder.setView(view)
                .setTitle("Фильтры и Сортировка")
                .setPositiveButton("Применить", (dialog, which) -> {
                    String minStr = etMinPrice.getText().toString();
                    String maxStr = etMaxPrice.getText().toString();

                    minPriceFilter = minStr.isEmpty() ? 0 : Double.parseDouble(minStr);
                    maxPriceFilter = maxStr.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxStr);

                    int checkedId = rgSort.getCheckedRadioButtonId();
                    if (checkedId == R.id.rbPopular) sortType = 1;
                    else if (checkedId == R.id.rbRating) sortType = 2;
                    else if (checkedId == R.id.rbPriceAsc) sortType = 3;
                    else if (checkedId == R.id.rbPriceDesc) sortType = 4;
                    else if (checkedId == R.id.rbName) sortType = 5;

                    applyAllFilters();
                })
                .setNegativeButton("Сбросить", (dialog, which) -> {
                    minPriceFilter = 0;
                    maxPriceFilter = Double.MAX_VALUE;
                    sortType = 0;
                    applyAllFilters();
                })
                .create()
                .show();
    }

    private void applyAllFilters() {
        if (allFlowers == null || adapter == null) return;
        String query = etSearch != null ? etSearch.getText().toString().toLowerCase().trim() : "";
        List<Flower> filtered = new ArrayList<>();

        for (Flower f : allFlowers) {
            boolean matchesQuery = f.getName().toLowerCase().contains(query) || f.getCategory().toLowerCase().contains(query);
            boolean matchesPrice = f.getPrice() >= minPriceFilter && f.getPrice() <= maxPriceFilter;
            boolean matchesCategory = selectedCategory.equals("Все") || f.getCategory().equalsIgnoreCase(selectedCategory);

            if (matchesQuery && matchesPrice && matchesCategory) {
                filtered.add(f);
            }
        }

        switch (sortType) {
            case 1: Collections.sort(filtered, (a, b) -> Integer.compare(b.getSalesCount(), a.getSalesCount())); break;
            case 2: Collections.sort(filtered, (a, b) -> Double.compare(b.getRating(), a.getRating())); break;
            case 3: Collections.sort(filtered, (a, b) -> Double.compare(a.getPrice(), b.getPrice())); break;
            case 4: Collections.sort(filtered, (a, b) -> Double.compare(b.getPrice(), a.getPrice())); break;
            case 5: Collections.sort(filtered, (a, b) -> a.getName().compareToIgnoreCase(b.getName())); break;
        }

        adapter.updateList(filtered);
    }
}