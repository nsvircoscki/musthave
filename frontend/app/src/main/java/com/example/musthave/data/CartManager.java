package com.example.musthave.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class CartManager {

    public static class Entry {
        public String id;
        public String category;
        public String name;
        public String brand;
        public String price;
        public BigDecimal amount;
        public String currency;
        public String imageUrl;
        public String productUrl;
        public int quantity;

        public ClothingItem toItem() {
            return new ClothingItem(id, category, name, brand, price, amount, currency, imageUrl, productUrl);
        }
    }

    private static final String PREFS = "musthave_cart";
    private static final Gson GSON = new Gson();

    private CartManager() {
    }

    public static void add(Context context, ClothingItem item) {
        List<Entry> entries = list(context);
        for (Entry e : entries) {
            if (e.id.equals(item.id)) {
                e.quantity++;
                save(context, entries);
                return;
            }
        }
        Entry e = new Entry();
        e.id = item.id;
        e.category = item.category;
        e.name = item.name;
        e.brand = item.brand;
        e.price = item.price;
        e.amount = item.amount;
        e.currency = item.currency;
        e.imageUrl = item.imageUrl;
        e.productUrl = item.productUrl;
        e.quantity = 1;
        entries.add(e);
        save(context, entries);
    }

    public static void setQuantity(Context context, String itemId, int quantity) {
        List<Entry> entries = list(context);
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).id.equals(itemId)) {
                if (quantity <= 0) {
                    entries.remove(i);
                } else {
                    entries.get(i).quantity = quantity;
                }
                break;
            }
        }
        save(context, entries);
    }

    public static void clear(Context context) {
        prefs(context).edit().remove(key(context)).apply();
    }

    public static List<Entry> list(Context context) {
        String json = prefs(context).getString(key(context), null);
        if (json == null) {
            return new ArrayList<>();
        }
        try {
            List<Entry> entries = GSON.fromJson(json, new TypeToken<List<Entry>>() { }.getType());
            return entries != null ? entries : new ArrayList<>();
        } catch (RuntimeException e) {
            return new ArrayList<>();
        }
    }

    public static int count(Context context) {
        int total = 0;
        for (Entry e : list(context)) {
            total += e.quantity;
        }
        return total;
    }

    private static void save(Context context, List<Entry> entries) {
        prefs(context).edit().putString(key(context), GSON.toJson(entries)).apply();
    }

    private static String key(Context context) {
        return "cart_v2_" + SessionManager.currentUserId(context);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
