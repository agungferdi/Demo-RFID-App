package com.example.uhf.adapter;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.uhf.R;
import com.example.uhf.model.ScannedItem;

import java.util.ArrayList;
import java.util.List;

public class ScannedItemAdapter extends RecyclerView.Adapter<ScannedItemAdapter.ViewHolder> {

    private static final String TAG = "ScannedItemAdapter";
    private List<ScannedItem> items;

    public ScannedItemAdapter() {
        this.items = new ArrayList<>();
        Log.d(TAG, "Adapter created");
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Log.d(TAG, "onCreateViewHolder called");
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_scanned_tag, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScannedItem item = items.get(position);
        Log.d(TAG, "onBindViewHolder position=" + position + ", SKU=" + item.getSku() + ", Qty=" + item.getQuantity());
        // Display SKU instead of EPC
        holder.tvEpc.setText(item.getSku());
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
    }

    @Override
    public int getItemCount() {
        Log.d(TAG, "getItemCount=" + items.size());
        return items.size();
    }

    public void updateItems(List<ScannedItem> newItems) {
        this.items = new ArrayList<>(newItems);
        Log.d(TAG, "updateItems called with " + newItems.size() + " items");
        notifyDataSetChanged();
    }

    public void clearItems() {
        this.items.clear();
        Log.d(TAG, "clearItems called");
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEpc;
        TextView tvQuantity;

        ViewHolder(View itemView) {
            super(itemView);
            tvEpc = itemView.findViewById(R.id.tvEpc);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            Log.d(TAG, "ViewHolder created");
        }
    }
}

