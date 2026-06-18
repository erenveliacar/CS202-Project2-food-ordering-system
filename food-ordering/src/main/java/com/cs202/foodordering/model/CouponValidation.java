package com.cs202.foodordering.model;

import java.math.BigDecimal;

/**
 * Result of validating a coupon against a cart.
 * Carries whether the coupon is usable, a human-readable message
 * (shown on the cart page when invalid), the matched Coupon row,
 * and the computed discount amount for the current subtotal.
 */
public class CouponValidation {

    private final boolean valid;
    private final String message;
    private final Coupon coupon;        // null when invalid
    private final BigDecimal discount;  // ZERO when invalid

    private CouponValidation(boolean valid, String message, Coupon coupon, BigDecimal discount) {
        this.valid = valid;
        this.message = message;
        this.coupon = coupon;
        this.discount = discount;
    }

    /** Coupon is usable; carries the matched row and the discount it produces. */
    public static CouponValidation ok(Coupon coupon, BigDecimal discount) {
        return new CouponValidation(true, null, coupon, discount);
    }

    /** Coupon cannot be applied; carries the reason to show the customer. */
    public static CouponValidation fail(String message) {
        return new CouponValidation(false, message, null, BigDecimal.ZERO);
    }

    public boolean isValid() { return valid; }
    public String getMessage() { return message; }
    public Coupon getCoupon() { return coupon; }
    public BigDecimal getDiscount() { return discount; }
}
