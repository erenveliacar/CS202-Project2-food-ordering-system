package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.model.*;
import com.cs202.foodordering.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;

/**
 * Handles cart operations, coupon application, and order placement.
 *
 * Flow: Menu -> Add to Cart -> Cart page (optionally apply coupon) -> Place Order -> Success
 *
 * The applied coupon code is kept in the HTTP session under "couponCode".
 * It is always RE-VALIDATED against the cart's restaurant before being shown
 * or applied, so switching restaurants or an expiring coupon can never leak a
 * wrong discount.
 */
@Controller
public class CartController {

    private static final String COUPON_SESSION_KEY = "couponCode";

    private final RestaurantDao restaurantDao;
    private final OrderService orderService;

    public CartController(RestaurantDao restaurantDao, OrderService orderService) {
        this.restaurantDao = restaurantDao;
        this.orderService = orderService;
    }

    private User currentUser(HttpSession session) {
        Object u = session.getAttribute("user");
        return (u instanceof User) ? (User) u : null;
    }

    private Cart getOrCreateCart(HttpSession session) {
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) { cart = new Cart(); session.setAttribute("cart", cart); }
        return cart;
    }

    /**
     * Adds an item to the cart.
     * If the item is from a different restaurant, the cart is cleared first
     * (spec: all items in an order must be from the same restaurant), and any
     * applied coupon is dropped because coupons are restaurant-specific.
     */
    @PostMapping("/customer/cart/add")
    public String addToCart(@RequestParam int menuItemId,
                            @RequestParam int restaurantId,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {
        if (currentUser(session) == null) return "redirect:/login";
        Cart cart = getOrCreateCart(session);
        if (cart.getRestaurantId() != null && !cart.getRestaurantId().equals(restaurantId)) {
            cart.clear();
            session.removeAttribute(COUPON_SESSION_KEY); // coupon belonged to the old restaurant
        }
        cart.setRestaurantId(restaurantId);
        cart.add(menuItemId, quantity);
        session.setAttribute("cart", cart);
        return "redirect:/customer/restaurant/" + restaurantId + "/menu";
    }

    @PostMapping("/customer/cart/remove")
    public String removeFromCart(@RequestParam int menuItemId, HttpSession session) {
        if (currentUser(session) == null) return "redirect:/login";
        Cart cart = getOrCreateCart(session);
        cart.remove(menuItemId);
        if (cart.isEmpty()) {
            cart.clear();
            session.removeAttribute(COUPON_SESSION_KEY);
        }
        session.setAttribute("cart", cart);
        return "redirect:/customer/cart";
    }

    @PostMapping("/customer/cart/clear")
    public String clearCart(HttpSession session) {
        if (currentUser(session) == null) return "redirect:/login";
        getOrCreateCart(session).clear();
        session.removeAttribute(COUPON_SESSION_KEY);
        return "redirect:/customer/home";
    }

    /**
     * Applies a coupon code to the current cart.
     * Validates via OrderService; on success the code is stored in the session,
     * on failure a specific reason is flashed back to the cart page.
     */
    @PostMapping("/customer/cart/coupon")
    public String applyCoupon(@RequestParam String couponCode,
                              HttpSession session, RedirectAttributes ra) {
        if (currentUser(session) == null) return "redirect:/login";
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/customer/cart";

        BigDecimal subtotal = orderService.calculateSubtotal(cart);
        CouponValidation v = orderService.validateCoupon(couponCode, cart.getRestaurantId(), subtotal);

        if (v.isValid()) {
            // store the canonical code from the DB row (avoids any casing mismatch)
            session.setAttribute(COUPON_SESSION_KEY, v.getCoupon().getCouponCode());
            ra.addFlashAttribute("couponMsg",
                    "Coupon \"" + v.getCoupon().getCouponCode() + "\" applied: -"
                            + v.getDiscount() + " TL");
        } else {
            session.removeAttribute(COUPON_SESSION_KEY);
            ra.addFlashAttribute("couponError", v.getMessage());
        }
        return "redirect:/customer/cart";
    }

    /** Removes an applied coupon from the cart. */
    @PostMapping("/customer/cart/coupon/remove")
    public String removeCoupon(HttpSession session) {
        if (currentUser(session) == null) return "redirect:/login";
        session.removeAttribute(COUPON_SESSION_KEY);
        return "redirect:/customer/cart";
    }

    @GetMapping("/customer/cart")
    public String viewCart(HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            model.addAttribute("user", user);
            model.addAttribute("cartLines", Collections.emptyList());
            model.addAttribute("subtotal", BigDecimal.ZERO);
            model.addAttribute("discount", BigDecimal.ZERO);
            model.addAttribute("total", BigDecimal.ZERO);
            model.addAttribute("appliedCoupon", null);
            model.addAttribute("restaurant", null);
            return "cart";
        }

        // Build the display lines and the subtotal from current DB prices.
        List<MenuItem> allItems = restaurantDao.findMenuByRestaurant(cart.getRestaurantId());
        Map<Integer, MenuItem> itemMap = new HashMap<>();
        for (MenuItem m : allItems) itemMap.put(m.getMenuItemId(), m);

        List<CartLine> lines = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> e : cart.getItems().entrySet()) {
            MenuItem m = itemMap.get(e.getKey());
            if (m != null) {
                CartLine line = new CartLine(m, e.getValue());
                lines.add(line);
                subtotal = subtotal.add(line.getSubtotal());
            }
        }

        // Re-validate any applied coupon against this cart's restaurant + subtotal.
        BigDecimal discount = BigDecimal.ZERO;
        String appliedCoupon = null;
        String storedCode = (String) session.getAttribute(COUPON_SESSION_KEY);
        if (storedCode != null) {
            CouponValidation v = orderService.validateCoupon(storedCode, cart.getRestaurantId(), subtotal);
            if (v.isValid()) {
                discount = v.getDiscount();
                appliedCoupon = v.getCoupon().getCouponCode();
            } else {
                // no longer valid (e.g. used elsewhere) -> drop it silently
                session.removeAttribute(COUPON_SESSION_KEY);
            }
        }

        BigDecimal total = subtotal.subtract(discount);

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurantDao.findById(cart.getRestaurantId()));
        model.addAttribute("cartLines", lines);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("discount", discount);
        model.addAttribute("total", total);
        model.addAttribute("appliedCoupon", appliedCoupon);
        return "cart";
    }

    /**
     * Places the order via OrderService (@Transactional).
     * Orders + OrderItems + coupon "mark used" are inserted atomically.
     */
    @PostMapping("/customer/order/place")
    public String placeOrder(HttpSession session) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/customer/cart";

        String couponCode = (String) session.getAttribute(COUPON_SESSION_KEY);
        int orderId = orderService.placeOrder(user.getUserId(), cart, couponCode);

        cart.clear();
        session.setAttribute("cart", cart);
        session.removeAttribute(COUPON_SESSION_KEY);
        return "redirect:/customer/order/" + orderId + "/success";
    }

    @GetMapping("/customer/order/{orderId}/success")
    public String orderSuccess(@PathVariable int orderId,
                               HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("orderId", orderId);
        return "order_success";
    }
}
