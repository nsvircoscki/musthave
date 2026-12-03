package com.example.musthave.ui;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.musthave.CheckoutActivity;
import com.example.musthave.R;
import com.example.musthave.ThemeManager;
import com.example.musthave.data.CartManager;
import com.example.musthave.data.ClothingItem;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.api.ApiCallback;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public final class ClothingDetailsSheet {

    public interface OnSavedChangedListener {
        void onSavedChanged();
    }

    private static final int HK_PINK = Color.parseColor("#FF7294");

    private ClothingDetailsSheet() {
    }

    public static void show(Activity activity, ClothingItem item, OnSavedChangedListener listener) {
        BottomSheetDialog dialog = Sheets.create(activity, R.layout.sheet_clothing_details);

        ImageView image = dialog.findViewById(R.id.sheetImage);
        TextView name = dialog.findViewById(R.id.sheetName);
        TextView brand = dialog.findViewById(R.id.sheetBrand);
        TextView price = dialog.findViewById(R.id.sheetPrice);
        TextView cartButton = dialog.findViewById(R.id.sheetBuyButton);
        TextView saveButton = dialog.findViewById(R.id.sheetSaveButton);
        TextView storeLink = dialog.findViewById(R.id.sheetStoreLink);

        if (ThemeManager.isHelloKitty(activity)) {
            cartButton.setBackgroundTintList(ColorStateList.valueOf(HK_PINK));
            brand.setTextColor(HK_PINK);
            storeLink.setTextColor(HK_PINK);
        }

        ImageLoader.load(image, item.imageUrl);
        name.setText(item.name);
        brand.setText(item.brand);
        price.setText(item.price);

        cartButton.setOnClickListener(v -> {
            if (SessionManager.currentUserId(activity) == -1) {
                Toast.makeText(activity, "Faça login para comprar", Toast.LENGTH_SHORT).show();
                return;
            }
            CartManager.add(activity, item);
            BottomNav.refresh(activity);
            dialog.dismiss();
            activity.startActivity(new Intent(activity, CheckoutActivity.class));
        });

        storeLink.setOnClickListener(v -> openLink(activity, item.productUrl));

        Long clothingId = item.apiId();
        boolean loggedIn = SessionManager.currentUserId(activity) != -1;
        boolean[] saved = {false};
        updateSaveButton(saveButton, false);

        if (loggedIn && clothingId != null) {
            saveButton.setEnabled(false);
            ApiClient.get(activity).savedItem(clothingId).enqueue(new ApiCallback<ApiModels.ClothingResponse>(activity) {
                @Override
                protected void onSuccess(ApiModels.ClothingResponse body) {
                    saved[0] = true;
                    saveButton.setEnabled(true);
                    updateSaveButton(saveButton, true);
                }

                @Override
                protected void onError(int status, String message) {
                    saveButton.setEnabled(true);
                    if (status != 404) {
                        super.onError(status, message);
                    }
                }
            });
        }

        saveButton.setOnClickListener(v -> {
            if (!loggedIn) {
                Toast.makeText(activity, "Faça login para salvar roupas", Toast.LENGTH_SHORT).show();
                return;
            }
            if (clothingId == null) {
                Toast.makeText(activity, "Roupa de exemplo: conecte à API para salvar", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean save = !saved[0];
            saveButton.setEnabled(false);
            ApiCallback<Void> callback = new ApiCallback<Void>(activity) {
                @Override
                protected void onSuccess(Void body) {
                    saved[0] = save;
                    saveButton.setEnabled(true);
                    updateSaveButton(saveButton, save);
                    if (listener != null) {
                        listener.onSavedChanged();
                    }
                }

                @Override
                protected void onError(int status, String message) {
                    saveButton.setEnabled(true);
                    super.onError(status, message);
                }
            };
            if (save) {
                ApiClient.get(activity).saveItem(clothingId).enqueue(callback);
            } else {
                ApiClient.get(activity).removeSavedItem(clothingId).enqueue(callback);
            }
        });

        dialog.show();
    }

    public static void openLink(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, "Nenhum navegador encontrado para abrir o link", Toast.LENGTH_SHORT).show();
        }
    }

    private static void updateSaveButton(TextView button, boolean isSaved) {
        button.setText(isSaved ? "Salvo" : "Salvar");
        button.setCompoundDrawablesRelativeWithIntrinsicBounds(
                isSaved ? R.drawable.ic_heart_filled : R.drawable.ic_heart, 0, 0, 0);
        button.setContentDescription(isSaved ? "Remover dos favoritos" : "Salvar nos favoritos");
    }
}
