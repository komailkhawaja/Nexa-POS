package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public final class SaleRecord {
    private final int id;
    private final String productName;
    private final String customerName;
    private final int quantity;
    private final double price;
    private final int discount;
    private final double total;
    private final String paymentMethod;
    private final String dateTime;

    public SaleRecord(int id, String productName, String customerName, int quantity, double price,
                      int discount, double total, String paymentMethod, String dateTime) {
        this.id = id;
        this.productName = productName;
        this.customerName = customerName;
        this.quantity = quantity;
        this.price = price;
        this.discount = discount;
        this.total = total;
        this.paymentMethod = paymentMethod;
        this.dateTime = dateTime;
    }

    public int getId() { return id; }
    public String getProductName() { return productName; }
    public String getCustomerName() { return customerName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getDiscount() { return discount; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getDateTime() { return dateTime; }

    @Override
    public String toString() {
        return String.format(Locale.getDefault(),
                "%s · %s · %s × %d · %s · %s · Rs %,.2f",
                dateTime, customerName, productName, quantity, discount + "% off",
                paymentMethod, total);
    }

    public static ArrayList<SaleRecord> listFromJson(String text) throws JSONException {
        JSONArray array = new JSONArray(text);
        ArrayList<SaleRecord> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.getJSONObject(i);
            list.add(new SaleRecord(json.optInt("id"), json.optString("product_name"),
                    json.optString("customer_name"), json.optInt("quantity"),
                    json.optDouble("price", 0), json.optInt("discount"),
                    json.optDouble("total", 0), json.optString("payment_method"),
                    json.optString("date_time")));
        }
        return list;
    }
}
