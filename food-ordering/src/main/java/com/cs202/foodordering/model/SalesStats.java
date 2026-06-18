package com.cs202.foodordering.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Holds all monthly sales statistics for a restaurant.
 * Built by StatsDao and passed to the stats template.
 */
public class SalesStats {

    private int orderCount;
    private BigDecimal totalRevenue;
    private BigDecimal totalDiscount;

    // Per-item breakdown
    private List<Map<String, Object>> itemStats;

    // Most active customer (by order count)
    private String topCustomerByOrders;
    private int topCustomerOrderCount;

    // Highest-value single order
    private String topOrderCustomer;
    private int topOrderId;
    private BigDecimal topOrderAmount;

    // Most frequently ordered item
    private String mostOrderedItem;
    private int mostOrderedQty;

    // Category with highest revenue
    private String topCategory;
    private BigDecimal topCategoryRevenue;
    private java.util.List<com.cs202.foodordering.model.MenuItem> topOrderItems = new java.util.ArrayList<>();

    public int getOrderCount() { return orderCount; }
    public void setOrderCount(int v) { this.orderCount = v; }

    public BigDecimal getTotalRevenue() { return totalRevenue; }
    public void setTotalRevenue(BigDecimal v) { this.totalRevenue = v; }

    public BigDecimal getTotalDiscount() { return totalDiscount; }
    public void setTotalDiscount(BigDecimal v) { this.totalDiscount = v; }

    public List<Map<String, Object>> getItemStats() { return itemStats; }
    public void setItemStats(List<Map<String, Object>> v) { this.itemStats = v; }

    public String getTopCustomerByOrders() { return topCustomerByOrders; }
    public void setTopCustomerByOrders(String v) { this.topCustomerByOrders = v; }

    public int getTopCustomerOrderCount() { return topCustomerOrderCount; }
    public void setTopCustomerOrderCount(int v) { this.topCustomerOrderCount = v; }

    public String getTopOrderCustomer() { return topOrderCustomer; }
    public void setTopOrderCustomer(String v) { this.topOrderCustomer = v; }

    public int getTopOrderId() { return topOrderId; }
    public void setTopOrderId(int v) { this.topOrderId = v; }

    public BigDecimal getTopOrderAmount() { return topOrderAmount; }
    public void setTopOrderAmount(BigDecimal v) { this.topOrderAmount = v; }

    public String getMostOrderedItem() { return mostOrderedItem; }
    public void setMostOrderedItem(String v) { this.mostOrderedItem = v; }

    public int getMostOrderedQty() { return mostOrderedQty; }
    public void setMostOrderedQty(int v) { this.mostOrderedQty = v; }

    public String getTopCategory() { return topCategory; }
    public void setTopCategory(String v) { this.topCategory = v; }

    public BigDecimal getTopCategoryRevenue() { return topCategoryRevenue; }
    public void setTopCategoryRevenue(BigDecimal v) { this.topCategoryRevenue = v; }
    public java.util.List<com.cs202.foodordering.model.MenuItem> getTopOrderItems() { return topOrderItems; }
    public void setTopOrderItems(java.util.List<com.cs202.foodordering.model.MenuItem> v) { this.topOrderItems = v; }
}
