package com.example.musthave.ui;

import android.graphics.Bitmap;
import android.net.Uri;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.MultiTransformation;
import com.bumptech.glide.load.Transformation;
import com.bumptech.glide.load.resource.bitmap.Rotate;
import com.example.musthave.R;

public final class ImageLoader {

    private static final RemoveBackground REMOVE_BACKGROUND = new RemoveBackground();

    private ImageLoader() {
    }

    public static void load(ImageView view, String imageUrl) {
        load(view, imageUrl, 0);
    }

    @SuppressWarnings("unchecked")
    public static void load(ImageView view, String imageUrl, int rotationDegrees) {
        Transformation<Bitmap> transformation = rotationDegrees == 0
                ? REMOVE_BACKGROUND
                : new MultiTransformation<>(REMOVE_BACKGROUND, new Rotate(rotationDegrees));
        Glide.with(view)
                .load(Uri.parse(imageUrl))
                .transform(transformation)
                .error(R.drawable.ic_bag)
                .into(view);
    }
}
