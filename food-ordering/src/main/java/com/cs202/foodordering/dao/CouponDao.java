package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.Coupon;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Database operations for the Coupon table.
 * All SQL is manually written — no ORM, no auto-generated queries.
 */
@Repository
public class CouponDao {

    private final JdbcTemplate jdbc;

    public CouponDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // ---- CUSTOMER-SIDE ----

    /**
     * Looks up a coupon by its unique code.
     * Validity checks (restaurant match, dates, usage status) are done in OrderService.
     */
    public Coupon findByCode(String code) {
        String sql =
            "SELECT CouponID, RestaurantID, CouponCode, DiscountType, DiscountValue, "
          + "StartDate, EndDate, UsageStatus "
          + "FROM Coupon WHERE CouponCode = ?";

        List<Coupon> list = jdbc.query(sql, (rs, n) -> {
            Coupon c = new Coupon();
            c.setCouponId(rs.getInt("CouponID"));
            c.setRestaurantId(rs.getInt("RestaurantID"));
            c.setCouponCode(rs.getString("CouponCode"));
            c.setDiscountType(rs.getString("DiscountType"));
            c.setDiscountValue(rs.getBigDecimal("DiscountValue"));
            c.setStartDate(rs.getDate("StartDate").toLocalDate());
            c.setEndDate(rs.getDate("EndDate").toLocalDate());
            c.setUsageStatus(rs.getString("UsageStatus"));
            return c;
        }, code);

        return list.isEmpty() ? null : list.get(0);
    }

    /** Marks a coupon as Used after it has been applied to an order. */
    public void markUsed(int couponId) {
        jdbc.update("UPDATE Coupon SET UsageStatus = 'Used' WHERE CouponID = ?", couponId);
    }

    // ---- MANAGER-SIDE ----

    /** Lists all coupons for a restaurant (manager coupon management page). */
    public List<Coupon> findByRestaurant(int restaurantId) {
        String sql =
            "SELECT CouponID, RestaurantID, CouponCode, DiscountType, DiscountValue, "
          + "StartDate, EndDate, UsageStatus FROM Coupon "
          + "WHERE RestaurantID = ? ORDER BY EndDate DESC";

        return jdbc.query(sql, (rs, n) -> {
            Coupon c = new Coupon();
            c.setCouponId(rs.getInt("CouponID"));
            c.setRestaurantId(rs.getInt("RestaurantID"));
            c.setCouponCode(rs.getString("CouponCode"));
            c.setDiscountType(rs.getString("DiscountType"));
            c.setDiscountValue(rs.getBigDecimal("DiscountValue"));
            c.setStartDate(rs.getDate("StartDate").toLocalDate());
            c.setEndDate(rs.getDate("EndDate").toLocalDate());
            c.setUsageStatus(rs.getString("UsageStatus"));
            return c;
        }, restaurantId);
    }

    /**
     * Creates a new coupon with UsageStatus = 'Unused'.
     * Throws DataIntegrityViolationException on duplicate CouponCode (UNIQUE constraint).
     */
    public void insertCoupon(int restaurantId, String code, String discountType,
                             BigDecimal discountValue,
                             LocalDate startDate, LocalDate endDate) {
        jdbc.update(
            "INSERT INTO Coupon "
          + "(RestaurantID, CouponCode, DiscountType, DiscountValue, StartDate, EndDate, UsageStatus) "
          + "VALUES (?, ?, ?, ?, ?, ?, 'Unused')",
            restaurantId,
            code.trim().toUpperCase(),
            discountType,
            discountValue,
            java.sql.Date.valueOf(startDate),
            java.sql.Date.valueOf(endDate));
    }

    /** Deletes a coupon (manager action). */
    public void deleteCoupon(int couponId, int restaurantId) {
        jdbc.update("DELETE FROM Coupon WHERE CouponID = ? AND RestaurantID = ?",
                couponId, restaurantId);
    }
}
