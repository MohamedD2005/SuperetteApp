package com.example.superetteapp.utils;

import com.example.superetteapp.models.CartItem;
import com.example.superetteapp.models.Product;

import java.util.ArrayList;
import java.util.List;

public class CartManager {
    private static CartManager instance;
    private final List<CartItem> cartItems;

    private CartManager() {
        cartItems = new ArrayList<>();
    }

    public static synchronized CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(cartItems);
    }

    public void addItem(CartItem newItem) {
        if (newItem == null || newItem.getProductId() == null || newItem.getQuantity() <= 0) {
            return;
        }

        for (CartItem item : cartItems) {
            if (newItem.getProductId().equals(item.getProductId())) {
                item.setQuantity(item.getQuantity() + newItem.getQuantity());
                return;
            }
        }
        cartItems.add(newItem);
    }

    public boolean addItem(Product product, int quantity) {
        if (product == null || quantity <= 0) return false;

        for (CartItem item : cartItems) {
            if (item.getProductId().equals(product.getId())) {
                int newQty = item.getQuantity() + quantity;
                if (newQty > product.getStock()) {
                    return false;
                }
                item.setQuantity(newQty);
                return true;
            }
        }

        if (quantity > product.getStock()) {
            return false;
        }

        cartItems.add(new CartItem(
                product.getId(),
                product.getName(),
                product.getPrice(),
                quantity
        ));
        return true;
    }

    public boolean updateQuantity(String productId, int newQuantity, int availableStock) {
        for (CartItem item : cartItems) {
            if (item.getProductId().equals(productId)) {
                if (newQuantity <= 0) {
                    cartItems.remove(item);
                    return true;
                }
                if (newQuantity > availableStock) {
                    return false;
                }
                item.setQuantity(newQuantity);
                return true;
            }
        }
        return false;
    }

    public void updateQuantity(String productId, int quantity) {
        for (int i = 0; i < cartItems.size(); i++) {
            CartItem item = cartItems.get(i);
            if (item.getProductId().equals(productId)) {
                if (quantity <= 0) {
                    cartItems.remove(i);
                } else {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }

    public void removeItem(String productId) {
        cartItems.removeIf(item -> item.getProductId().equals(productId));
    }

    public void removeItem(CartItem item) {
        cartItems.remove(item);
    }

    public double getTotalPrice() {
        double total = 0.0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    public double getTotalAmount() {
        return getTotalPrice();
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }

    public void clearCart() {
        cartItems.clear();
    }
}
