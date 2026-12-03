package com.example.musthave;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.example.musthave.data.CartManager;
import com.example.musthave.data.ClothingRepository;
import com.example.musthave.data.SessionManager;
import com.example.musthave.data.api.ApiClient;
import com.example.musthave.data.api.ApiModels;
import com.example.musthave.ui.ImageLoader;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends BaseActivity {

    private LinearLayout itemsContainer;
    private TextView emptyView;
    private TextView subtotalValue;
    private TextView shippingValue;
    private TextView totalValue;
    private Button checkoutButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(ThemeManager.layout(this,
                R.layout.order_confirmation_activity, R.layout.order_confirmation_activity_hk));

        itemsContainer = findViewById(R.id.cartItemsContainer);
        emptyView = findViewById(R.id.cartEmpty);
        subtotalValue = findViewById(R.id.subtotalValue);
        shippingValue = findViewById(R.id.shippingValue);
        totalValue = findViewById(R.id.totalValue);
        checkoutButton = findViewById(R.id.checkoutButton);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.ordersLink).setOnClickListener(v ->
                startActivity(new Intent(this, OrdersActivity.class)));
        checkoutButton.setOnClickListener(v -> placeOrder());
        render();
    }

    private void render() {
        List<CartManager.Entry> entries = CartManager.list(this);
        itemsContainer.removeAllViews();

        int itemLayout = ThemeManager.layout(this, R.layout.layout_order_cart_item, R.layout.layout_order_cart_item_hk);
        int gap = Math.round(29 * getResources().getDisplayMetrics().density);
        for (int i = 0; i < entries.size(); i++) {
            CartManager.Entry entry = entries.get(i);
            View row = getLayoutInflater().inflate(itemLayout, itemsContainer, false);
            if (i > 0) {
                ((ViewGroup.MarginLayoutParams) row.getLayoutParams()).topMargin = gap;
            }
            bindRow(row, entry);
            itemsContainer.addView(row);
        }

        boolean empty = entries.isEmpty();
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        checkoutButton.setEnabled(!empty);
        checkoutButton.setAlpha(empty ? 0.5f : 1f);

        String total = formatTotals(entries);
        subtotalValue.setText(total);
        shippingValue.setText("Grátis");
        totalValue.setText(total);
    }

    private void bindRow(View row, CartManager.Entry entry) {
        ImageView image = row.findViewById(R.id.itemImage);
        ImageLoader.load(image, entry.imageUrl);
        ((TextView) row.findViewById(R.id.itemName)).setText(entry.name);
        BigDecimal unit = entry.amount != null ? entry.amount : BigDecimal.ZERO;
        String unitText = ClothingRepository.formatPrice(unit, entry.currency);
        ((TextView) row.findViewById(R.id.itemBrand)).setText(entry.quantity > 1
                ? entry.brand + " · " + unitText + " cada"
                : entry.brand);
        ((TextView) row.findViewById(R.id.itemPrice)).setText(
                ClothingRepository.formatPrice(unit.multiply(BigDecimal.valueOf(entry.quantity)), entry.currency));
        ((TextView) row.findViewById(R.id.itemQuantity)).setText(String.valueOf(entry.quantity));
        row.findViewById(R.id.itemPlus).setOnClickListener(v -> {
            CartManager.setQuantity(this, entry.id, entry.quantity + 1);
            render();
        });
        row.findViewById(R.id.itemMinus).setOnClickListener(v -> {
            CartManager.setQuantity(this, entry.id, entry.quantity - 1);
            render();
        });
    }

    private static String formatTotals(List<CartManager.Entry> entries) {
        Map<String, BigDecimal> byCurrency = new LinkedHashMap<>();
        for (CartManager.Entry e : entries) {
            BigDecimal line = (e.amount != null ? e.amount : BigDecimal.ZERO)
                    .multiply(BigDecimal.valueOf(e.quantity));
            byCurrency.merge(e.currency != null ? e.currency : "BRL", line, BigDecimal::add);
        }
        if (byCurrency.isEmpty()) {
            return ClothingRepository.formatPrice(BigDecimal.ZERO, "BRL");
        }
        StringBuilder text = new StringBuilder();
        for (Map.Entry<String, BigDecimal> e : byCurrency.entrySet()) {
            if (text.length() > 0) {
                text.append(" + ");
            }
            text.append(ClothingRepository.formatPrice(e.getValue(), e.getKey()));
        }
        return text.toString();
    }

    private void placeOrder() {
        if (SessionManager.currentUserId(this) == -1) {
            Toast.makeText(this, "Faça login para finalizar a compra", Toast.LENGTH_SHORT).show();
            return;
        }
        List<ApiModels.OrderItem> items = new ArrayList<>();
        for (CartManager.Entry e : CartManager.list(this)) {
            try {
                items.add(new ApiModels.OrderItem(Long.parseLong(e.id), e.quantity));
            } catch (NumberFormatException ignored) {
            }
        }
        if (items.isEmpty()) {
            onOrderPlaced(null);
            return;
        }

        checkoutButton.setEnabled(false);
        ApiClient.get(this).createOrder(new ApiModels.OrderRequest(items))
                .enqueue(new Callback<ApiModels.OrderResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiModels.OrderResponse> call,
                                           @NonNull Response<ApiModels.OrderResponse> response) {
                        if (isDestroyed()) {
                            return;
                        }
                        checkoutButton.setEnabled(true);
                        if (response.code() == 401) {
                            Toast.makeText(CheckoutActivity.this,
                                    "Sua sessão expirou. Faça login de novo.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        if (!response.isSuccessful() || response.body() == null) {
                            Toast.makeText(CheckoutActivity.this, ApiModels.firstError(response,
                                    "Não foi possível finalizar a compra"), Toast.LENGTH_LONG).show();
                            return;
                        }
                        onOrderPlaced(response.body().id);
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiModels.OrderResponse> call, @NonNull Throwable t) {
                        if (!isDestroyed()) {
                            checkoutButton.setEnabled(true);
                            Toast.makeText(CheckoutActivity.this, ApiModels.NETWORK_ERROR, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void onOrderPlaced(Long orderId) {
        CartManager.clear(this);
        render();
        String title = orderId != null ? "Pedido #" + orderId + " confirmado!" : "Pedido confirmado!";
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage("Esta é uma compra fictícia: nenhum valor foi cobrado.")
                .setNegativeButton("Continuar comprando", (d, w) -> finish())
                .setCancelable(false);
        if (orderId != null) {
            dialog.setPositiveButton("Ver pedido", (d, w) -> {
                startActivity(OrderTrackingActivity.intent(this, orderId));
                finish();
            });
        }
        dialog.show();
    }
}
