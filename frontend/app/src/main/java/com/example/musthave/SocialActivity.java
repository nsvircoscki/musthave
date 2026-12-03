package com.example.musthave;

import android.os.Bundle;

public class SocialActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.social_activity);
        findViewById(R.id.socialBackButton).setOnClickListener(v -> finish());
    }
}
