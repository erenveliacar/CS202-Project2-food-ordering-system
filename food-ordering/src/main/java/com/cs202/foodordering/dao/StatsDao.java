package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.SalesStats;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * All monthly sales statistics queries for a restaurant.
 * All SQL is manually written — no ORM.
 *
 * "Last month" = CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH)
 * Only Accepted orders are counted as confirmed revenue.
 */
@Repository
public class StatsDao {

    private final JdbcTemplate jdbc;

    public StatsDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /**
     * Builds the full SalesStats object for a restaurant.
     * Runs all 7 queries and assembles the result.
     */
    public SalesStats getMonthlyStats(int restaurantId) {
        SalesStats stats = new SalesStats();

        // 1. Total order count and total revenue
        Map<String, Object> summary = jdbc.queryForMap(
            "SELECT COUNT(OrderID) AS OrderCount, "
          + "COALESCE(SUM(TotalAmount), 0) AS TotalRevenue "
          + "FROM Orders "
          + "WHERE RestaurantID = ? AND Status = 'Accepted' "
          + "AND CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH)",
            restaurantId);
        stats.setOrderCount(((Number) summary.get("OrderCount")).intValue());
        stats.setTotalRevenue(new BigDecimal(summary.get("TotalRevenue").toString()));

        // 2. Total discount applied through coupons
        BigDecimal discount = jdbc.queryForObject(
            "SELECT COALESCE(SUM(DiscountAmount), 0) FROM Orders "
          + "WHERE RestaurantID = ? AND Status = 'Accepted' "
          + "AND CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH)",
            BigDecimal.class, restaurantId);
        stats.setTotalDiscount(discount != null ? discount : BigDecimal.ZERO);

        // 3. Per-item: quantity sold and revenue
        List<Map<String, Object>> itemStats = jdbc.queryForList(
            "SELECT mi.ItemName, "
          + "SUM(oi.Quantity) AS TotalQty, "
          + "SUM(oi.Quantity * oi.UnitPrice) AS ItemRevenue "
          + "FROM OrderItem oi "
          + "JOIN MenuItem mi ON oi.MenuItemID = mi.MenuItemID "
          + "JOIN Orders o ON oi.OrderID = o.OrderID "
          + "WHERE oi.RestaurantID = ? AND o.Status = 'Accepted' "
          + "AND o.CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH) "
          + "GROUP BY mi.MenuItemID, mi.ItemName "
          + "ORDER BY ItemRevenue DESC",
            restaurantId);
        stats.setItemStats(itemStats);

        // 4. Customer who placed the most orders
        List<Map<String, Object>> topByOrders = jdbc.queryForList(
            "SELECT u.Username, COUNT(o.OrderID) AS OrderCount "
          + "FROM Orders o JOIN Users u ON o.CustomerID = u.UserID "
          + "WHERE o.RestaurantID = ? AND o.Status = 'Accepted' "
          + "AND o.CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH) "
          + "GROUP BY o.CustomerID, u.Username "
          + "ORDER BY OrderCount DESC LIMIT 1",
            restaurantId);
        if (!topByOrders.isEmpty()) {
            stats.setTopCustomerByOrders(topByOrders.get(0).get("Username").toString());
            stats.setTopCustomerOrderCount(
                    ((Number) topByOrders.get(0).get("OrderCount")).intValue());
        }

        // 5. Customer with the highest-value single order
        List<Map<String, Object>> topByValue = jdbc.queryForList(
            "SELECT u.Username, o.OrderID, o.TotalAmount "
          + "FROM Orders o JOIN Users u ON o.CustomerID = u.UserID "
          + "WHERE o.RestaurantID = ? AND o.Status = 'Accepted' "
          + "AND o.CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH) "
          + "ORDER BY o.TotalAmount DESC LIMIT 1",
            restaurantId);
        if (!topByValue.isEmpty()) {
            stats.setTopOrderCustomer(topByValue.get(0).get("Username").toString());
            stats.setTopOrderId(((Number) topByValue.get(0).get("OrderID")).intValue());
            stats.setTopOrderAmount(new BigDecimal(topByValue.get(0).get("TotalAmount").toString()));
        }

        // 6. Most frequently ordered menu item
        List<Map<String, Object>> topItem = jdbc.queryForList(
            "SELECT mi.ItemName, SUM(oi.Quantity) AS TotalQty "
          + "FROM OrderItem oi "
          + "JOIN MenuItem mi ON oi.MenuItemID = mi.MenuItemID "
          + "JOIN Orders o ON oi.OrderID = o.OrderID "
          + "WHERE oi.RestaurantID = ? AND o.Status = 'Accepted' "
          + "AND o.CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH) "
          + "GROUP BY mi.MenuItemID, mi.ItemName "
          + "ORDER BY TotalQty DESC LIMIT 1",
            restaurantId);
        if (!topItem.isEmpty()) {
            stats.setMostOrderedItem(topItem.get(0).get("ItemName").toString());
            stats.setMostOrderedQty(((Number) topItem.get(0).get("TotalQty")).intValue());
        }

        // 7. Menu category that generated the highest revenue
        List<Map<String, Object>> topCat = jdbc.queryForList(
            "SELECT mc.CategoryName, SUM(oi.Quantity * oi.UnitPrice) AS CategoryRevenue "
          + "FROM OrderItem oi "
          + "JOIN MenuItem mi ON oi.MenuItemID = mi.MenuItemID "
          + "JOIN MenuCategory mc ON mi.CategoryID = mc.CategoryID "
          + "JOIN Orders o ON oi.OrderID = o.OrderID "
          + "WHERE oi.RestaurantID = ? AND o.Status = 'Accepted' "
          + "AND o.CreatedAt >= DATE_SUB(NOW(), INTERVAL 1 MONTH) "
          + "GROUP BY mc.CategoryID, mc.CategoryName "
          + "ORDER BY CategoryRevenue DESC LIMIT 1",
            restaurantId);
        if (!topCat.isEmpty()) {
            stats.setTopCategory(topCat.get(0).get("CategoryName").toString());
            stats.setTopCategoryRevenue(
                    new BigDecimal(topCat.get(0).get("CategoryRevenue").toString()));
        }

        return stats;
    }
}
