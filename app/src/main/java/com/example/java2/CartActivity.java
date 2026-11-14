package com.example.java2;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerViewCart;
    private TextView tvTotalPrice, tvEmptyCart;
    private Button btnCheckout;
    private DBHelper dbHelper;
    private String userPhone;
    private CartAdapter adapter;
    private List<OrderItem> cartList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        dbHelper = new DBHelper(this);
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        userPhone = pref.getString("phone", "");

        recyclerViewCart = findViewById(R.id.recyclerViewCart);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        btnCheckout = findViewById(R.id.btnCheckout);

        if (recyclerViewCart != null) {
            recyclerViewCart.setLayoutManager(new LinearLayoutManager(this));
        }

        loadCartOrders();

        if (btnCheckout != null) {
            btnCheckout.setOnClickListener(v -> {
                if (cartList != null && !cartList.isEmpty()) {
                    boolean checkoutSuccess = dbHelper.checkoutCart(userPhone);
                    if (checkoutSuccess) {
                        Toast.makeText(CartActivity.this, "Заказ успешно оформлен! 🚀", Toast.LENGTH_LONG).show();
                        loadCartOrders();
                    } else {
                        Toast.makeText(CartActivity.this, "Ошибка при оформлении заказа", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(CartActivity.this, "Ваша корзина пуста", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void loadCartOrders() {
        cartList = dbHelper.getOrdersByStatus(userPhone, true);
        double totalPrice = 0;

        for (OrderItem item : cartList) {
            totalPrice += item.getPrice();
        }

        if (cartList.isEmpty()) {
            if (tvEmptyCart != null) tvEmptyCart.setVisibility(View.VISIBLE);
            if (recyclerViewCart != null) recyclerViewCart.setVisibility(View.GONE);
            if (tvTotalPrice != null) tvTotalPrice.setText("Итого: 0 ₸");
        } else {
            if (tvEmptyCart != null) tvEmptyCart.setVisibility(View.GONE);
            if (recyclerViewCart != null) recyclerViewCart.setVisibility(View.VISIBLE);
            if (tvTotalPrice != null) tvTotalPrice.setText(String.format("Итого: %.0f ₸", totalPrice));

            adapter = new CartAdapter(this, cartList, this::cancelOrder, this::showOrderDetailsDialog);
            recyclerViewCart.setAdapter(adapter);
        }
    }

    private void showOrderDetailsDialog(OrderItem item) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_order_details, null);

        TextView tvName = dialogView.findViewById(R.id.tvDetailOrderName);
        TextView tvPrice = dialogView.findViewById(R.id.tvDetailOrderPrice);
        TextView tvAddress = dialogView.findViewById(R.id.tvDetailOrderAddress);
        TextView tvStatus = dialogView.findViewById(R.id.tvDetailOrderStatus);
        Button btnAction = dialogView.findViewById(R.id.btnDetailAction);

        tvName.setText(item.getFlowerName());
        tvPrice.setText(String.format("Цена: %.0f ₸", item.getPrice()));
        tvAddress.setText("Адрес доставки: " + (item.getAddress() == null || item.getAddress().isEmpty() ? "Самовывоз" : item.getAddress()));
        tvStatus.setText("Статус: " + item.getStatus());

        btnAction.setText("Удалить из корзины 🗑️");
        btnAction.setBackgroundColor(Color.parseColor("#D32F2F"));

        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Детали заказа #" + item.getId())
                .create();

        btnAction.setOnClickListener(v -> {
            cancelOrder(item.getId());
            dialog.dismiss();
        });

        dialog.show();
    }

    private void cancelOrder(int orderId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete("orders", "id=?", new String[]{String.valueOf(orderId)});
        Toast.makeText(this, "Товар удален из корзины", Toast.LENGTH_SHORT).show();
        loadCartOrders();
    }

    public static class OrderItem {
        private final int id;
        private final String flowerName;
        private final double price;
        private final String address;
        private final String status;

        public OrderItem(int id, String flowerName, double price, String address, String status) {
            this.id = id;
            this.flowerName = flowerName;
            this.price = price;
            this.address = address;
            this.status = status;
        }

        public int getId() { return id; }
        public String getFlowerName() { return flowerName; }
        public double getPrice() { return price; }
        public String getAddress() { return address; }
        public String getStatus() { return status; }
    }

    public static class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

        private final Context context;
        private final List<OrderItem> orderList;
        private final OnCancelClickListener cancelListener;
        private final OnItemClickListener itemClickListener;

        public interface OnCancelClickListener {
            void onCancelClick(int orderId);
        }

        public interface OnItemClickListener {
            void onItemClick(OrderItem item);
        }

        public CartAdapter(Context context, List<OrderItem> orderList, OnCancelClickListener cancelListener, OnItemClickListener itemClickListener) {
            this.context = context;
            this.orderList = orderList;
            this.cancelListener = cancelListener;
            this.itemClickListener = itemClickListener;
        }

        @NonNull
        @Override
        public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
            return new CartViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
            OrderItem item = orderList.get(position);
            holder.tvName.setText(item.getFlowerName());
            holder.tvPrice.setText(String.format("%.0f ₸", item.getPrice()));

            if (holder.tvAddress != null) {
                holder.tvAddress.setText("Адрес: " + (item.getAddress() == null || item.getAddress().isEmpty() ? "Самовывоз" : item.getAddress()));
            }

            if (holder.btnCancel != null) {
                holder.btnCancel.setOnClickListener(v -> cancelListener.onCancelClick(item.getId()));
            }

            holder.itemView.setOnClickListener(v -> itemClickListener.onItemClick(item));
        }

        @Override
        public int getItemCount() {
            return orderList.size();
        }

        static class CartViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPrice, tvAddress;
            Button btnCancel;

            public CartViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvOrderName);
                tvPrice = itemView.findViewById(R.id.tvOrderPrice);
                tvAddress = itemView.findViewById(R.id.tvOrderAddress);
                btnCancel = itemView.findViewById(R.id.btnCancelOrder);
            }
        }
    }
}