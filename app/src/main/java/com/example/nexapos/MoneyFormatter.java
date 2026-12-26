package com.example.nexapos;

import android.content.Context;

import java.util.Locale;

public final class MoneyFormatter {
    private MoneyFormatter() { }

    public static String format(Context context, double amount) {
        return AppSettings.currency(context) + String.format(Locale.getDefault(), " %,.2f", amount);
    }
}
