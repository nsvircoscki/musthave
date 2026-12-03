package com.example.musthave;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musthave.data.ClothingItem;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.api.ApiCallback;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.example.musthave.ui.ClothingDetailsSheet;
import com.example.musthave.ui.SavedGridAdapter;

import java.util.ArrayList;
import java.util.List;

public class FavoritesActivity extends BaseActivity {

    private SavedGridAdapter adapter;
    private TextView countView;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (SessionManager.currentUserId(this) == -1) {
            Toast.makeText(this, "Faça login para ver seus favoritos", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.favorites_activity);
        countView = findViewById(R.id.favoritesCount);
        emptyView = findViewById(R.id.favoritesEmpty);
        findViewById(R.id.favoritesBackButton).setOnClickListener(v -> finish());

        RecyclerView grid = findViewById(R.id.favoritesGrid);
        grid.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new SavedGridAdapter(item -> ClothingDetailsSheet.show(this, item, this::refresh));
        grid.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adapter != null) {
            refresh();
        }
    }

    private void refresh() {
        countView.setText("");
        ApiClient.get(this).savedItems().enqueue(new ApiCallback<List<ApiModels.ClothingResponse>>(this) {
            @Override
            protected void onSuccess(List<ApiModels.ClothingResponse> body) {
                List<ClothingItem> items = new ArrayList<>();
                if (body != null) {
                    for (ApiModels.ClothingResponse c : body) {
                        items.add(ClothingItem.fromApi(c));
                    }
                }
                show(items);
            }

            @Override
            protected void onError(int status, String message) {
                show(new ArrayList<>());
                emptyView.setText(message);
            }
        });
    }

    private void show(List<ClothingItem> items) {
        adapter.submit(items);
        countView.setText(items.size() == 1 ? "1 peça" : items.size() + " peças");
        emptyView.setText("Nenhum favorito ainda.\nDê dois toques numa roupa para curtir.");
        emptyView.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
