package com.cs202.foodordering.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a row in the Coupon table.
 *
 * DiscountType is either 'Percentage' (DiscountValue is a percent, e.g. 10 = 10%)
 * or 'Amount' (DiscountValue is a flat TL amount, e.g. 50 = 50 TL off).
 * UsageStatus is 'Unused' or 'Used'. A coupon is single-use (one flag per coupon).
 */
public class Coupon {
    private int couponId;
    private int restaurantId;
    private String couponCode;
    private String discountType;   // 'Percentage' or 'Amount'
    private BigDecimal discountValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private String usageStatus;    // 'Unused' or 'Used'

    public int getCouponId() { return couponId; }
    public void setCouponId(int v) { this.couponId = v; }

    public int getRestaurantId() { return restaurantId; }
    public void setRestaurantId(int v) { this.restaurantId = v; }

    public String getCouponCode() { return couponCode; }
    public void setCouponCode(String v) { this.couponCode = v; }

    public String getDiscountType() { return discountType; }
    public void setDiscountType(String v) { this.discountType = v; }

    public BigDecimal getDiscountValue() { return discountValue; }
    public void setDiscountValue(BigDecimal v) { this.discountValue = v; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate v) { this.startDate = v; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate v) { this.endDate = v; }

    public String getUsageStatus() { return usageStatus; }
    public void setUsageStatus(String v) { this.usageStatus = v; }

    public boolean isPercentage() { return "Percentage".equals(discountType); }
}
