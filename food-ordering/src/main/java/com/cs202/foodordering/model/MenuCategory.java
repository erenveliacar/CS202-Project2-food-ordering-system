package com.cs202.foodordering.model;

/**
 * Represents a menu category within a restaurant (e.g. "Burgers", "Desserts", "Drinks").
 * Each restaurant has its own set of categories. Category names must be unique per
 * restaurant (enforced by a UNIQUE constraint on RestaurantID + CategoryName).
 * Menu items belong to exactly one category via a composite foreign key.
 */
public class MenuCategory {
    private int categoryId;
    private int restaurantId;
    private String categoryName;

    public MenuCategory() {}
    public MenuCategory(int categoryId, int restaurantId, String categoryName) {
        this.categoryId = categoryId; this.restaurantId = restaurantId; this.categoryName = categoryName;
    }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int v) { this.categoryId = v; }
    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int v) { this.restaurantId = v; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String v) { this.categoryName = v; }
}
