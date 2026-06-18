package com.cs202.foodordering.model;

/**
 * Represents a restaurant row with rating info for the listing page.
 * Spec: fewer than 10 ratings → display "New" instead of average.
 */
public class Restaurant {
    private int restaurantId;
    private String restaurantName;
    private String cuisineType;
    private String city;
    private String addressText;
    private int ratingCount;
    private double avgRating;

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int v) { this.restaurantId = v; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String v) { this.restaurantName = v; }

    public String getCuisineType() { return cuisineType; }
    public void setCuisineType(String v) { this.cuisineType = v; }

    public String getCity() { return city; }
    public void setCity(String v) { this.city = v; }

    public String getAddressText() { return addressText; }
    public void setAddressText(String v) { this.addressText = v; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int v) { this.ratingCount = v; }

    public double getAvgRating() { return avgRating; }
    public void setAvgRating(double v) { this.avgRating = v; }

    /**
     * Display string for rating.
     * Less than 10 ratings → "New", otherwise formatted average.
     */
    public String getRatingDisplay() {
        if (ratingCount < 10) return "New";
        return String.format("%.1f / 5", avgRating);
    }
}
