package com.example.superetteapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.superetteapp.R;
import com.example.superetteapp.models.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.AdminProductViewHolder> {

    public interface OnAdminProductActionListener {
        void onEdit(Product product);
        void onDelete(Product product);
    }

    private final Context context;
    private List<Product> productList;
    private final OnAdminProductActionListener listener;

    public AdminProductAdapter(Context context, List<Product> productList, OnAdminProductActionListener listener) {
        this.context = context;
        this.productList = productList != null ? productList : new ArrayList<>();
        this.listener = listener;
    }

    public void setProducts(List<Product> products) {
        this.productList = products != null ? products : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AdminProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_product, parent, false);
        return new AdminProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AdminProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.tvProductName.setText(product.getName());
        holder.tvProductCategory.setText(product.getCategory());
        holder.tvProductPrice.setText(String.format(Locale.getDefault(), "%.2f DT", product.getPrice()));

        int stock = product.getStock();
        if (stock <= 0) {
            holder.tvProductStock.setText("Stock: Rupture de stock !");
            holder.tvProductStock.setTextColor(Color.parseColor("#D32F2F")); // Red
        } else if (stock <= 5) {
            holder.tvProductStock.setText(String.format(Locale.getDefault(), "Stock faible: %d !", stock));
            holder.tvProductStock.setTextColor(Color.parseColor("#EF6C00")); // Orange warning
        } else {
            holder.tvProductStock.setText(String.format(Locale.getDefault(), "Stock: %d", stock));
            holder.tvProductStock.setTextColor(Color.parseColor("#388E3C")); // Green
        }

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(product);
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(product);
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    static class AdminProductViewHolder extends RecyclerView.ViewHolder {
        TextView tvProductName, tvProductCategory, tvProductPrice, tvProductStock;
        Button btnEdit, btnDelete;

        public AdminProductViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvProductCategory = itemView.findViewById(R.id.tvProductCategory);
            tvProductPrice = itemView.findViewById(R.id.tvProductPrice);
            tvProductStock = itemView.findViewById(R.id.tvProductStock);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
