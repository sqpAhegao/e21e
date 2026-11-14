package com.example.java2;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class FlowerAdapter extends RecyclerView.Adapter<FlowerAdapter.FlowerViewHolder> {

    private Context context;
    private List<Flower> flowerList;
    private OnFlowerClickListener listener;
    private DBHelper dbHelper;
    private String userPhone;

    public interface OnFlowerClickListener {
        void onFlowerClick(Flower flower);
    }

    public FlowerAdapter(Context context, List<Flower> flowerList, OnFlowerClickListener listener) {
        this.context = context;
        this.flowerList = flowerList;
        this.listener = listener;
        this.dbHelper = new DBHelper(context);

        SharedPreferences pref = context.getSharedPreferences("UserSession", Context.MODE_PRIVATE);
        this.userPhone = pref.getString("phone", "");
    }

    @NonNull
    @Override
    public FlowerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Убедитесь, что здесь используется правильная разметка карточки (item_flower или item_flower2)
        View view = LayoutInflater.from(context).inflate(R.layout.item_flower, parent, false);
        return new FlowerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FlowerViewHolder holder, int position) {
        Flower flower = flowerList.get(position);

        if (holder.tvName != null) holder.tvName.setText(flower.getName());
        if (holder.tvCategory != null) holder.tvCategory.setText("Категория: " + flower.getCategory());
        if (holder.tvPrice != null) holder.tvPrice.setText(String.format("%.0f ₸", flower.getPrice()));
        if (holder.tvRating != null) holder.tvRating.setText(String.format("⭐ %.1f", flower.getRating()));
        if (holder.tvReviews != null) holder.tvReviews.setText(" (" + flower.getReviewsCount() + " отзывов)");

        if (holder.imgFlower != null) {
            int imageResId = context.getResources().getIdentifier(flower.getImageResName(), "drawable", context.getPackageName());
            if (imageResId != 0) {
                holder.imgFlower.setImageResource(imageResId);
            } else {
                holder.imgFlower.setImageResource(android.R.drawable.ic_menu_gallery);
            }
        }

        boolean isFav = dbHelper.isFavorite(userPhone, flower.getId());
        if (holder.btnFavorite != null) {
            updateFavoriteIcon(holder.btnFavorite, isFav);
            holder.btnFavorite.setOnClickListener(v -> {
                boolean nowFav = dbHelper.toggleFavorite(userPhone, flower.getId());
                updateFavoriteIcon(holder.btnFavorite, nowFav);
                Toast.makeText(context, nowFav ? "Добавлено в избранное ❤️" : "Удалено из избранного", Toast.LENGTH_SHORT).show();
            });
        }

        holder.itemView.setOnClickListener(v -> listener.onFlowerClick(flower));
        if (holder.btnBuy != null) {
            holder.btnBuy.setOnClickListener(v -> listener.onFlowerClick(flower));
        }
    }

    private void updateFavoriteIcon(ImageButton button, boolean isFav) {
        if (isFav) {
            button.setImageResource(android.R.drawable.star_big_on);
            button.setColorFilter(Color.parseColor("#D32F2F"));
        } else {
            button.setImageResource(android.R.drawable.star_big_off);
            button.setColorFilter(Color.parseColor("#AD1457"));
        }
    }

    @Override
    public int getItemCount() {
        return flowerList.size();
    }

    public void updateList(List<Flower> newList) {
        this.flowerList = newList;
        notifyDataSetChanged();
    }

    static class FlowerViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCategory, tvPrice, tvRating, tvReviews;
        ImageView imgFlower;
        Button btnBuy;
        ImageButton btnFavorite;

        public FlowerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvFlowerName);
            tvCategory = itemView.findViewById(R.id.tvFlowerCategory);
            tvPrice = itemView.findViewById(R.id.tvFlowerPrice);
            tvRating = itemView.findViewById(R.id.tvRating);
            tvReviews = itemView.findViewById(R.id.tvReviews);
            imgFlower = itemView.findViewById(R.id.imgFlower);
            btnBuy = itemView.findViewById(R.id.btnBuy);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
        }
    }
}