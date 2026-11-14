package com.example.java2;

import java.io.Serializable;

public class Flower implements Serializable {
    private int id;
    private String name;
    private String category;
    private double price;
    private boolean isAvailable;
    private String description;
    private String imageResName;
    private double rating;
    private int reviewsCount;
    private int salesCount;

    public Flower(int id, String name, String category, double price, boolean isAvailable,
                  String description, String imageResName, double rating, int reviewsCount, int salesCount) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.isAvailable = isAvailable;
        this.description = description;
        this.imageResName = imageResName;
        this.rating = rating;
        this.reviewsCount = reviewsCount;
        this.salesCount = salesCount;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
    public boolean isAvailable() { return isAvailable; }
    public String getDescription() { return description; }
    public String getImageResName() { return imageResName; }
    public double getRating() { return rating; }
    public int getReviewsCount() { return reviewsCount; }
    public int getSalesCount() { return salesCount; }
}