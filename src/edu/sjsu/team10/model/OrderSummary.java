package edu.sjsu.team10.model;

import java.sql.Timestamp;

public class OrderSummary {

    private final int orderId;
    private final String status;
    private final Timestamp createdAt;
    private final int itemCount;

    public OrderSummary(int orderId, String status,
                        Timestamp createdAt, int itemCount) {
        this.orderId = orderId;
        this.status = status;
        this.createdAt = createdAt;
        this.itemCount = itemCount;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public int getItemCount() {
        return itemCount;
    }
}