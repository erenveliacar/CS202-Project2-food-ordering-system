package com.cs202.foodordering.model;

import java.math.BigDecimal;

/**
 * Represents a single line in the cart display.
 * NOT stored in session — built from DB on each request.
 */
public class CartLine {

    private final MenuItem item;
    private final int quantity;

    public CartLine(MenuItem item, int quantity) {
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }
    public int getQuantity() { return quantity; }

    public BigDecimal getSubtotal() {
        return item.getPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
