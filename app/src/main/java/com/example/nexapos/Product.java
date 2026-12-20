package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public final class Product {
    private final int id;
    private final String name;
    private final String category;
    private final double salePrice;
    private double purchasePrice;
    private int quantity;
    private final boolean taxable;

    public Product(int id, String name, String category, double salePrice, double purchasePrice,
                   int quantity, boolean taxable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.salePrice = salePrice;
        this.purchasePrice = purchasePrice;
        this.quantity = quantity;
        this.taxable = taxable;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public double getSalePrice() { return salePrice; }
    public double getPurchasePrice() { return purchasePrice; }
    public int getQuantity() { return quantity; }
    public boolean isTaxable() { return taxable; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public static Product fromJson(JSONObject json) {
        return new Product(json.optInt("id"), json.optString("name"),
                json.optString("category"), json.optDouble("sale_price", 0),
                json.optDouble("purchase_price", 0), json.optInt("quantity"),
                json.optBoolean("taxable", false));
    }

    public static ArrayList<Product> listFromJson(String text) throws JSONException {
        JSONArray array = new JSONArray(text);
        ArrayList<Product> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            list.add(fromJson(array.getJSONObject(i)));
        }
        return list;
    }
}
