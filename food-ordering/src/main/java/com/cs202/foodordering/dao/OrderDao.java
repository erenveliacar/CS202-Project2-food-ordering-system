package com.cs202.foodordering.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Types;

/**
 * Database operations for Orders and OrderItem tables.
 * All SQL is manually written — no ORM, no auto-generated queries.
 */
@Repository
public class OrderDao {

    private final JdbcTemplate jdbc;

    public OrderDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Inserts a new order (Status='Sent', SentAt=NOW()).
     * CouponID is nullable.
     * Returns the auto-generated OrderID.
     */
    public int insertOrder(int customerId, int restaurantId, Integer couponId,
                           BigDecimal totalAmount, BigDecimal discountAmount) {
        String sql = "INSERT INTO Orders "
                   + "(CustomerID, RestaurantID, CouponID, Status, SentAt, TotalAmount, DiscountAmount) "
                   + "VALUES (?, ?, ?, 'Sent', NOW(), ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, customerId);
            ps.setInt(2, restaurantId);
            if (couponId == null) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, couponId);
            ps.setBigDecimal(4, totalAmount);
            ps.setBigDecimal(5, discountAmount);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    /**
     * Inserts a single order item.
     * RestaurantID is included for the composite FK constraint
     * (ensures item belongs to the same restaurant as the order).
     */
    public void insertOrderItem(int orderId, int restaurantId,
                                int menuItemId, int quantity, BigDecimal unitPrice) {
        String sql = "INSERT INTO OrderItem "
                   + "(OrderID, RestaurantID, MenuItemID, Quantity, UnitPrice) "
                   + "VALUES (?, ?, ?, ?, ?)";
        jdbc.update(sql, orderId, restaurantId, menuItemId, quantity, unitPrice);
    }
}
