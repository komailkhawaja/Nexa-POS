package com.example.nexapos;

import android.content.Context;

import java.util.Locale;

public final class MoneyFormatter {
    private MoneyFormatter() { }

    public static String format(Context context, double amount) {
        return String.format(Locale.getDefault(),
                context.getString(R.string.currency_format), amount);
    }
}
