package com.example.musthave.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.example.musthave.CheckoutActivity;
import com.example.musthave.FavoritesActivity;
import com.example.musthave.OutfitActivity;
import com.example.musthave.ProfileActivity;
import com.example.musthave.R;
import com.example.musthave.SocialActivity;
import com.example.musthave.data.CartManager;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.User;

import java.io.File;

public final class BottomNav {

    private BottomNav() {
    }

    public static void setup(Activity activity) {
        bind(activity, R.id.navCommunity, SocialActivity.class);
        bind(activity, R.id.navGrid, OutfitActivity.class);
        bind(activity, R.id.navFav, FavoritesActivity.class);
        bind(activity, R.id.navProfile, ProfileActivity.class);
        bind(activity, R.id.favoritesButton, FavoritesActivity.class);
        bind(activity, R.id.bagIcon, CheckoutActivity.class);
        refresh(activity);
    }

    public static void refresh(Activity activity) {
        updateProfilePhoto(activity);
        updateBagBadge(activity);
    }

    private static void updateProfilePhoto(Activity activity) {
        ImageView button = activity.findViewById(R.id.navProfile);
        if (button == null) {
            return;
        }
        if (button.getTag(R.id.navProfile) == null) {
            button.setTag(R.id.navProfile, button.getDrawable());
        }
        User user = SessionManager.currentUser(activity);
        if (user != null && user.photoPath != null && new File(user.photoPath).exists()) {
            int size = Math.round(30 * activity.getResources().getDisplayMetrics().density);
            Glide.with(button)
                    .load(new File(user.photoPath))
                    .override(size, size)
                    .circleCrop()
                    .into(button);
        } else {
            Glide.with(button).clear(button);
            button.setImageDrawable((Drawable) button.getTag(R.id.navProfile));
        }
    }

    private static void updateBagBadge(Activity activity) {
        TextView badge = activity.findViewById(R.id.bagBadge);
        if (badge == null) {
            return;
        }
        int count = CartManager.count(activity);
        badge.setVisibility(count > 0 ? View.VISIBLE : View.GONE);
        badge.setText(count > 9 ? "9+" : String.valueOf(count));
    }

    private static void bind(Activity activity, int viewId, Class<? extends Activity> target) {
        View button = activity.findViewById(viewId);
        if (button == null) {
            return;
        }
        button.setOnClickListener(v -> {
            if (!target.isInstance(activity)) {
                Intent intent = new Intent(activity, target);
                intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                activity.startActivity(intent);
            }
        });
    }
}
