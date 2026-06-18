package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.RatingDao;
import com.cs202.foodordering.model.Order;
import com.cs202.foodordering.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Customer order tracking and rating submission.
 *
 * GET  /customer/orders              → list all orders with status
 * GET  /customer/order/{id}/rate     → rating form
 * POST /customer/order/{id}/rate     → submit rating
 */
@Controller
public class CustomerOrderController {

    private final RatingDao ratingDao;

    public CustomerOrderController(RatingDao ratingDao) {
        this.ratingDao = ratingDao;
    }

    private User currentUser(HttpSession session) {
        Object u = session.getAttribute("user");
        return (u instanceof User) ? (User) u : null;
    }

    /**
     * Shows all orders for the logged-in customer.
     * For each Accepted order: checks if it can still be rated
     * (no existing rating AND within 24 hours of AcceptedAt).
     */
    @GetMapping("/customer/orders")
    public String myOrders(HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";

        List<Order> orders = ratingDao.findOrdersByCustomer(user.getUserId());

        // Compute canRate flag for each order in Java
        // (business rule: Accepted + no rating yet + within 24 hours)
        LocalDateTime now = LocalDateTime.now();
        for (Order o : orders) {
            boolean canRate = "Accepted".equals(o.getStatus())
                    && !o.isHasRating()
                    && o.getAcceptedAt() != null
                    && o.getAcceptedAt().plusHours(24).isAfter(now);
            o.setCanRate(canRate);
        }

        model.addAttribute("user", user);
        model.addAttribute("orders", orders);
        return "my_orders";
    }

    /**
     * Shows the rating form for an accepted order.
     * Guards: order must belong to this customer, be Accepted,
     * have no existing rating, and be within 24 hours.
     */
    @GetMapping("/customer/order/{id}/rate")
    public String rateForm(@PathVariable("id") int orderId,
                           HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";

        Order order = ratingDao.findOrderById(orderId);
        if (order == null || order.getCustomerId() != user.getUserId()) {
            return "redirect:/customer/orders";
        }

        boolean canRate = "Accepted".equals(order.getStatus())
                && !ratingDao.hasRating(orderId)
                && order.getAcceptedAt() != null
                && order.getAcceptedAt().plusHours(24).isAfter(LocalDateTime.now());

        if (!canRate) return "redirect:/customer/orders";

        model.addAttribute("user", user);
        model.addAttribute("order", order);
        return "rate";
    }

    /**
     * Submits a rating (1-5 stars + optional comment).
     * Spec: rating allowed only after Accepted, within 24 hours.
     * Double-submission guard: hasRating() checked again before insert.
     */
    @PostMapping("/customer/order/{id}/rate")
    public String submitRating(@PathVariable("id") int orderId,
                               @RequestParam int ratingValue,
                               @RequestParam(required = false) String comment,
                               HttpSession session) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";

        Order order = ratingDao.findOrderById(orderId);
        if (order == null || order.getCustomerId() != user.getUserId()) {
            return "redirect:/customer/orders";
        }

        boolean canRate = "Accepted".equals(order.getStatus())
                && !ratingDao.hasRating(orderId)
                && order.getAcceptedAt() != null
                && order.getAcceptedAt().plusHours(24).isAfter(LocalDateTime.now());

        if (canRate) {
            ratingDao.insertRating(orderId, user.getUserId(),
                    order.getRestaurantId(), ratingValue, comment);
        }

        return "redirect:/customer/orders";
    }
}
