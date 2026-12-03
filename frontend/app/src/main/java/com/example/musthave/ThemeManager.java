package com.example.musthave;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.LayoutRes;

public final class ThemeManager {

    private static final String PREFS = "musthave_prefs";
    private static final String KEY_HELLO_KITTY = "hello_kitty_mode";

    private ThemeManager() {
    }

    public static boolean isHelloKitty(Context context) {
        return prefs(context).getBoolean(KEY_HELLO_KITTY, false);
    }

    public static void setHelloKitty(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_HELLO_KITTY, enabled).apply();
    }

    @LayoutRes
    public static int layout(Context context, @LayoutRes int normal, @LayoutRes int helloKitty) {
        return isHelloKitty(context) ? helloKitty : normal;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
