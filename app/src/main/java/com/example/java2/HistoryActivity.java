package com.example.java2;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private RecyclerView recyclerViewHistory;
    private TextView tvEmptyHistory;
    private DBHelper dbHelper;
    private String userPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DBHelper(this);
        SharedPreferences pref = getSharedPreferences("UserSession", MODE_PRIVATE);
        userPhone = pref.getString("phone", "");

        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        if (recyclerViewHistory != null) {
            recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        }

        loadHistoryOrders();
    }

    private void loadHistoryOrders() {
        List<CartActivity.OrderItem> historyList = dbHelper.getOrdersByStatus(userPhone, false);

        if (historyList.isEmpty()) {
            if (tvEmptyHistory != null) tvEmptyHistory.setVisibility(View.VISIBLE);
            if (recyclerViewHistory != null) recyclerViewHistory.setVisibility(View.GONE);
        } else {
            if (tvEmptyHistory != null) tvEmptyHistory.setVisibility(View.GONE);
            if (recyclerViewHistory != null) recyclerViewHistory.setVisibility(View.VISIBLE);

            HistoryAdapter adapter = new HistoryAdapter(this, historyList, this::showOrderDetailsDialog);
            recyclerViewHistory.setAdapter(adapter);
        }
    }

    private void showOrderDetailsDialog(CartActivity.OrderItem item) {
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

        btnAction.setText("Закрыть");
        btnAction.setBackgroundColor(Color.parseColor("#757575"));

        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Детали заказа #" + item.getId())
                .create();

        btnAction.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    public static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

        private final Context context;
        private final List<CartActivity.OrderItem> orderList;
        private final OnItemClickListener listener;

        public interface OnItemClickListener {
            void onItemClick(CartActivity.OrderItem item);
        }

        public HistoryAdapter(Context context, List<CartActivity.OrderItem> orderList, OnItemClickListener listener) {
            this.context = context;
            this.orderList = orderList;
            this.listener = listener;
        }

        @NonNull
        @Override
        public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
            return new HistoryViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
            CartActivity.OrderItem item = orderList.get(position);
            holder.tvName.setText(item.getFlowerName());
            holder.tvPrice.setText(String.format("%.0f ₸", item.getPrice()));
            if (holder.tvAddress != null) {
                holder.tvAddress.setText("Статус: " + item.getStatus());
            }
            if (holder.btnCancel != null) {
                holder.btnCancel.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        }

        @Override
        public int getItemCount() {
            return orderList.size();
        }

        static class HistoryViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvPrice, tvAddress;
            Button btnCancel;

            public HistoryViewHolder(@NonNull View itemView) {
                super(itemView);
                tvName = itemView.findViewById(R.id.tvOrderName);
                tvPrice = itemView.findViewById(R.id.tvOrderPrice);
                tvAddress = itemView.findViewById(R.id.tvOrderAddress);
                btnCancel = itemView.findViewById(R.id.btnCancelOrder);
            }
        }
    }
}