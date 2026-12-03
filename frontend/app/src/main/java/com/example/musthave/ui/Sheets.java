package com.example.musthave.ui;

import android.app.Activity;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public final class Sheets {

    private Sheets() {
    }

    public static BottomSheetDialog create(Activity activity, int layoutId) {
        BottomSheetDialog dialog = new BottomSheetDialog(activity);
        View content = activity.getLayoutInflater().inflate(layoutId, null);
        dialog.setContentView(content);
        dialog.getBehavior().setState(BottomSheetBehavior.STATE_EXPANDED);
        dialog.getBehavior().setSkipCollapsed(true);

        int left = content.getPaddingLeft();
        int top = content.getPaddingTop();
        int right = content.getPaddingRight();
        int bottom = content.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(content, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.navigationBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(left, top, right, bottom + bars.bottom);
            return insets;
        });
        return dialog;
    }
}
