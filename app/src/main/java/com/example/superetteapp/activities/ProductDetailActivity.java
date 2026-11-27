package com.example.superetteapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.superetteapp.R;
import com.example.superetteapp.models.Product;
import com.example.superetteapp.utils.CartManager;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {

    private TextView tvProductName, tvProductCategory, tvProductPrice, tvProductStock, tvProductDescription, tvQuantity;
    private Button btnDecrease, btnIncrease;
    private MaterialButton btnAddToCart;

    private Product product;
    private int selectedQuantity = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        product = (Product) getIntent().getSerializableExtra("product");
        if (product == null) {
            Toast.makeText(this, "Erreur chargement produit", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProductName = findViewById(R.id.tvProductName);
        tvProductCategory = findViewById(R.id.tvProductCategory);
        tvProductPrice = findViewById(R.id.tvProductPrice);
        tvProductStock = findViewById(R.id.tvProductStock);
        tvProductDescription = findViewById(R.id.tvProductDescription);
        tvQuantity = findViewById(R.id.tvQuantity);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnIncrease = findViewById(R.id.btnIncrease);
        btnAddToCart = findViewById(R.id.btnAddToCart);

        displayProductInfo();

        btnIncrease.setOnClickListener(v -> {
            if (selectedQuantity < product.getStock()) {
                selectedQuantity++;
                tvQuantity.setText(String.valueOf(selectedQuantity));
            } else {
                Toast.makeText(this, "Stock maximum atteint !", Toast.LENGTH_SHORT).show();
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (selectedQuantity > 1) {
                selectedQuantity--;
                tvQuantity.setText(String.valueOf(selectedQuantity));
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            if (product.getStock() <= 0) {
                Toast.makeText(this, "Ce produit est en rupture de stock !", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean success = CartManager.getInstance().addItem(product, selectedQuantity);
            if (success) {
                Toast.makeText(this, "Produit ajouté au panier !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Quantité maximale dans le panier atteinte !", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayProductInfo() {
        tvProductName.setText(product.getNom());
        tvProductCategory.setText("Catégorie: " + product.getCategorie());
        tvProductPrice.setText(String.format(Locale.getDefault(), "Prix: %.2f DT", product.getPrix()));
        tvProductDescription.setText(product.getDescription() != null && !product.getDescription().isEmpty()
                ? product.getDescription() : "Aucune description.");

        if (product.getStock() > 0) {
            tvProductStock.setText(String.format(Locale.getDefault(), "Stock disponible: %d", product.getStock()));
        } else {
            tvProductStock.setText("Rupture de stock !");
            btnAddToCart.setEnabled(false);
        }
    }
}
