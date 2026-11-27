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
import com.example.superetteapp.models.CartItem;
import com.example.superetteapp.models.Order;

import java.text.SimpleDateFormat;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    public interface OnOrderStatusChangeListener {
        void onChangeStatus(Order order);
    }

    private final Context context;
    private List<Order> orderList;
    private final boolean isAdmin;
    private final OnOrderStatusChangeListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public OrderAdapter(Context context, List<Order> orderList, boolean isAdmin, OnOrderStatusChangeListener listener) {
        this.context = context;
        this.orderList = orderList != null ? orderList : new ArrayList<>();
        this.isAdmin = isAdmin;
        this.listener = listener;
    }

    public void setOrders(List<Order> orders) {
        this.orderList = orders != null ? orders : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);

        String id = order.getOrderId();
        holder.tvOrderId.setText("Commande #" + (id != null && id.length() > 6 ? id.substring(0, 6) : id));
        holder.tvOrderDate.setText("Date: " + dateFormat.format(new Date(order.getCreatedAt())));

        // Statut badge color
        String statut = order.getStatus() != null ? order.getStatus() : "EN_ATTENTE";
        holder.tvOrderStatus.setText(statut);
        switch (statut) {
            case "CONFIRMEE":
            case "En préparation":
                holder.tvOrderStatus.setBackgroundColor(Color.parseColor("#1976D2")); // Blue
                break;
            case "LIVREE":
            case "Livrée":
                holder.tvOrderStatus.setBackgroundColor(Color.parseColor("#388E3C")); // Green
                break;
            case "ANNULEE":
            case "Annulée":
                holder.tvOrderStatus.setBackgroundColor(Color.parseColor("#D32F2F")); // Red
                break;
            case "EN_ATTENTE":
            case "En attente":
            default:
                holder.tvOrderStatus.setBackgroundColor(Color.parseColor("#EF6C00")); // Orange
                break;
        }

        if (isAdmin) {
            holder.tvOrderUserInfo.setVisibility(View.VISIBLE);
            holder.tvOrderUserInfo.setText(String.format("Client: %s (%s)",
                    order.getClientName() != null ? order.getClientName() : "Inconnu",
                    order.getClientPhone() != null ? order.getClientPhone() : "Pas de tel"));
            holder.btnChangeStatus.setVisibility(View.VISIBLE);
            holder.btnChangeStatus.setOnClickListener(v -> {
                if (listener != null) listener.onChangeStatus(order);
            });
        } else {
            holder.tvOrderUserInfo.setVisibility(View.GONE);
            holder.btnChangeStatus.setVisibility(View.GONE);
        }

        // Build items summary
        StringBuilder sb = new StringBuilder("Articles:\n");
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                sb.append("- ").append(item.getProductName())
                  .append(" x").append(item.getQuantity())
                  .append(" (").append(String.format(Locale.getDefault(), "%.2f DT", item.getSubtotal())).append(")\n");
            }
        }
        holder.tvOrderItems.setText(sb.toString().trim());

        holder.tvOrderTotal.setText(String.format(Locale.getDefault(), "Total: %.2f DT", order.getTotalAmount()));
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvOrderStatus, tvOrderUserInfo, tvOrderDate, tvOrderItems, tvOrderTotal;
        Button btnChangeStatus;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderUserInfo = itemView.findViewById(R.id.tvOrderUserInfo);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvOrderTotal = itemView.findViewById(R.id.tvOrderTotal);
            btnChangeStatus = itemView.findViewById(R.id.btnChangeStatus);
        }
    }
}
