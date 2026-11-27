package com.example.superetteapp.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.superetteapp.R;
import com.example.superetteapp.models.Product;
import com.example.superetteapp.utils.Constants;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.FirebaseFirestore;

public class AddEditProductActivity extends AppCompatActivity {

    private TextView tvFormTitle;
    private EditText etProductName, etProductPrice, etProductStock, etProductDescription, etProductImageUrl;
    private Spinner spinnerCategory;
    private MaterialButton btnSaveProduct;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private Product existingProduct;
    private boolean isEditMode = false;

    private final String[] categories = {"Alimentation", "Boissons", "Hygiène", "Produits Laitiers", "Autres"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        db = FirebaseFirestore.getInstance();

        tvFormTitle = findViewById(R.id.tvFormTitle);
        etProductName = findViewById(R.id.etProductName);
        etProductPrice = findViewById(R.id.etProductPrice);
        etProductStock = findViewById(R.id.etProductStock);
        etProductDescription = findViewById(R.id.etProductDescription);
        etProductImageUrl = findViewById(R.id.etProductImageUrl);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);
        progressBar = findViewById(R.id.progressBar);

        setupSpinner();

        existingProduct = (Product) getIntent().getSerializableExtra("product");
        if (existingProduct != null) {
            isEditMode = true;
            tvFormTitle.setText("Modifier le produit");
            prefillForm();
        } else {
            tvFormTitle.setText("Ajouter un produit");
        }

        btnSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void prefillForm() {
        etProductName.setText(existingProduct.getNom());
        etProductPrice.setText(String.valueOf(existingProduct.getPrix()));
        etProductStock.setText(String.valueOf(existingProduct.getStock()));
        etProductDescription.setText(existingProduct.getDescription() != null ? existingProduct.getDescription() : "");
        etProductImageUrl.setText(existingProduct.getImageUrl() != null ? existingProduct.getImageUrl() : "");

        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equalsIgnoreCase(existingProduct.getCategorie())) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    private void saveProduct() {
        String nom = etProductName.getText().toString().trim();
        String prixStr = etProductPrice.getText().toString().trim();
        String stockStr = etProductStock.getText().toString().trim();
        String description = etProductDescription.getText().toString().trim();
        String imageUrl = etProductImageUrl.getText().toString().trim();
        String categorie = spinnerCategory.getSelectedItem().toString();

        if (TextUtils.isEmpty(nom)) {
            etProductName.setError("Veuillez entrer le nom du produit");
            return;
        }
        if (TextUtils.isEmpty(prixStr)) {
            etProductPrice.setError("Veuillez entrer le prix");
            return;
        }
        if (TextUtils.isEmpty(stockStr)) {
            etProductStock.setError("Veuillez entrer la quantité");
            return;
        }

        double prix;
        int stock;
        try {
            prix = Double.parseDouble(prixStr);
            stock = Integer.parseInt(stockStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Prix ou quantité invalide !", Toast.LENGTH_SHORT).show();
            return;
        }

        if (prix < 0 || stock < 0) {
            Toast.makeText(this, "Le prix et le stock doivent être positifs !", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSaveProduct.setEnabled(false);

        String productId = isEditMode
                ? existingProduct.getId()
                : db.collection(Constants.COLLECTION_PRODUCTS).document().getId();

        Product product = new Product(productId, nom, categorie, prix, stock, description, imageUrl);

        db.collection(Constants.COLLECTION_PRODUCTS).document(productId)
                .set(product)
                .addOnSuccessListener(aVoid -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(AddEditProductActivity.this,
                            isEditMode ? "Produit modifié avec succès !" : "Produit ajouté avec succès !",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSaveProduct.setEnabled(true);
                    Toast.makeText(AddEditProductActivity.this, "Erreur enregistrement: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
