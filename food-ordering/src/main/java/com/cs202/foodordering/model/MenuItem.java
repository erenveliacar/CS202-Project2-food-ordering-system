package com.cs202.foodordering.model;

import java.math.BigDecimal;

/**
 * Represents a single menu item from the MenuItem table.
 * categoryName is fetched via JOIN with MenuCategory (used for category headings in the UI).
 */
public class MenuItem {
    private int menuItemId;
    private int restaurantId;
    private int categoryId;
    private String categoryName;
    private String itemName;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private boolean available;

    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int v) { this.categoryId = v; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
