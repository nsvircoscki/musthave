package com.example.musthave;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.example.musthave.data.ClothingItem;
import com.example.musthave.data.ClothingRepository;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.api.ApiCallback;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.ui.BottomNav;
import com.example.musthave.ui.ClothingDetailsSheet;
import com.example.musthave.ui.ClothingPagerAdapter;
import com.example.musthave.ui.Sheets;

import java.util.ArrayList;
import java.util.List;

public class OutfitActivity extends BaseActivity {

    private static final long ANIM_MS = 350;

    private static class Slot {
        final ViewPager2 pager;
        final String category;
        final String label;
        boolean hasItems;

        Slot(ViewPager2 pager, String category, String label) {
            this.pager = pager;
            this.category = category;
            this.label = label;
        }
    }

    private final List<Slot> slots = new ArrayList<>();
    private ViewPager2 topPager;
    private ViewPager2 activePager;
    private Slot focused;
    private boolean offlineWarningShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ThemeManager.layout(this, R.layout.outfit_activity, R.layout.outfit_activity_hk));

        ClothingRepository repository = new ClothingRepository(this);

        setupSlot(R.id.hatPager, repository, ClothingItem.CATEGORY_HAT, "Bonés", 0);
        setupSlot(R.id.topPager, repository, ClothingItem.CATEGORY_TOP, "Partes de cima", 0);
        setupSlot(R.id.pantsPager, repository, ClothingItem.CATEGORY_PANTS, "Calças", 0);
        setupSlot(R.id.shoesPager, repository, ClothingItem.CATEGORY_SHOES, "Tênis", 90);
        topPager = findViewById(R.id.topPager);
        activePager = topPager;

        findViewById(R.id.leftArrowButton).setOnClickListener(v -> move(-1));
        findViewById(R.id.rightArrowButton).setOnClickListener(v -> move(+1));
        findViewById(R.id.settingsIcon).setOnClickListener(this::showFilterSheet);

        BottomNav.setup(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNav.refresh(this);
    }

    private void setupSlot(int viewId, ClothingRepository repository, String category, String label,
                           int localRotation) {
        ViewPager2 pager = findViewById(viewId);
        if (pager == null) {
            return;
        }
        Slot slot = new Slot(pager, category, label);
        slots.add(slot);

        pager.setOffscreenPageLimit(1);
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageScrollStateChanged(int state) {
                if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                    activePager = pager;
                }
            }
        });
        repository.getByCategory(category, (items, fromApi) -> {
            if (isDestroyed()) {
                return;
            }
            if (!fromApi && !offlineWarningShown) {
                offlineWarningShown = true;
                Toast.makeText(this, "Sem conexão com a API: mostrando roupas de exemplo",
                        Toast.LENGTH_LONG).show();
            }
            slot.hasItems = !items.isEmpty();
            pager.setAdapter(new ClothingPagerAdapter(items, localRotation,
                    item -> {
                        activePager = pager;
                        ClothingDetailsSheet.show(this, item, null);
                    },
                    this::like));
        });
    }

    private boolean like(ClothingItem item) {
        if (SessionManager.currentUserId(this) == -1) {
            Toast.makeText(this, "Faça login para curtir roupas", Toast.LENGTH_SHORT).show();
            return false;
        }
        Long clothingId = item.apiId();
        if (clothingId == null) {
            Toast.makeText(this, "Roupa de exemplo: conecte à API para curtir", Toast.LENGTH_SHORT).show();
            return false;
        }
        ApiClient.get(this).saveItem(clothingId).enqueue(new ApiCallback<Void>(this) {
            @Override
            protected void onSuccess(Void body) {
                Toast.makeText(OutfitActivity.this, "Curtida! Está nos seus favoritos", Toast.LENGTH_SHORT).show();
            }
        });
        return true;
    }

    private void showFilterSheet(View anchor) {
        BottomSheetDialog dialog = Sheets.create(this, R.layout.sheet_filter);
        View sheet = dialog.findViewById(R.id.filterSheet);

        bindFilterOption(dialog, sheet, R.id.filterHat, ClothingItem.CATEGORY_HAT);
        bindFilterOption(dialog, sheet, R.id.filterTop, ClothingItem.CATEGORY_TOP);
        bindFilterOption(dialog, sheet, R.id.filterPants, ClothingItem.CATEGORY_PANTS);
        bindFilterOption(dialog, sheet, R.id.filterShoes, ClothingItem.CATEGORY_SHOES);

        TextView all = sheet.findViewById(R.id.filterAll);
        if (focused == null) {
            all.setBackgroundResource(R.drawable.bg_checkout_button);
            all.setTextColor(Color.WHITE);
        }
        all.setOnClickListener(v -> {
            dialog.dismiss();
            focus(null);
        });
        dialog.show();
    }

    private void bindFilterOption(BottomSheetDialog dialog, View sheet, int optionId, String category) {
        View option = sheet.findViewById(optionId);
        Slot slot = slotFor(category);
        if (slot == null || !slot.hasItems) {
            option.setVisibility(View.INVISIBLE);
            return;
        }
        boolean selected = slot == focused;
        option.setBackgroundResource(selected ? R.drawable.bg_filter_option_selected : R.drawable.bg_filter_option);
        option.setContentDescription(slot.label + (selected ? ", selecionado" : ""));
        option.setOnClickListener(v -> {
            dialog.dismiss();
            focus(slot);
        });
    }

    private Slot slotFor(String category) {
        for (Slot slot : slots) {
            if (slot.category.equals(category)) {
                return slot;
            }
        }
        return null;
    }

    private void focus(Slot target) {
        focused = target;
        View root = findViewById(android.R.id.content);
        int width = root.getWidth();

        View topBar = findViewById(R.id.settingsIcon);
        View bottomBar = findViewById(R.id.bottomNavigationView);
        if (bottomBar == null) {
            bottomBar = findViewById(R.id.bottomNav);
        }
        float areaTop = topBar != null ? topBar.getBottom() : 0;
        float areaBottom = bottomBar != null ? bottomBar.getTop() : root.getHeight();
        float areaCenter = (areaTop + areaBottom) / 2f;
        float areaHeight = areaBottom - areaTop;

        int side = 0;
        for (Slot slot : slots) {
            ViewPager2 pager = slot.pager;
            pager.animate().cancel();
            if (target == null) {
                pager.setVisibility(View.VISIBLE);
                pager.animate()
                        .alpha(1f).translationX(0f).translationY(0f).scaleX(1f).scaleY(1f)
                        .setDuration(ANIM_MS).setInterpolator(new DecelerateInterpolator())
                        .withEndAction(null)
                        .start();
            } else if (slot == target) {
                float pagerCenter = pager.getTop() + pager.getHeight() / 2f;
                float scale = Math.min(0.65f * areaHeight / pager.getHeight(),
                        0.7f * width / pager.getWidth());
                scale = Math.max(1f, Math.min(scale, 2f));
                pager.setVisibility(View.VISIBLE);
                pager.animate()
                        .alpha(1f).translationX(0f).translationY(areaCenter - pagerCenter)
                        .scaleX(scale).scaleY(scale)
                        .setDuration(ANIM_MS).setInterpolator(new DecelerateInterpolator())
                        .withEndAction(null)
                        .start();
            } else {
                float out = (side++ % 2 == 0 ? -1 : 1) * width;
                pager.animate()
                        .alpha(0f).translationX(out)
                        .setDuration(ANIM_MS).setInterpolator(new DecelerateInterpolator())
                        .withEndAction(() -> pager.setVisibility(View.INVISIBLE))
                        .start();
            }
        }
        activePager = target != null ? target.pager : topPager;
    }

    private void move(int delta) {
        if (activePager == null || activePager.getAdapter() == null) {
            return;
        }
        int count = activePager.getAdapter().getItemCount();
        if (count == 0) {
            return;
        }
        int next = (activePager.getCurrentItem() + delta + count) % count;
        activePager.setCurrentItem(next, true);
    }
}
