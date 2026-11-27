package com.example.superetteapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.superetteapp.R;
import com.example.superetteapp.adapters.AdminProductAdapter;
import com.example.superetteapp.models.Product;
import com.example.superetteapp.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminMainActivity extends AppCompatActivity {

    private RecyclerView rvAdminProducts;
    private TextView tvEmpty, tvStockSummary;
    private ProgressBar progressBar;
    private MaterialButton btnAddProduct, btnViewOrders;
    private ImageButton btnLogout;

    private AdminProductAdapter adapter;
    private final List<Product> productList = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvAdminProducts = findViewById(R.id.rvAdminProducts);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvStockSummary = findViewById(R.id.tvStockSummary);
        progressBar = findViewById(R.id.progressBar);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnLogout = findViewById(R.id.btnLogout);

        rvAdminProducts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminProductAdapter(this, productList, new AdminProductAdapter.OnAdminProductActionListener() {
            @Override
            public void onEdit(Product product) {
                Intent intent = new Intent(AdminMainActivity.this, AddEditProductActivity.class);
                intent.putExtra("product", product);
                startActivity(intent);
            }

            @Override
            public void onDelete(Product product) {
                confirmDeleteProduct(product);
            }
        });
        rvAdminProducts.setAdapter(adapter);

        btnAddProduct.setOnClickListener(v -> startActivity(new Intent(AdminMainActivity.this, AddEditProductActivity.class)));
        btnViewOrders.setOnClickListener(v -> startActivity(new Intent(AdminMainActivity.this, AdminOrdersActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(AdminMainActivity.this, LoginActivity.class));
            finish();
        });

        loadProducts();
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection(Constants.COLLECTION_PRODUCTS)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null) {
                        Toast.makeText(
                                AdminMainActivity.this,
                                "Erreur chargement stock: " + error.getMessage(),
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    if (value != null) {
                        productList.clear();
                        int lowStockCount = 0;
                        for (QueryDocumentSnapshot doc : value) {
                            Product p = doc.toObject(Product.class);
                            p.setId(doc.getId());
                            productList.add(p);
                            if (p.getStock() <= 5) {
                                lowStockCount++;
                            }
                        }

                        adapter.setProducts(productList);
                        tvStockSummary.setText("Produits: " + productList.size() + " (Alerte stock faible: " + lowStockCount + ")");

                        if (productList.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            rvAdminProducts.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            rvAdminProducts.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }

    private void confirmDeleteProduct(Product product) {
        new AlertDialog.Builder(this)
                .setTitle("Suppression")
                .setMessage("Voulez-vous vraiment supprimer le produit \"" + product.getNom() + "\" ?")
                .setPositiveButton("Oui", (dialog, which) -> {
                    db.collection(Constants.COLLECTION_PRODUCTS).document(product.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(AdminMainActivity.this, "Produit supprimé", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(
                                    AdminMainActivity.this,
                                    "Erreur lors de la suppression: " + e.getMessage(),
                                    Toast.LENGTH_SHORT
                            ).show());
                })
                .setNegativeButton("Non", null)
                .show();
    }
}
