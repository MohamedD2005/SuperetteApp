package com.example.superetteapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.superetteapp.R;
import com.example.superetteapp.adapters.ProductAdapter;
import com.example.superetteapp.models.Product;
import com.example.superetteapp.utils.CartManager;
import com.example.superetteapp.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ClientMainActivity extends AppCompatActivity {

    private EditText etSearch;
    private Spinner spinnerCategories;
    private RecyclerView rvProducts;
    private TextView tvEmpty, tvCartBadge;
    private ProgressBar progressBar;
    private ImageButton btnOrdersHistory, btnLogout, btnCart;
    private FrameLayout btnCartContainer;

    private ProductAdapter productAdapter;
    private final List<Product> fullProductList = new ArrayList<>();
    private final List<Product> filteredProductList = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String selectedCategory = "Toutes";
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client_main);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etSearch = findViewById(R.id.etSearch);
        spinnerCategories = findViewById(R.id.spinnerCategories);
        rvProducts = findViewById(R.id.rvProducts);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCartBadge = findViewById(R.id.tvCartBadge);
        progressBar = findViewById(R.id.progressBar);
        btnOrdersHistory = findViewById(R.id.btnOrdersHistory);
        btnLogout = findViewById(R.id.btnLogout);
        btnCart = findViewById(R.id.btnCart);
        btnCartContainer = findViewById(R.id.btnCartContainer);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        productAdapter = new ProductAdapter(this, filteredProductList, product -> {
            Intent intent = new Intent(ClientMainActivity.this, ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvProducts.setAdapter(productAdapter);

        setupCategorySpinner();
        setupSearchListener();

        btnCartContainer.setOnClickListener(v -> startActivity(new Intent(ClientMainActivity.this, CartActivity.class)));
        btnCart.setOnClickListener(v -> startActivity(new Intent(ClientMainActivity.this, CartActivity.class)));
        btnOrdersHistory.setOnClickListener(v -> startActivity(new Intent(ClientMainActivity.this, ClientOrdersActivity.class)));

        btnLogout.setOnClickListener(v -> {
            mAuth.signOut();
            CartManager.getInstance().clearCart();
            startActivity(new Intent(ClientMainActivity.this, LoginActivity.class));
            finish();
        });

        loadProducts();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    private void updateCartBadge() {
        int count = CartManager.getInstance().getItemCount();
        if (count > 0) {
            tvCartBadge.setText(String.valueOf(count));
            tvCartBadge.setVisibility(View.VISIBLE);
        } else {
            tvCartBadge.setVisibility(View.GONE);
        }
    }

    private void setupCategorySpinner() {
        String[] categories = {"Toutes", "Alimentation", "Boissons", "Hygiène", "Produits Laitiers", "Autres"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategories.setAdapter(spinnerAdapter);

        spinnerCategories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = categories[position];
                applyFilter();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSearchListener() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString().trim().toLowerCase() : "";
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadProducts() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection(Constants.COLLECTION_PRODUCTS)
                .addSnapshotListener((value, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null) {
                        Toast.makeText(ClientMainActivity.this, "Erreur chargement produits", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        fullProductList.clear();
                        if (value.isEmpty()) {
                            seedDefaultProducts();
                        } else {
                            for (QueryDocumentSnapshot doc : value) {
                                Product p = doc.toObject(Product.class);
                                p.setId(doc.getId());
                                fullProductList.add(p);
                            }
                            applyFilter();
                        }
                    }
                });
    }

    private void seedDefaultProducts() {
        List<Product> defaults = new ArrayList<>();
        defaults.add(new Product(null, "Lait Demi-Écrémé 1L", "Produits Laitiers", 1.400, 25, "Lait demi-écrémé stérilisé UHT", ""));
        defaults.add(new Product(null, "Pain de mie 500g", "Alimentation", 2.200, 15, "Pain de mie frais grands tranchés", ""));
        defaults.add(new Product(null, "Eau Minérale 1.5L", "Boissons", 0.750, 40, "Eau minérale naturelle gazeuse/plate", ""));
        defaults.add(new Product(null, "Jus d'Orange 1L", "Boissons", 3.500, 10, "Jus d'orange frais 100% pur jus", ""));
        defaults.add(new Product(null, "Savon Liquide 500ml", "Hygiène", 4.200, 8, "Savon doux pour les mains", ""));

        for (Product p : defaults) {
            String id = db.collection(Constants.COLLECTION_PRODUCTS).document().getId();
            p.setId(id);
            db.collection(Constants.COLLECTION_PRODUCTS).document(id).set(p);
        }
    }

    private void applyFilter() {
        filteredProductList.clear();
        for (Product product : fullProductList) {
            boolean matchesCategory = selectedCategory.equalsIgnoreCase("Toutes") ||
                    (product.getCategorie() != null && product.getCategorie().equalsIgnoreCase(selectedCategory)) ||
                    (product.getCategory() != null && product.getCategory().equalsIgnoreCase(selectedCategory));

            boolean matchesSearch = searchQuery.isEmpty() ||
                    (product.getNom() != null && product.getNom().toLowerCase().contains(searchQuery)) ||
                    (product.getName() != null && product.getName().toLowerCase().contains(searchQuery));

            if (matchesCategory && matchesSearch) {
                filteredProductList.add(product);
            }
        }

        productAdapter.setProducts(filteredProductList);

        if (filteredProductList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvProducts.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvProducts.setVisibility(View.VISIBLE);
        }
    }
}
