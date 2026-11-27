package com.example.superetteapp.models;

import java.io.Serializable;
import java.util.List;

public class Order implements Serializable {
    private String orderId;
    private String userId;
    private String clientName;
    private String clientPhone;
    private String clientAddress;
    private List<CartItem> items;
    private double totalAmount;
    private String status;
    private long createdAt;

    public Order() {
    }

    public Order(String orderId, String userId, String clientName, String clientPhone,
                 String clientAddress, List<CartItem> items, double totalAmount,
                 String status, long createdAt) {
        this.orderId = orderId;
        this.userId = userId;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.clientAddress = clientAddress;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getId() { return orderId; }
    public void setId(String orderId) { this.orderId = orderId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getClientPhone() { return clientPhone; }
    public void setClientPhone(String clientPhone) { this.clientPhone = clientPhone; }

    public String getClientAddress() { return clientAddress; }
    public void setClientAddress(String clientAddress) { this.clientAddress = clientAddress; }

    public List<CartItem> getItems() { return items; }
    public void setItems(List<CartItem> items) { this.items = items; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getDate() { return createdAt; }
    public void setDate(long createdAt) { this.createdAt = createdAt; }

    public Order(String orderId, String userId, String clientName, String clientPhone,
                 long createdAt, String status, double totalAmount, List<CartItem> items) {
        this.orderId = orderId;
        this.userId = userId;
        this.clientName = clientName;
        this.clientPhone = clientPhone;
        this.clientAddress = "";
        this.createdAt = createdAt;
        this.status = status;
        this.totalAmount = totalAmount;
        this.items = items;
    }
}
