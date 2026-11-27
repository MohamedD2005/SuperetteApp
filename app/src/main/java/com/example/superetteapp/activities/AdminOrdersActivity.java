package com.example.superetteapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.superetteapp.R;
import com.example.superetteapp.adapters.OrderAdapter;
import com.example.superetteapp.models.Order;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminOrdersActivity extends AppCompatActivity {

    private RecyclerView rvAdminOrders;
    private TextView tvEmpty;
    private ProgressBar progressBar;

    private OrderAdapter orderAdapter;
    private final List<Order> orderList = new ArrayList<>();

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_orders);

        db = FirebaseFirestore.getInstance();

        rvAdminOrders = findViewById(R.id.rvAdminOrders);
        tvEmpty = findViewById(R.id.tvEmpty);
        progressBar = findViewById(R.id.progressBar);

        rvAdminOrders.setLayoutManager(new LinearLayoutManager(this));
        orderAdapter = new OrderAdapter(this, orderList, true, order -> showChangeStatusDialog(order));
        rvAdminOrders.setAdapter(orderAdapter);

        loadAllOrders();
    }

    private void loadAllOrders() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("orders")
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null) {
                        Toast.makeText(AdminOrdersActivity.this, "Erreur chargement des commandes", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        orderList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Order order = doc.toObject(Order.class);
                            order.setId(doc.getId());
                            orderList.add(order);
                        }

                        // Sort by date descending
                        orderList.sort((o1, o2) -> Long.compare(o2.getDate(), o1.getDate()));
                        orderAdapter.setOrders(orderList);

                        if (orderList.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvAdminOrders.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvAdminOrders.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }

    private void showChangeStatusDialog(Order order) {
        String[] statuses = {"En attente", "En préparation", "Livrée", "Annulée"};

        new AlertDialog.Builder(this)
                .setTitle("Changer le statut de la commande")
                .setItems(statuses, (dialog, which) -> {
                    String selectedStatus = statuses[which];
                    updateOrderStatus(order, selectedStatus);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void updateOrderStatus(Order order, String newStatus) {
        db.collection("orders").document(order.getId())
                .update("statut", newStatus)
                .addOnSuccessListener(aVoid -> Toast.makeText(AdminOrdersActivity.this, "Statut mis à jour !", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(AdminOrdersActivity.this, "Erreur mise à jour statut", Toast.LENGTH_SHORT).show());
    }
}
