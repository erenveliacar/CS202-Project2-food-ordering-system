package com.cs202.foodordering.service;

import com.cs202.foodordering.dao.CouponDao;
import com.cs202.foodordering.dao.OrderDao;
import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.model.Cart;
import com.cs202.foodordering.model.Coupon;
import com.cs202.foodordering.model.CouponValidation;
import com.cs202.foodordering.model.MenuItem;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Order placement and coupon business logic.
 *
 * @Transactional on placeOrder ensures the Orders INSERT, all OrderItem INSERTs,
 * and the coupon "mark used" UPDATE happen atomically — if any step fails,
 * everything is rolled back (e.g. the coupon is NOT consumed if the order fails).
 */
@Service
public class OrderService {

    private final OrderDao orderDao;
    private final RestaurantDao restaurantDao;
    private final CouponDao couponDao;

    public OrderService(OrderDao orderDao, RestaurantDao restaurantDao, CouponDao couponDao) {
        this.orderDao = orderDao;
        this.restaurantDao = restaurantDao;
        this.couponDao = couponDao;
    }

    /**
     * Sums price x quantity for every item in the cart, reading the CURRENT price
     * from the database (never trusting a stale price stored in the session).
     * This is the order subtotal BEFORE any coupon discount.
     */
    public BigDecimal calculateSubtotal(Cart cart) {
        if (cart == null || cart.isEmpty() || cart.getRestaurantId() == null) {
            return BigDecimal.ZERO;
        }
        Map<Integer, MenuItem> itemMap = loadItemMap(cart.getRestaurantId());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.getItems().entrySet()) {
            MenuItem m = itemMap.get(entry.getKey());
            if (m != null) {
                subtotal = subtotal.add(m.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }
        return subtotal;
    }

    /**
     * Validates a coupon code against the restaurant the cart belongs to and,
     * if valid, computes the discount for the given subtotal.
     *
     * A coupon is valid only when ALL of the following hold (spec rules):
     *   1. the code exists,
     *   2. it belongs to THIS restaurant (coupons are restaurant-specific),
     *   3. its UsageStatus is 'Unused' (single-use),
     *   4. today is within [StartDate, EndDate] (validity period).
     *
     * Discount:
     *   - 'Percentage' -> subtotal * value / 100, rounded to 2 decimals,
     *   - 'Amount'     -> a flat amount, capped at the subtotal so the total never goes below 0.
     *
     * This is the single source of truth used by both the cart screen
     * (to show the discount / reason) and placeOrder (to actually apply it).
     */
    public CouponValidation validateCoupon(String rawCode, int restaurantId, BigDecimal subtotal) {
        if (rawCode == null || rawCode.isBlank()) {
            return CouponValidation.fail("Please enter a coupon code.");
        }
        String code = rawCode.trim();

        Coupon c = couponDao.findByCode(code);
        if (c == null) {
            return CouponValidation.fail("Coupon code '" + code + "' was not found.");
        }
        if (c.getRestaurantId() != restaurantId) {
            return CouponValidation.fail("This coupon is not valid for this restaurant.");
        }
        if ("Used".equalsIgnoreCase(c.getUsageStatus())) {
            return CouponValidation.fail("This coupon has already been used.");
        }
        LocalDate today = LocalDate.now();
        if (today.isBefore(c.getStartDate()) || today.isAfter(c.getEndDate())) {
            return CouponValidation.fail("This coupon is expired or not yet active.");
        }

        BigDecimal discount;
        if (c.isPercentage()) {
            discount = subtotal.multiply(c.getDiscountValue())
                               .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else { // 'Amount'
            discount = c.getDiscountValue();
        }
        // Never discount more than the subtotal (keeps TotalAmount >= 0, per the CHECK constraint).
        if (discount.compareTo(subtotal) > 0) {
            discount = subtotal;
        }
        return CouponValidation.ok(c, discount);
    }

    /**
     * Converts a cart into an order:
     *   1. Re-reads current prices and computes the subtotal.
     *   2. Re-validates the coupon (if any) and computes the discount.
     *   3. Inserts into Orders with Status='Sent' (TotalAmount = subtotal - discount).
     *   4. Inserts every cart item into OrderItem.
     *   5. Marks the coupon as 'Used' when one was applied.
     *
     * The coupon is re-validated here (not trusted from the session) so a coupon
     * that expired or was used between viewing the cart and confirming is simply
     * ignored rather than wrongly applied.
     *
     * @return the generated OrderID
     */
    @Transactional
    public int placeOrder(int customerId, Cart cart, String couponCode) {
        int restaurantId = cart.getRestaurantId();
        Map<Integer, MenuItem> itemMap = loadItemMap(restaurantId);

        // 1. Subtotal from current DB prices
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : cart.getItems().entrySet()) {
            MenuItem m = itemMap.get(entry.getKey());
            if (m != null) {
                subtotal = subtotal.add(m.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            }
        }

        // 2. Coupon (optional) — re-validate; apply only if still valid
        Integer couponId = null;
        BigDecimal discount = BigDecimal.ZERO;
        if (couponCode != null && !couponCode.isBlank()) {
            CouponValidation v = validateCoupon(couponCode, restaurantId, subtotal);
            if (v.isValid()) {
                couponId = v.getCoupon().getCouponId();
                discount = v.getDiscount();
            }
        }

        BigDecimal total = subtotal.subtract(discount);

        // 3. Insert order (Status='Sent', SentAt=NOW())
        int orderId = orderDao.insertOrder(customerId, restaurantId, couponId, total, discount);

        // 4. Insert each line, storing the unit price at order time
        for (Map.Entry<Integer, Integer> entry : cart.getItems().entrySet()) {
            MenuItem m = itemMap.get(entry.getKey());
            if (m != null) {
                orderDao.insertOrderItem(orderId, restaurantId,
                        entry.getKey(), entry.getValue(), m.getPrice());
            }
        }

        // 5. Consume the coupon (inside the same transaction)
        if (couponId != null) {
            couponDao.markUsed(couponId);
        }

        return orderId;
    }

    /** Loads the restaurant's menu into a menuItemId -> MenuItem map for quick lookup. */
    private Map<Integer, MenuItem> loadItemMap(int restaurantId) {
        List<MenuItem> menuItems = restaurantDao.findMenuByRestaurant(restaurantId);
        Map<Integer, MenuItem> itemMap = new HashMap<>();
        for (MenuItem m : menuItems) itemMap.put(m.getMenuItemId(), m);
        return itemMap;
    }
}
