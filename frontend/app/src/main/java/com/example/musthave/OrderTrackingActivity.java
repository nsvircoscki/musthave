package com.example.musthave;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.musthave.data.ClothingRepository;
import com.example.musthave.data.OrderStatus;
import com.example.musthave.data.api.ApiCallback;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.example.musthave.ui.BottomNav;
import com.example.musthave.ui.ImageLoader;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderTrackingActivity extends BaseActivity {

    private static final String EXTRA_ORDER_ID = "order_id";

    public static Intent intent(Context context, long orderId) {
        return new Intent(context, OrderTrackingActivity.class).putExtra(EXTRA_ORDER_ID, orderId);
    }

    private long orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ThemeManager.layout(this, R.layout.order_tracking_activity, R.layout.order_tracking_activity_hk));

        orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, -1);
        ((TextView) findViewById(R.id.titleTextView)).setText("Pedido #" + orderId);
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.trackingProgressFill).setScaleX(0f);
        ((TextView) findViewById(R.id.statusTitle)).setText("Carregando…");
        ((TextView) findViewById(R.id.statusDescription)).setText("");
        BottomNav.setup(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        BottomNav.refresh(this);
        load();
    }

    private void load() {
        ApiClient.get(this).order(orderId).enqueue(new Callback<ApiModels.OrderResponse>() {
            @Override
            public void onResponse(@NonNull Call<ApiModels.OrderResponse> call,
                                   @NonNull Response<ApiModels.OrderResponse> response) {
                if (isDestroyed()) {
                    return;
                }
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(OrderTrackingActivity.this, "Pedido não encontrado", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }
                render(response.body());
            }

            @Override
            public void onFailure(@NonNull Call<ApiModels.OrderResponse> call, @NonNull Throwable t) {
                if (!isDestroyed()) {
                    Toast.makeText(OrderTrackingActivity.this, ApiModels.NETWORK_ERROR, Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void render(ApiModels.OrderResponse order) {
        OrderStatus status = OrderStatus.of(order.createdAt);

        ((TextView) findViewById(R.id.storeName)).setText("Must Have");
        ((TextView) findViewById(R.id.storeAddress)).setText("Feito em " + status.createdAtText());
        ((TextView) findViewById(R.id.storeStatus)).setText(status.shortLabel());
        ((TextView) findViewById(R.id.statusTitle)).setText(status.title());
        ((TextView) findViewById(R.id.statusDescription)).setText(status.description());
        ((TextView) findViewById(R.id.trackingHistory)).setText(status.history());

        View cancelButton = findViewById(R.id.cancelOrderButton);
        cancelButton.setVisibility(status.canCancel() ? View.VISIBLE : View.GONE);
        cancelButton.setOnClickListener(v -> confirmCancel());

        findViewById(R.id.trackingProgressFill).animate()
                .scaleX(status.progress())
                .setDuration(600)
                .start();

        LinearLayout itemsContainer = findViewById(R.id.itemsContainer);
        itemsContainer.removeAllViews();
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        if (order.items != null) {
            for (ApiModels.OrderLine line : order.items) {
                itemsContainer.addView(row(line, itemsContainer));
                BigDecimal price = line.price != null ? line.price : BigDecimal.ZERO;
                totals.merge(line.currency != null ? line.currency : "BRL",
                        price.multiply(BigDecimal.valueOf(line.quantity)), BigDecimal::add);
            }
        }
        ((TextView) findViewById(R.id.itemsTotalValue)).setText(formatTotals(totals));
    }

    private void confirmCancel() {
        new AlertDialog.Builder(this)
                .setTitle("Cancelar pedido #" + orderId + "?")
                .setMessage("O pedido será removido de Meus pedidos.")
                .setNegativeButton("Voltar", null)
                .setPositiveButton("Cancelar pedido", (d, w) -> cancelOrder())
                .show();
    }

    private void cancelOrder() {
        findViewById(R.id.cancelOrderButton).setEnabled(false);
        ApiClient.get(this).cancelOrder(orderId).enqueue(new ApiCallback<Void>(this) {
            @Override
            protected void onSuccess(Void body) {
                Toast.makeText(OrderTrackingActivity.this, "Pedido #" + orderId + " cancelado", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            protected void onError(int status, String message) {
                findViewById(R.id.cancelOrderButton).setEnabled(true);
                super.onError(status, message);
                load();
            }
        });
    }

    private View row(ApiModels.OrderLine line, LinearLayout parent) {
        View row = getLayoutInflater().inflate(R.layout.item_order_line, parent, false);
        ImageView image = row.findViewById(R.id.lineImage);
        if (line.imageUrl != null) {
            ImageLoader.load(image, line.imageUrl);
        }
        ((TextView) row.findViewById(R.id.lineName)).setText(line.name);
        ((TextView) row.findViewById(R.id.lineQuantity)).setText("Quantidade: " + line.quantity);
        ((TextView) row.findViewById(R.id.linePrice)).setText(ClothingRepository.formatPrice(line.price, line.currency));
        return row;
    }

    private static String formatTotals(Map<String, BigDecimal> totals) {
        if (totals.isEmpty()) {
            return ClothingRepository.formatPrice(BigDecimal.ZERO, "BRL");
        }
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, BigDecimal> e : totals.entrySet()) {
            if (text.length() > 0) {
                text.append(" + ");
            }
            text.append(ClothingRepository.formatPrice(e.getValue(), e.getKey()));
        }
        return text.toString();
    }
}
