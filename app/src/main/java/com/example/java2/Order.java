package com.example.java2;

import java.io.Serializable;

public class Order implements Serializable {
    private int id;
    private String userPhone;
    private String flowerName;
    private double price;
    private String address;
    private String status;

    public Order(int id, String userPhone, String flowerName, double price, String address, String status) {
        this.id = id;
        this.userPhone = userPhone;
        this.flowerName = flowerName;
        this.price = price;
        this.address = address;
        this.status = status;
    }

    public int getId() { return id; }
    public String getUserPhone() { return userPhone; }
    public String getFlowerName() { return flowerName; }
    public double getPrice() { return price; }
    public String getAddress() { return address; }
    public String getStatus() { return status; }
}