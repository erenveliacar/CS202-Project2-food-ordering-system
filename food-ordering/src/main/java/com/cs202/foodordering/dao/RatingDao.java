package com.cs202.foodordering.dao;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.cs202.foodordering.model.Order;

/**
 * Database operations for customer order tracking and rating submission.
 * All SQL is manually written.
 */
@Repository
public class RatingDao {

    private final JdbcTemplate jdbc;

    public RatingDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /**
     * Returns all orders for a customer with restaurant name and whether
     * the order already has a rating.
     * Ordered by most recent first.
     */
    public List<Order> findOrdersByCustomer(int customerId) {
        String sql =
            "SELECT o.OrderID, o.CustomerID, o.RestaurantID, r.RestaurantName, "
          + "o.Status, o.CreatedAt, o.SentAt, o.AcceptedAt, "
          + "o.TotalAmount, o.DiscountAmount, "
          + "EXISTS(SELECT 1 FROM Rating rt WHERE rt.OrderID = o.OrderID) AS HasRating "
          + "FROM Orders o "
          + "JOIN Restaurant r ON o.RestaurantID = r.RestaurantID "
          + "WHERE o.CustomerID = ? "
          + "ORDER BY o.CreatedAt DESC";

        return jdbc.query(sql, (rs, rowNum) -> {
            Order o = new Order();
            o.setOrderId(rs.getInt("OrderID"));
            o.setCustomerId(rs.getInt("CustomerID"));
            o.setRestaurantId(rs.getInt("RestaurantID"));
            o.setRestaurantName(rs.getString("RestaurantName"));
            o.setStatus(rs.getString("Status"));
            o.setCreatedAt(rs.getTimestamp("CreatedAt") != null
                    ? rs.getTimestamp("CreatedAt").toLocalDateTime() : null);
            o.setSentAt(rs.getTimestamp("SentAt") != null
                    ? rs.getTimestamp("SentAt").toLocalDateTime() : null);
            o.setAcceptedAt(rs.getTimestamp("AcceptedAt") != null
                    ? rs.getTimestamp("AcceptedAt").toLocalDateTime() : null);
            o.setTotalAmount(rs.getBigDecimal("TotalAmount"));
            o.setDiscountAmount(rs.getBigDecimal("DiscountAmount"));
            o.setHasRating(rs.getBoolean("HasRating"));
            return o;
        }, customerId);
    }

    /**
     * Inserts a rating (1-5) with an optional comment.
     * Spec: customer can rate a restaurant after order is Accepted,
     * within 24 hours.
     */
    public void insertRating(int orderId, int customerId, int restaurantId,
                             int ratingValue, String comment) {
        String sql = "INSERT INTO Rating (OrderID, CustomerID, RestaurantID, RatingValue, Comment) "
                   + "VALUES (?, ?, ?, ?, ?)";
        jdbc.update(sql, orderId, customerId, restaurantId, ratingValue,
                comment != null && !comment.isBlank() ? comment : null);
    }

    /** Checks whether an order already has a rating. */
    public boolean hasRating(int orderId) {
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM Rating WHERE OrderID = ?", Integer.class, orderId);
        return count != null && count > 0;
    }

    /** Fetches a single order by ID (for the rating form page). */
    public Order findOrderById(int orderId) {
        String sql =
            "SELECT o.OrderID, o.CustomerID, o.RestaurantID, r.RestaurantName, "
          + "o.Status, o.AcceptedAt, o.TotalAmount, o.DiscountAmount "
          + "FROM Orders o "
          + "JOIN Restaurant r ON o.RestaurantID = r.RestaurantID "
          + "WHERE o.OrderID = ?";
        List<Order> list = jdbc.query(sql, (rs, rowNum) -> {
            Order o = new Order();
            o.setOrderId(rs.getInt("OrderID"));
            o.setCustomerId(rs.getInt("CustomerID"));
            o.setRestaurantId(rs.getInt("RestaurantID"));
            o.setRestaurantName(rs.getString("RestaurantName"));
            o.setStatus(rs.getString("Status"));
            o.setAcceptedAt(rs.getTimestamp("AcceptedAt") != null
                    ? rs.getTimestamp("AcceptedAt").toLocalDateTime() : null);
            o.setTotalAmount(rs.getBigDecimal("TotalAmount"));
            o.setDiscountAmount(rs.getBigDecimal("DiscountAmount"));
            return o;
        }, orderId);
        return list.isEmpty() ? null : list.get(0);
    }
}
