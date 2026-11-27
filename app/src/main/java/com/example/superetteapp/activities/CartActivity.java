package com.example.superetteapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.superetteapp.R;
import com.example.superetteapp.adapters.CartAdapter;
import com.example.superetteapp.models.CartItem;
import com.example.superetteapp.models.Order;
import com.example.superetteapp.utils.CartManager;
import com.example.superetteapp.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

    private RecyclerView rvCartItems;
    private TextView tvTotalAmount, tvEmptyCart;
    private MaterialButton btnCheckout;
    private ProgressBar progressBar;

    private CartAdapter cartAdapter;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvCartItems = findViewById(R.id.rvCartItems);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvEmptyCart = findViewById(R.id.tvEmptyCart);
        btnCheckout = findViewById(R.id.btnCheckout);
        progressBar = findViewById(R.id.progressBar);

        rvCartItems.setLayoutManager(new LinearLayoutManager(this));

        cartAdapter = new CartAdapter(this, CartManager.getInstance().getItems(), new CartAdapter.OnCartChangeListener() {
            @Override
            public void onQuantityChanged(CartItem item, int newQuantity) {
                if (newQuantity <= 0) {
                    CartManager.getInstance().removeItem(item);
                } else {
                    boolean updated = CartManager.getInstance().updateQuantity(
                            item.getProductId(),
                            newQuantity,
                            Integer.MAX_VALUE
                    );
                    if (!updated) {
                        Toast.makeText(CartActivity.this, "Stock insuffisant !", Toast.LENGTH_SHORT).show();
                    }
                }
                updateUI();
            }

            @Override
            public void onItemRemoved(CartItem item) {
                CartManager.getInstance().removeItem(item);
                updateUI();
            }
        });

        rvCartItems.setAdapter(cartAdapter);
        updateUI();

        btnCheckout.setOnClickListener(v -> submitOrder());
    }

    private void updateUI() {
        List<CartItem> items = CartManager.getInstance().getItems();
        cartAdapter.setItems(items);

        if (items.isEmpty()) {
            tvEmptyCart.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
            btnCheckout.setEnabled(false);
            tvTotalAmount.setText("0.00 DT");
        } else {
            tvEmptyCart.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
            btnCheckout.setEnabled(true);
            tvTotalAmount.setText(String.format(Locale.getDefault(), "%.2f DT", CartManager.getInstance().getTotalPrice()));
        }
    }

    private void submitOrder() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(this, "Veuillez vous connecter", Toast.LENGTH_SHORT).show();
            return;
        }

        List<CartItem> items = new ArrayList<>(CartManager.getInstance().getItems());
        if (items.isEmpty()) {
            Toast.makeText(this, "Votre panier est vide !", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnCheckout.setEnabled(false);

        String userId = currentUser.getUid();

        // Fetch user information (Name & Phone) for order
        db.collection(Constants.COLLECTION_USERS).document(userId).get()
                .addOnSuccessListener(userDoc -> {
                    String userName = userDoc.exists() && userDoc.getString("name") != null ? userDoc.getString("name") : "Client";
                    String userPhone = userDoc.exists() && userDoc.getString("phone") != null ? userDoc.getString("phone") : "";
                    String userAddress = userDoc.exists() && userDoc.getString("address") != null ? userDoc.getString("address") : "";

                    String orderId = db.collection(Constants.COLLECTION_ORDERS).document().getId();
                    double total = CartManager.getInstance().getTotalPrice();

                    Order order = new Order(
                            orderId,
                            userId,
                            userName,
                            userPhone,
                            userAddress,
                            items,
                            total,
                            Constants.STATUS_PENDING,
                            System.currentTimeMillis()
                    );

                    // Batch update: Create order AND update stock of each product
                    WriteBatch batch = db.batch();
                    batch.set(db.collection(Constants.COLLECTION_ORDERS).document(orderId), order);

                    for (CartItem item : items) {
                        batch.update(db.collection(Constants.COLLECTION_PRODUCTS).document(item.getProductId()),
                                "stock", FieldValue.increment(-item.getQuantite()));
                    }

                    batch.commit()
                            .addOnSuccessListener(aVoid -> {
                                progressBar.setVisibility(View.GONE);
                                CartManager.getInstance().clearCart();
                                Toast.makeText(CartActivity.this, "Commande effectuée avec succès !", Toast.LENGTH_LONG).show();
                                startActivity(new Intent(CartActivity.this, ClientOrdersActivity.class));
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                progressBar.setVisibility(View.GONE);
                                btnCheckout.setEnabled(true);
                                Toast.makeText(CartActivity.this, "Erreur création commande: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnCheckout.setEnabled(true);
                    Toast.makeText(
                            CartActivity.this,
                            "Erreur lors de la récupération des données utilisateur: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                });
    }
}
