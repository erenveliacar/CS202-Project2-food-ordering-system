package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Database operations for manager screens.
 * All SQL is manually written — no ORM.
 */
@Repository
public class ManagerDao {

    private final JdbcTemplate jdbc;

    public ManagerDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Returns restaurants owned by this manager. */
    public List<Restaurant> findRestaurantsByManager(int managerId) {
        String sql = "SELECT RestaurantID, RestaurantName, CuisineType, City, AddressText "
                   + "FROM Restaurant WHERE ManagerID = ? ORDER BY RestaurantName";
        return jdbc.query(sql, (rs, rowNum) -> {
            Restaurant r = new Restaurant();
            r.setRestaurantId(rs.getInt("RestaurantID"));
            r.setRestaurantName(rs.getString("RestaurantName"));
            r.setCuisineType(rs.getString("CuisineType"));
            r.setCity(rs.getString("City"));
            r.setAddressText(rs.getString("AddressText"));
            return r;
        }, managerId);
    }

    /**
     * Returns all orders for a restaurant with the customer username.
     * Pending (Sent) orders are sorted to the top.
     */
    public List<Order> findOrdersByRestaurant(int restaurantId) {
        String sql =
            "SELECT o.OrderID, o.CustomerID, u.Username AS CustomerUsername, "
          + "o.RestaurantID, o.Status, o.CreatedAt, o.SentAt, o.AcceptedAt, "
          + "o.TotalAmount, o.DiscountAmount "
          + "FROM Orders o "
          + "JOIN Users u ON o.CustomerID = u.UserID "
          + "WHERE o.RestaurantID = ? "
          + "ORDER BY CASE o.Status WHEN 'Sent' THEN 0 WHEN 'Preparing' THEN 1 ELSE 2 END, "
          + "o.CreatedAt DESC";
        return jdbc.query(sql, (rs, rowNum) -> {
            Order o = new Order();
            o.setOrderId(rs.getInt("OrderID"));
            o.setCustomerId(rs.getInt("CustomerID"));
            o.setCustomerUsername(rs.getString("CustomerUsername"));
            o.setRestaurantId(rs.getInt("RestaurantID"));
            o.setStatus(rs.getString("Status"));
            o.setCreatedAt(rs.getTimestamp("CreatedAt") != null ? rs.getTimestamp("CreatedAt").toLocalDateTime() : null);
            o.setSentAt(rs.getTimestamp("SentAt") != null ? rs.getTimestamp("SentAt").toLocalDateTime() : null);
            o.setAcceptedAt(rs.getTimestamp("AcceptedAt") != null ? rs.getTimestamp("AcceptedAt").toLocalDateTime() : null);
            o.setTotalAmount(rs.getBigDecimal("TotalAmount"));
            o.setDiscountAmount(rs.getBigDecimal("DiscountAmount"));
            return o;
        }, restaurantId);
    }

    /** Returns items in an order (for the order detail page). */
    public List<MenuItem> findItemsByOrder(int orderId) {
        String sql =
            "SELECT mi.MenuItemID, mi.RestaurantID, mc.CategoryName, mi.ItemName, "
          + "mi.Description, mi.Price, mi.ImageURL, mi.IsAvailable, oi.Quantity "
          + "FROM OrderItem oi "
          + "JOIN MenuItem mi ON oi.MenuItemID = mi.MenuItemID "
          + "JOIN MenuCategory mc ON mi.CategoryID = mc.CategoryID "
          + "WHERE oi.OrderID = ?";
        return jdbc.query(sql, (rs, rowNum) -> {
            MenuItem m = new MenuItem();
            m.setMenuItemId(rs.getInt("MenuItemID"));
            m.setRestaurantId(rs.getInt("RestaurantID"));
            m.setCategoryName(rs.getString("CategoryName"));
            m.setItemName(rs.getString("ItemName") + "  (x" + rs.getInt("Quantity") + ")");
            m.setDescription(rs.getString("Description"));
            m.setPrice(rs.getBigDecimal("Price"));
            m.setImageUrl(rs.getString("ImageURL"));
            m.setAvailable(rs.getBoolean("IsAvailable"));
            return m;
        }, orderId);
    }

    /**
     * Accepts an order: sets Status='Accepted' and AcceptedAt=NOW().
     * Spec: manager manually accepts orders.
     */
    public void acceptOrder(int orderId) {
        jdbc.update("UPDATE Orders SET Status='Accepted', AcceptedAt=NOW() WHERE OrderID=?", orderId);
    }

    /**
     * Returns all individual ratings for a restaurant, newest first.
     * Used on the manager ratings detail page.
     */
    public List<java.util.Map<String, Object>> findRatingsByRestaurant(int restaurantId) {
        String sql =
            "SELECT r.RatingID, r.RatingValue, r.Comment, r.RatingDate, "
          + "u.Username AS CustomerUsername "
          + "FROM Rating r "
          + "JOIN Users u ON r.CustomerID = u.UserID "
          + "WHERE r.RestaurantID = ? "
          + "ORDER BY r.RatingDate DESC";
        return jdbc.queryForList(sql, restaurantId);
    }

    public double getAverageRating(int restaurantId) {
        Double avg = jdbc.queryForObject(
            "SELECT COALESCE(AVG(RatingValue),0) FROM Rating WHERE RestaurantID=?",
            Double.class, restaurantId);
        return avg != null ? avg : 0.0;
    }

    public int getRatingCount(int restaurantId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM Rating WHERE RestaurantID=?",
            Integer.class, restaurantId);
        return count != null ? count : 0;
    }

    /**
     * Checks whether a manager owns a specific restaurant.
     * Used by all admin controllers to prevent unauthorized access.
     */
    public boolean isManagerOf(int managerId, int restaurantId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM Restaurant WHERE RestaurantID=? AND ManagerID=?",
            Integer.class, restaurantId, managerId);
        return count != null && count > 0;
    }
}
