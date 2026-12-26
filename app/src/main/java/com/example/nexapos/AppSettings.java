package com.example.nexapos;

import android.content.Context;
import android.content.SharedPreferences;

/** The one SharedPreferences file of the Settings screen, with the default values. */
public final class AppSettings {
    private AppSettings() { }
    public static SharedPreferences get(Context c) {
        return c.getSharedPreferences("nexa_settings", Context.MODE_PRIVATE);
    }
    public static String shopName(Context c) { return get(c).getString("shop_name", "Nexa POS"); }
    public static String currency(Context c) { return get(c).getString("currency", "Rs"); }
    public static int lowStock(Context c) { return get(c).getInt("low_stock", 10); }
    public static int discount(Context c) { return get(c).getInt("discount", 0); }
}
