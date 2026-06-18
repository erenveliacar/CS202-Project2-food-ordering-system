package com.cs202.foodordering.model;

import java.time.LocalDateTime;

/**
 * Represents a customer rating for an order.
 * Each order can have at most one rating (OrderID is UNIQUE in the Rating table).
 * Customers can submit a rating only within 24 hours after the order is accepted.
 * RatingValue ranges from 1 to 5; Comment is optional.
 */
public class Rating {
    private int ratingId;
    private int orderId;
    private int customerId;
    private int restaurantId;
    private int ratingValue;
    private String comment;
    private LocalDateTime ratingDate;

    public int getRatingId() { return ratingId; }
    public void setRatingId(int v) { this.ratingId = v; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int v) { this.orderId = v; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int v) { this.customerId = v; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int v) { this.restaurantId = v; }

    public int getRatingValue() { return ratingValue; }
    public void setRatingValue(int v) { this.ratingValue = v; }

    public String getComment() { return comment; }
    public void setComment(String v) { this.comment = v; }

    public LocalDateTime getRatingDate() { return ratingDate; }
    public void setRatingDate(LocalDateTime v) { this.ratingDate = v; }
}
