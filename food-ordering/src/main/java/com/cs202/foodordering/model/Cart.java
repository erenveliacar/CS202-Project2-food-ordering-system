package com.cs202.foodordering.model;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shopping cart stored in HTTP session (Serializable required).
 * Holds items from a single restaurant only (spec: one order = one restaurant).
 * items: menuItemId -> quantity
 */
public class Cart implements Serializable {

    private Integer restaurantId;
    private Map<Integer, Integer> items = new LinkedHashMap<>();

    public Integer getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Integer restaurantId) { this.restaurantId = restaurantId; }
    public Map<Integer, Integer> getItems() { return items; }

    public void add(int menuItemId, int quantity) {
        items.merge(menuItemId, quantity, Integer::sum);
    }

    public void remove(int menuItemId) {
        items.remove(menuItemId);
    }

    public void clear() {
        items.clear();
        restaurantId = null;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalItemCount() {
        return items.values().stream().mapToInt(Integer::intValue).sum();
    }
}
