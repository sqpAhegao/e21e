package com.example.java2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "flowershop.db";
    private static final int DATABASE_VERSION = 8;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "phone TEXT PRIMARY KEY, " +
                "password TEXT, " +
                "name TEXT)");

        db.execSQL("CREATE TABLE flowers (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, " +
                "category TEXT, " +
                "price REAL, " +
                "is_available INTEGER, " +
                "description TEXT, " +
                "image TEXT, " +
                "rating REAL, " +
                "reviews_count INTEGER, " +
                "sales_count INTEGER)");

        db.execSQL("CREATE TABLE orders (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "user_phone TEXT, " +
                "flower_name TEXT, " +
                "price REAL, " +
                "address TEXT, " +
                "status TEXT)");

        db.execSQL("CREATE TABLE favorites (" +
                "user_phone TEXT, " +
                "flower_id INTEGER, " +
                "PRIMARY KEY(user_phone, flower_id))");

        db.execSQL("INSERT INTO flowers (name, category, price, is_available, description, image, rating, reviews_count, sales_count) VALUES " +
                "('101 Красная Роза', 'Цветы', 45000, 1, 'Роскошный букет из 101 отборной розы.', 'rose', 4.9, 38, 120), " +
                "('Букет Весеннее Вдохновение', 'Цветы', 18000, 1, 'Сборный букет из гортензий.', 'bouquet', 4.7, 15, 45), " +
                "('Набор Клубника в Шоколаде (16 шт)', 'Клубника', 14500, 1, 'Свежая клубника в бельгийском шоколаде.', 'strawberry', 5.0, 52, 210), " +
                "('Набор Клубника и Розы', 'Клубника', 22000, 1, 'Бокс с клубникой и розами.', 'strawberry_rose', 4.8, 24, 85), " +
                "('Бенто-Торт С Днем Рождения', 'Кондитерские', 8500, 1, 'Мини-торт с клубникой.', 'bento', 4.9, 41, 150), " +
                "('Белые Тюльпаны (25 шт)', 'Цветы', 12500, 1, 'Белые тюльпаны в крафте.', 'tulips', 4.6, 9, 30), " +
                "('Набор Макаронс (12 шт)', 'Кондитерские', 9500, 1, 'Французские пирожные.', 'macarons', 4.8, 18, 65)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS flowers");
        db.execSQL("DROP TABLE IF EXISTS orders");
        db.execSQL("DROP TABLE IF EXISTS favorites");
        onCreate(db);
    }

    // Метод обновления данных профиля
    public boolean updateUser(String currentPhone, String newPhone, String newName, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("phone", newPhone);
        cv.put("name", newName);
        if (newPassword != null && !newPassword.isEmpty()) {
            cv.put("password", newPassword);
        }

        try {
            long result = db.update("users", cv, "phone=?", new String[]{currentPhone});
            if (result > 0) {
                // Также обновляем телефон в связанных таблицах (заказы и избранное)
                ContentValues updateRef = new ContentValues();
                updateRef.put("user_phone", newPhone);
                db.update("orders", updateRef, "user_phone=?", new String[]{currentPhone});
                db.update("favorites", updateRef, "user_phone=?", new String[]{currentPhone});
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<CartActivity.OrderItem> getOrdersByStatus(String userPhone, boolean isCart) {
        List<CartActivity.OrderItem> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor;
        if (isCart) {
            cursor = db.rawQuery("SELECT id, flower_name, price, address, status FROM orders WHERE user_phone=? AND status='В корзине'", new String[]{userPhone});
        } else {
            cursor = db.rawQuery("SELECT id, flower_name, price, address, status FROM orders WHERE user_phone=? AND status!='В корзине'", new String[]{userPhone});
        }

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String flowerName = cursor.getString(1);
                double price = cursor.getDouble(2);
                String address = cursor.getString(3);
                String status = cursor.getString(4);

                list.add(new CartActivity.OrderItem(id, flowerName, price, address, status));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean addOrder(String userPhone, String flowerName, double price, String address) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("user_phone", userPhone);
        cv.put("flower_name", flowerName);
        cv.put("price", price);
        cv.put("address", address);
        cv.put("status", "В корзине");
        long result = db.insert("orders", null, cv);
        return result != -1;
    }

    public boolean registerUser(String phone, String password, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE phone=?", new String[]{phone});
        if (cursor.getCount() > 0) {
            cursor.close();
            return false;
        }
        cursor.close();

        ContentValues cv = new ContentValues();
        cv.put("phone", phone);
        cv.put("password", password);
        cv.put("name", name);
        long result = db.insert("users", null, cv);
        return result != -1;
    }

    public boolean checkUser(String phone, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE phone=? AND password=?", new String[]{phone, password});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getUserName(String phone) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT name FROM users WHERE phone=?", new String[]{phone});
        String name = "Пользователь";
        if (cursor.moveToFirst()) {
            name = cursor.getString(0);
        }
        cursor.close();
        return name;
    }

    public boolean addFlower(String name, String category, double price, boolean isAvailable, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("category", category);
        cv.put("price", price);
        cv.put("is_available", isAvailable ? 1 : 0);
        cv.put("description", description);
        cv.put("image", "rose");
        cv.put("rating", 5.0);
        cv.put("reviews_count", 1);
        cv.put("sales_count", 0);

        long result = db.insert("flowers", null, cv);
        return result != -1;
    }

    public List<Flower> getAllFlowers() {
        List<Flower> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM flowers", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new Flower(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4) == 1,
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getDouble(7),
                        cursor.getInt(8),
                        cursor.getInt(9)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public boolean toggleFavorite(String userPhone, int flowerId) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (isFavorite(userPhone, flowerId)) {
            db.delete("favorites", "user_phone=? AND flower_id=?", new String[]{userPhone, String.valueOf(flowerId)});
            return false;
        } else {
            ContentValues cv = new ContentValues();
            cv.put("user_phone", userPhone);
            cv.put("flower_id", flowerId);
            db.insert("favorites", null, cv);
            return true;
        }
    }

    public boolean isFavorite(String userPhone, int flowerId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM favorites WHERE user_phone=? AND flower_id=?", new String[]{userPhone, String.valueOf(flowerId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Метод для оформления всех товаров из корзины в историю заказов
    public boolean checkoutCart(String userPhone) {
        SQLiteDatabase db = this.getWritableDatabase();
        android.content.ContentValues cv = new android.content.ContentValues();
        cv.put("status", "Оформлен (Доставляется)");
        int rows = db.update("orders", cv, "user_phone=? AND status='В корзине'", new String[]{userPhone});
        return rows > 0;
    }

    public List<Flower> getFavoriteFlowers(String userPhone) {
        List<Flower> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT f.* FROM flowers f INNER JOIN favorites fav ON f.id = fav.flower_id WHERE fav.user_phone=?",
                new String[]{userPhone});
        if (cursor.moveToFirst()) {
            do {
                list.add(new Flower(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getDouble(3),
                        cursor.getInt(4) == 1,
                        cursor.getString(5),
                        cursor.getString(6),
                        cursor.getDouble(7),
                        cursor.getInt(8),
                        cursor.getInt(9)
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
}