package com.cs202.foodordering.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents an order row for display on customer and manager screens.
 */
public class Order {
    private int orderId;
    private int customerId;
    private String customerUsername; // from JOIN with Users (shown on manager screen)
    private String restaurantName;   // from JOIN with Restaurant (shown on customer screen)
    private int restaurantId;
    private String status;           // 'Preparing', 'Sent', 'Accepted'
    private boolean hasRating;       // true if a Rating row exists for this order
    private boolean canRate;         // computed in controller, not stored in DB
    private LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime acceptedAt;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;

    public int getOrderId() { return orderId; }
    public void setOrderId(int v) { this.orderId = v; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int v) { this.customerId = v; }

    public String getCustomerUsername() { return customerUsername; }
    public void setCustomerUsername(String v) { this.customerUsername = v; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String v) { this.restaurantName = v; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int v) { this.restaurantId = v; }

    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }

    public boolean isHasRating() { return hasRating; }
    public void setHasRating(boolean v) { this.hasRating = v; }

    public boolean isCanRate() { return canRate; }
    public void setCanRate(boolean v) { this.canRate = v; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime v) { this.sentAt = v; }

    public LocalDateTime getAcceptedAt() { return acceptedAt; }
    public void setAcceptedAt(LocalDateTime v) { this.acceptedAt = v; }

    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal v) { this.totalAmount = v; }

    public BigDecimal getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(BigDecimal v) { this.discountAmount = v; }
}
