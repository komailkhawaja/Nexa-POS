package com.example.nexapos;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

public final class Customer {
    private final String name;
    private final String phone;
    private final String address;
    private final String type;

    public Customer(String name, String phone, String address, String type) {
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.type = type;
    }

    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getType() { return type; }

    @Override
    public String toString() {
        return name + " · " + phone;
    }

    public static ArrayList<Customer> listFromJson(String text) throws JSONException {
        JSONArray array = new JSONArray(text);
        ArrayList<Customer> list = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            JSONObject json = array.getJSONObject(i);
            list.add(new Customer(json.optString("name"), json.optString("phone"),
                    json.optString("address"), json.optString("type")));
        }
        return list;
    }
}
