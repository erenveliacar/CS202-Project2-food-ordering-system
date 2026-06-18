package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.CouponDao;
import com.cs202.foodordering.dao.ManagerDao;
import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.model.Coupon;
import com.cs202.foodordering.model.Restaurant;
import com.cs202.foodordering.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Manager CRUD for coupons.
 *
 * Managers can create discount coupons (percentage or fixed amount) with a validity
 * date range, and delete coupons they no longer need. Each coupon code is globally
 * unique (UNIQUE constraint on CouponCode). Coupons start as 'Unused' and become
 * 'Used' when a customer applies one during order placement.
 *
 * Deleting a coupon that was already used in an order is safe — the Orders table
 * has ON DELETE SET NULL on the CouponID foreign key.
 */
@Controller
public class ManagerCouponController {

    private final ManagerDao managerDao;
    private final CouponDao couponDao;
    private final RestaurantDao restaurantDao;

    public ManagerCouponController(ManagerDao managerDao, CouponDao couponDao,
                                    RestaurantDao restaurantDao) {
        this.managerDao = managerDao;
        this.couponDao = couponDao;
        this.restaurantDao = restaurantDao;
    }

    private User currentUser(HttpSession session) {
        Object u = session.getAttribute("user");
        return (u instanceof User) ? (User) u : null;
    }

    private boolean canManage(User user, int restaurantId) {
        return user != null && "Manager".equals(user.getUserType())
                && managerDao.isManagerOf(user.getUserId(), restaurantId);
    }

    @GetMapping("/manager/restaurant/{id}/coupons")
    public String couponsPage(@PathVariable("id") int restaurantId,
                              @RequestParam(required = false) String error,
                              @RequestParam(required = false) String success,
                              HttpSession session, Model model) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        Restaurant restaurant = restaurantDao.findById(restaurantId);
        List<Coupon> coupons = couponDao.findByRestaurant(restaurantId);

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("coupons", coupons);
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        return "manager_coupons";
    }

    @PostMapping("/manager/restaurant/{id}/coupon/add")
    public String addCoupon(@PathVariable("id") int restaurantId,
                            @RequestParam String couponCode,
                            @RequestParam String discountType,
                            @RequestParam BigDecimal discountValue,
                            @RequestParam String startDate,
                            @RequestParam String endDate,
                            HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        // Validate all inputs server-side (mirrors the DB CHECK constraints with user-friendly messages)
        if (couponCode == null || couponCode.isBlank()) {
            ra.addAttribute("error", "Coupon code cannot be empty.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }
        if (!discountType.equals("Percentage") && !discountType.equals("Amount")) {
            ra.addAttribute("error", "Invalid discount type.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }
        if (discountValue == null || discountValue.compareTo(BigDecimal.ZERO) <= 0) {
            ra.addAttribute("error", "Discount value must be positive.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }
        if ("Percentage".equals(discountType) && discountValue.compareTo(new BigDecimal("100")) > 0) {
            ra.addAttribute("error", "Percentage discount cannot exceed 100.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }

        LocalDate start, end;
        try {
            start = LocalDate.parse(startDate);
            end = LocalDate.parse(endDate);
        } catch (DateTimeParseException e) {
            ra.addAttribute("error", "Invalid date format.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }
        if (end.isBefore(start)) {
            ra.addAttribute("error", "End date must be on or after start date.");
            return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
        }

        try {
            couponDao.insertCoupon(restaurantId, couponCode, discountType, discountValue, start, end);
            ra.addAttribute("success", "Coupon created.");
        } catch (DataIntegrityViolationException e) {
            ra.addAttribute("error", "Coupon code '" + couponCode.toUpperCase() + "' already exists.");
        }
        return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
    }

    @PostMapping("/manager/restaurant/{id}/coupon/{couponId}/delete")
    public String deleteCoupon(@PathVariable("id") int restaurantId,
                               @PathVariable("couponId") int couponId,
                               HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        couponDao.deleteCoupon(couponId, restaurantId);
        ra.addAttribute("success", "Coupon deleted.");
        return "redirect:/manager/restaurant/" + restaurantId + "/coupons";
    }
}
