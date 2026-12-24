package com.example.nexapos;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

/** All saved settings live in one SharedPreferences file. */
public final class AppSettings {
    private AppSettings() { }

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("nexa_settings", Context.MODE_PRIVATE);
    }

    static int lowStock(Context c) { return prefs(c).getInt("low_stock", 10); }

    static int discount(Context c) { return prefs(c).getInt("discount", 0); }

    /** The amount with the chosen currency symbol in front. */
    static String money(Context c, double value) {
        return prefs(c).getString("currency", "Rs") + " "
                + String.format(Locale.getDefault(), "%,.2f", value);
    }
}
