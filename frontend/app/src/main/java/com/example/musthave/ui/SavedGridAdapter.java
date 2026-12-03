package com.example.musthave.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.musthave.R;
import com.example.musthave.data.ClothingItem;

import java.util.ArrayList;
import java.util.List;

public class SavedGridAdapter extends RecyclerView.Adapter<SavedGridAdapter.Holder> {

    private final List<ClothingItem> items = new ArrayList<>();
    private final ClothingPagerAdapter.OnItemClickListener listener;

    public SavedGridAdapter(ClothingPagerAdapter.OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<ClothingItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_saved_grid, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        ClothingItem item = items.get(position);
        ImageLoader.load(holder.image, item.imageUrl);
        holder.brand.setText(item.brand);
        holder.name.setText(item.name);
        holder.price.setText(item.price);
        holder.itemView.setContentDescription(item.brand + ", " + item.name + ", " + item.price);
        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final ImageView image;
        final TextView brand;
        final TextView name;
        final TextView price;

        Holder(View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.savedImage);
            brand = itemView.findViewById(R.id.savedBrand);
            name = itemView.findViewById(R.id.savedName);
            price = itemView.findViewById(R.id.savedPrice);
        }
    }
}
