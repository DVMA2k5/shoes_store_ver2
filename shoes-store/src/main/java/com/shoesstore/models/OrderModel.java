package com.shoesstore.models;

import java.sql.Timestamp;

public class OrderModel {
    private int id;
    private int customerId;
    private int userId;
    private Timestamp orderDate;
    private double totalPrice;

    public OrderModel() {
    }

    public OrderModel(int id, int customerId, int userId, Timestamp orderDate, double totalPrice) {
        this.id = id;
        this.customerId = customerId;
        this.userId = userId;
        this.orderDate = orderDate;
        this.totalPrice = totalPrice;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    // ----- Bổ sung phiên bản 2

    public static final String STATUS_COMPLETED = "completed";
    public static final String STATUS_CANCELLED = "cancelled";

    private String status = STATUS_COMPLETED;
    /** Tiền giảm do chương trình khuyến mãi. */
    private double discountAmount;
    /** Số điểm tích lũy khách đã dùng cho hóa đơn này. */
    private int pointsUsed;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equalsIgnoreCase(status);
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getPointsUsed() {
        return pointsUsed;
    }

    public void setPointsUsed(int pointsUsed) {
        this.pointsUsed = pointsUsed;
    }
}
