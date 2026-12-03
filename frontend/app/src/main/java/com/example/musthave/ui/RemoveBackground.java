package com.example.musthave.ui;

import android.graphics.Bitmap;
import android.graphics.Color;

import androidx.annotation.NonNull;

import com.bumptech.glide.load.engine.bitmap_recycle.BitmapPool;
import com.bumptech.glide.load.resource.bitmap.BitmapTransformation;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class RemoveBackground extends BitmapTransformation {

    private static final String ID = "com.example.musthave.ui.RemoveBackground.v1";
    private static final byte[] ID_BYTES = ID.getBytes(StandardCharsets.UTF_8);

    private static final int LIGHT_MIN = 222;
    private static final int MAX_TINT = 24;
    private static final int EDGE_SOFT_MIN = 170;
    private static final float MIN_LIGHT_BORDER = 0.35f;

    @Override
    protected Bitmap transform(@NonNull BitmapPool pool, @NonNull Bitmap source, int outWidth, int outHeight) {
        int w = source.getWidth();
        int h = source.getHeight();
        if (w < 3 || h < 3) {
            return source;
        }
        int[] px = new int[w * h];
        source.getPixels(px, 0, w, 0, 0, w, h);

        boolean removed = hasLightBorder(px, w, h) && floodRemove(px, w, h);
        int[] box = contentBounds(px, w, h);
        if (box == null) {
            return source;
        }
        int left = box[0], top = box[1], right = box[2], bottom = box[3];
        boolean cropped = left > 0 || top > 0 || right < w - 1 || bottom < h - 1;
        if (!removed && !cropped) {
            return source;
        }

        int cw = right - left + 1;
        int ch = bottom - top + 1;
        Bitmap out = pool.get(cw, ch, Bitmap.Config.ARGB_8888);
        out.setHasAlpha(true);
        out.setPixels(px, top * w + left, w, 0, 0, cw, ch);
        return out;
    }

    private static boolean isBackground(int c) {
        if (Color.alpha(c) < 16) {
            return true;
        }
        int r = Color.red(c), g = Color.green(c), b = Color.blue(c);
        int min = Math.min(r, Math.min(g, b));
        int max = Math.max(r, Math.max(g, b));
        return min >= LIGHT_MIN && max - min <= MAX_TINT;
    }

    private static boolean hasLightBorder(int[] px, int w, int h) {
        int light = 0, total = 0;
        for (int x = 0; x < w; x++) {
            light += isBackground(px[x]) ? 1 : 0;
            light += isBackground(px[(h - 1) * w + x]) ? 1 : 0;
            total += 2;
        }
        for (int y = 1; y < h - 1; y++) {
            light += isBackground(px[y * w]) ? 1 : 0;
            light += isBackground(px[y * w + w - 1]) ? 1 : 0;
            total += 2;
        }
        return light >= total * MIN_LIGHT_BORDER;
    }

    private static boolean floodRemove(int[] px, int w, int h) {
        boolean[] visited = new boolean[w * h];
        int[] stack = new int[w * h];
        int size = 0;

        for (int x = 0; x < w; x++) {
            size = push(px, visited, stack, size, x);
            size = push(px, visited, stack, size, (h - 1) * w + x);
        }
        for (int y = 1; y < h - 1; y++) {
            size = push(px, visited, stack, size, y * w);
            size = push(px, visited, stack, size, y * w + w - 1);
        }

        boolean any = false;
        while (size > 0) {
            int i = stack[--size];
            px[i] = Color.TRANSPARENT;
            any = true;
            int x = i % w;
            int y = i / w;
            if (x > 0) size = push(px, visited, stack, size, i - 1);
            if (x < w - 1) size = push(px, visited, stack, size, i + 1);
            if (y > 0) size = push(px, visited, stack, size, i - w);
            if (y < h - 1) size = push(px, visited, stack, size, i + w);
        }
        if (any) {
            softenEdges(px, visited, w, h);
        }
        return any;
    }

    private static int push(int[] px, boolean[] visited, int[] stack, int size, int i) {
        if (!visited[i] && isBackground(px[i])) {
            visited[i] = true;
            stack[size++] = i;
        }
        return size;
    }

    private static void softenEdges(int[] px, boolean[] removed, int w, int h) {
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                int i = y * w + x;
                if (removed[i]) {
                    continue;
                }
                if (!(removed[i - 1] || removed[i + 1] || removed[i - w] || removed[i + w])) {
                    continue;
                }
                int c = px[i];
                int min = Math.min(Color.red(c), Math.min(Color.green(c), Color.blue(c)));
                if (min > EDGE_SOFT_MIN) {
                    int alpha = (255 - min) * 255 / (255 - EDGE_SOFT_MIN);
                    alpha = Math.min(Color.alpha(c), Math.max(alpha, 40));
                    px[i] = (c & 0x00FFFFFF) | (alpha << 24);
                }
            }
        }
    }

    private static int[] contentBounds(int[] px, int w, int h) {
        int left = w, top = h, right = -1, bottom = -1;
        for (int y = 0; y < h; y++) {
            int row = y * w;
            for (int x = 0; x < w; x++) {
                if (Color.alpha(px[row + x]) > 24) {
                    if (x < left) left = x;
                    if (x > right) right = x;
                    if (y < top) top = y;
                    bottom = y;
                }
            }
        }
        return right < 0 ? null : new int[]{left, top, right, bottom};
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof RemoveBackground;
    }

    @Override
    public int hashCode() {
        return ID.hashCode();
    }

    @Override
    public void updateDiskCacheKey(@NonNull MessageDigest messageDigest) {
        messageDigest.update(ID_BYTES);
    }
}
