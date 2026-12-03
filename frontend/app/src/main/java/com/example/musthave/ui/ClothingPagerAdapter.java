package com.example.musthave.ui;

import android.annotation.SuppressLint;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musthave.R;
import com.example.musthave.data.ClothingItem;

import java.util.List;

public class ClothingPagerAdapter extends RecyclerView.Adapter<ClothingPagerAdapter.Holder> {

    public interface OnItemClickListener {
        void onItemClick(ClothingItem item);
    }

    public interface OnItemLikeListener {
        boolean onItemLiked(ClothingItem item);
    }

    private final List<ClothingItem> items;
    private final int localImageRotation;
    private final OnItemClickListener clickListener;
    private final OnItemLikeListener likeListener;

    public ClothingPagerAdapter(List<ClothingItem> items, int localImageRotation,
                                OnItemClickListener clickListener, OnItemLikeListener likeListener) {
        this.items = items;
        this.localImageRotation = localImageRotation;
        this.clickListener = clickListener;
        this.likeListener = likeListener;
    }

    public ClothingItem getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_clothing_page, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ClothingItem item = items.get(position);
        holder.item = item;
        boolean isLocal = item.imageUrl.startsWith("android.resource://");
        ImageLoader.load(holder.image, item.imageUrl, isLocal ? localImageRotation : 0);
        holder.image.setContentDescription(item.name + ", " + item.brand
                + ". Toque para ver detalhes, dois toques para curtir");
        holder.heart.setVisibility(View.INVISIBLE);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final ImageView heart;
        ClothingItem item;

        @SuppressLint("ClickableViewAccessibility")
        Holder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.clothingImage);
            heart = itemView.findViewById(R.id.likeHeart);

            image.setOnClickListener(v -> {
                if (item != null) {
                    clickListener.onItemClick(item);
                }
            });

            GestureDetector detector = new GestureDetector(itemView.getContext(),
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onDown(@NonNull MotionEvent e) {
                            return true;
                        }

                        @Override
                        public boolean onSingleTapConfirmed(@NonNull MotionEvent e) {
                            image.performClick();
                            return true;
                        }

                        @Override
                        public boolean onDoubleTap(@NonNull MotionEvent e) {
                            if (item != null && likeListener.onItemLiked(item)) {
                                popHeart();
                            }
                            return true;
                        }
                    });
            image.setOnTouchListener((v, event) -> detector.onTouchEvent(event));
        }

        private void popHeart() {
            heart.animate().cancel();
            heart.setVisibility(View.VISIBLE);
            heart.setAlpha(0f);
            heart.setScaleX(0.3f);
            heart.setScaleY(0.3f);
            heart.animate()
                    .alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(220)
                    .setInterpolator(new OvershootInterpolator())
                    .withEndAction(() -> heart.animate()
                            .alpha(0f)
                            .setStartDelay(350)
                            .setDuration(250)
                            .withEndAction(() -> {
                                heart.setVisibility(View.INVISIBLE);
                                heart.animate().setStartDelay(0);
                            }))
                    .start();
        }
    }
}
