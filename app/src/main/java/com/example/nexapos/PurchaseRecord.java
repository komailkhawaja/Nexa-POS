package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public final class PurchaseRecord {
    private final int id;
    private final String productName;
    private final int quantity;
    private final double price;
    private final double total;
    private final String paymentStatus;
    private final String dateTime;

    public PurchaseRecord(int id, String productName, int quantity, double price, double total,
                          String paymentStatus, String dateTime) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
        this.total = total;
        this.paymentStatus = paymentStatus;
        this.dateTime = dateTime;
    }

    public int getId() { return id; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public double getTotal() { return total; }
    public String getPaymentStatus() { return paymentStatus; }
    public String getDateTime() { return dateTime; }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(),
                "%s · %s × %d · %s · Rs %,.2f",
                dateTime, productName, quantity, paymentStatus, total);
    }

    public static ArrayList<PurchaseRecord> listFromJson(String text) throws JSONException {
        JSONArray array = new JSONArray(text);
        ArrayList<PurchaseRecord> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.getJSONObject(i);
            list.add(new PurchaseRecord(json.optInt("id"), json.optString("product_name"),
                    json.optInt("quantity"), json.optDouble("price", 0),
                    json.optDouble("total", 0), json.optString("payment_status"),
                    json.optString("date_time")));
        }
        return list;
    }
}
