package com.example.pantryexpirytracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.pantryexpirytracker.model.Entry;

import java.util.List;

public class ShoppingListAdapter extends RecyclerView.Adapter<ShoppingListAdapter.ViewHolder> {

    private List<Entry> entryList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Entry entry);
    }

    public ShoppingListAdapter(List<Entry> entryList) {
        this.entryList = entryList;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setEntryList(List<Entry> entryList) {
        this.entryList = entryList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Entry entry = entryList.get(position);
        holder.itemName.setText(entry.name);
        holder.itemCategory.setText("Quantity: " + entry.quantity);
        holder.itemLocation.setText(entry.bought ? "Status: Bought" : "Status: To Buy");
        holder.itemImage.setImageResource(R.drawable.parcel);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(entry);
            }
        });
    }

    @Override
    public int getItemCount() {
        return entryList != null ? entryList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView itemImage;
        final TextView itemName;
        final TextView itemCategory;
        final TextView itemLocation;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            itemImage = itemView.findViewById(R.id.itemImage);
            itemName = itemView.findViewById(R.id.itemName);
            itemCategory = itemView.findViewById(R.id.itemCategory);
            itemLocation = itemView.findViewById(R.id.itemLocation);
        }
    }
}
