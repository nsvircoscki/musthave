package com.example.musthave;

import android.os.Bundle;

import com.example.musthave.ui.BottomNav;

public class CatalogActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ThemeManager.layout(this, R.layout.catalog_activity, R.layout.catalog_activity_hk));
        BottomNav.setup(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNav.refresh(this);
    }
}
