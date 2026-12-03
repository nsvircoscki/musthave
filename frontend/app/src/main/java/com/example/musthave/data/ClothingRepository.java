package com.example.musthave.data;

import android.content.Context;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ClothingRepository {

    public interface Listener {
        void onLoaded(List<ClothingItem> items, boolean fromApi);
    }

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final Context context;
    private final String packageName;

    public ClothingRepository(Context context) {
        this.context = context.getApplicationContext();
        this.packageName = context.getPackageName();
    }

    public void getByCategory(String category, Listener listener) {
        ApiClient.get(context).clothes(category).enqueue(new Callback<List<ApiModels.ClothingResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<ApiModels.ClothingResponse>> call,
                                   @NonNull Response<List<ApiModels.ClothingResponse>> response) {
                List<ApiModels.ClothingResponse> body = response.body();
                if (!response.isSuccessful() || body == null || body.isEmpty()) {
                    listener.onLoaded(sampleByCategory(category), false);
                    return;
                }
                List<ClothingItem> items = new ArrayList<>(body.size());
                for (ApiModels.ClothingResponse c : body) {
                    items.add(new ClothingItem(String.valueOf(c.id), c.category, c.name, c.brand,
                            formatPrice(c.price, c.currency), c.price, c.currency, c.imageUrl, c.productUrl));
                }
                listener.onLoaded(items, true);
            }

            @Override
            public void onFailure(@NonNull Call<List<ApiModels.ClothingResponse>> call, @NonNull Throwable t) {
                listener.onLoaded(sampleByCategory(category), false);
            }
        });
    }

    public static String formatPrice(BigDecimal price, String currency) {
        if (price == null) {
            return "";
        }
        NumberFormat format = NumberFormat.getCurrencyInstance(PT_BR);
        try {
            format.setCurrency(Currency.getInstance(currency != null ? currency : "BRL"));
        } catch (IllegalArgumentException ignored) {
        }
        return format.format(price).replace(' ', ' ');
    }

    private List<ClothingItem> sampleByCategory(String category) {
        List<ClothingItem> result = new ArrayList<>();
        for (ClothingItem item : sampleItems()) {
            if (item.category.equals(category)) {
                result.add(item);
            }
        }
        return result;
    }

    private List<ClothingItem> sampleItems() {
        List<ClothingItem> items = new ArrayList<>();

        items.add(new ClothingItem("hat-1", ClothingItem.CATEGORY_HAT, "Boné Aba Curva", "Marca Exemplo",
                "R$ 89,90", drawable("outfit_cap"), shopSearch("boné aba curva")));
        items.add(new ClothingItem("hat-2", ClothingItem.CATEGORY_HAT, "Bucket Hat", "Marca Exemplo",
                "R$ 79,90", placeholder("Bucket Hat"), shopSearch("bucket hat")));
        items.add(new ClothingItem("hat-3", ClothingItem.CATEGORY_HAT, "Gorro", "Marca Exemplo",
                "R$ 59,90", placeholder("Gorro"), shopSearch("gorro")));

        items.add(new ClothingItem("top-1", ClothingItem.CATEGORY_TOP, "Moletom Oversized", "Marca Exemplo",
                "R$ 249,90", drawable("outfit_hoodie"), shopSearch("moletom oversized")));
        items.add(new ClothingItem("top-2", ClothingItem.CATEGORY_TOP, "Camiseta Básica", "Marca Exemplo",
                "R$ 69,90", placeholder("Camiseta"), shopSearch("camiseta básica")));
        items.add(new ClothingItem("top-3", ClothingItem.CATEGORY_TOP, "Jaqueta Jeans", "Marca Exemplo",
                "R$ 299,90", placeholder("Jaqueta"), shopSearch("jaqueta jeans")));

        items.add(new ClothingItem("pants-1", ClothingItem.CATEGORY_PANTS, "Calça Cargo", "Marca Exemplo",
                "R$ 199,90", drawable("outfit_pants"), shopSearch("calça cargo")));
        items.add(new ClothingItem("pants-2", ClothingItem.CATEGORY_PANTS, "Calça Jeans Reta", "Marca Exemplo",
                "R$ 179,90", placeholder("Jeans"), shopSearch("calça jeans reta")));
        items.add(new ClothingItem("pants-3", ClothingItem.CATEGORY_PANTS, "Bermuda", "Marca Exemplo",
                "R$ 119,90", placeholder("Bermuda"), shopSearch("bermuda")));

        items.add(new ClothingItem("shoes-1", ClothingItem.CATEGORY_SHOES, "Tênis Casual", "Marca Exemplo",
                "R$ 399,90", drawable("outfit_shoes"), shopSearch("tênis casual")));
        items.add(new ClothingItem("shoes-2", ClothingItem.CATEGORY_SHOES, "Tênis de Corrida", "Marca Exemplo",
                "R$ 459,90", placeholder("Corrida"), shopSearch("tênis de corrida")));
        items.add(new ClothingItem("shoes-3", ClothingItem.CATEGORY_SHOES, "Bota", "Marca Exemplo",
                "R$ 349,90", placeholder("Bota"), shopSearch("bota")));

        return items;
    }

    private String drawable(String name) {
        return "android.resource://" + packageName + "/drawable/" + name;
    }

    private static String placeholder(String text) {
        return "https://placehold.co/400x400/png?text=" + Uri.encode(text);
    }

    private static String shopSearch(String query) {
        return "https://www.google.com/search?tbm=shop&q=" + Uri.encode(query);
    }
}
