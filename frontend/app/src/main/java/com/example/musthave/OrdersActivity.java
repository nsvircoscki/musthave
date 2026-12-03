package com.example.musthave;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.musthave.data.OrderStatus;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.example.musthave.ui.BottomNav;
import com.example.musthave.ui.ImageLoader;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrdersActivity extends BaseActivity {

    private LinearLayout container;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ThemeManager.layout(this, R.layout.recent_orders_activity, R.layout.recent_orders_activity_hk));

        container = findViewById(R.id.ordersContainer);
        emptyView = findViewById(R.id.ordersEmpty);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        BottomNav.setup(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNav.refresh(this);
        load();
    }

    private void load() {
        ApiClient.get(this).orders().enqueue(new Callback<List<ApiModels.OrderResponse>>() {
            @Override
            public void onResponse(@NonNull Call<List<ApiModels.OrderResponse>> call,
                                   @NonNull Response<List<ApiModels.OrderResponse>> response) {
                if (isDestroyed()) {
                    return;
                }
                if (response.code() == 401) {
                    Toast.makeText(OrdersActivity.this, "Faça login para ver seus pedidos", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                List<ApiModels.OrderResponse> orders = response.body();
                render(orders != null ? orders : new ArrayList<>());
            }

            @Override
            public void onFailure(@NonNull Call<List<ApiModels.OrderResponse>> call, @NonNull Throwable t) {
                if (!isDestroyed()) {
                    Toast.makeText(OrdersActivity.this, ApiModels.NETWORK_ERROR, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void render(List<ApiModels.OrderResponse> orders) {
        container.removeAllViews();
        emptyView.setVisibility(orders.isEmpty() ? View.VISIBLE : View.GONE);

        List<ApiModels.OrderResponse> newestFirst = new ArrayList<>(orders);
        newestFirst.sort((a, b) -> Long.compare(b.id, a.id));

        int cardLayout = ThemeManager.layout(this, R.layout.layout_recent_order_card, R.layout.layout_recent_order_card_hk);
        float density = getResources().getDisplayMetrics().density;
        for (int i = 0; i < newestFirst.size(); i++) {
            ApiModels.OrderResponse order = newestFirst.get(i);
            View card = getLayoutInflater().inflate(cardLayout, container, false);
            if (i > 0) {
                ((ViewGroup.MarginLayoutParams) card.getLayoutParams()).topMargin = Math.round(20 * density);
            }
            bindCard(card, order, density);
            container.addView(card);
        }
    }

    private void bindCard(View card, ApiModels.OrderResponse order, float density) {
        OrderStatus status = OrderStatus.of(order.createdAt);
        List<ApiModels.OrderLine> items = order.items != null ? order.items : new ArrayList<>();

        int pieces = 0;
        for (ApiModels.OrderLine line : items) {
            pieces += line.quantity;
        }
        String first = items.isEmpty() ? "" : items.get(0).name;

        ((TextView) card.findViewById(R.id.orderNumber)).setText("Pedido #" + order.id);
        TextView summary = card.findViewById(R.id.orderBrand);
        summary.setText((pieces == 1 ? "1 peça" : pieces + " peças") + (first.isEmpty() ? "" : " · " + first));
        summary.setMaxLines(1);
        summary.setEllipsize(TextUtils.TruncateAt.END);
        summary.setMaxWidth(Math.round(190 * density));
        ((TextView) card.findViewById(R.id.orderStatus)).setText(status.shortLabel());

        ImageView image = card.findViewById(R.id.orderImage);
        if (!items.isEmpty() && items.get(0).imageUrl != null) {
            ImageLoader.load(image, items.get(0).imageUrl);
        }

        card.setForeground(getDrawable(android.R.drawable.list_selector_background));
        card.setContentDescription("Pedido " + order.id + ", " + status.title() + ". Toque para ver o rastreio");
        card.setOnClickListener(v -> startActivity(OrderTrackingActivity.intent(this, order.id)));
    }
}
