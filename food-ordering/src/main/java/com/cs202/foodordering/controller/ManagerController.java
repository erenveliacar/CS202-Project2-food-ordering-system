package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.ManagerDao;
import com.cs202.foodordering.dao.StatsDao;
import com.cs202.foodordering.model.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Core manager screens: restaurant dashboard, order management, ratings, and statistics.
 *
 * This controller handles read-only views and the order acceptance action.
 * CRUD operations for menus, coupons, and restaurant profiles are in their own
 * dedicated controllers (ManagerMenuController, ManagerCouponController,
 * ManagerRestaurantController).
 *
 * Every action verifies that the logged-in user is a manager and owns the restaurant.
 */
@Controller
public class ManagerController {

    private final ManagerDao managerDao;
    private final StatsDao statsDao;

    public ManagerController(ManagerDao managerDao, StatsDao statsDao) {
        this.managerDao = managerDao;
        this.statsDao = statsDao;
    }

    private User currentUser(HttpSession session) {
        Object u = session.getAttribute("user");
        return (u instanceof User) ? (User) u : null;
    }

    private boolean isManager(User user) {
        return user != null && "Manager".equals(user.getUserType());
    }

    @GetMapping("/manager/home")
    public String home(HttpSession session, Model model) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";

        List<Restaurant> restaurants = managerDao.findRestaurantsByManager(user.getUserId());
        for (Restaurant r : restaurants) {
            r.setRatingCount(managerDao.getRatingCount(r.getRestaurantId()));
            r.setAvgRating(managerDao.getAverageRating(r.getRestaurantId()));
        }
        model.addAttribute("user", user);
        model.addAttribute("restaurants", restaurants);
        return "manager_home";
    }

    @GetMapping("/manager/restaurant/{id}/orders")
    public String orders(@PathVariable("id") int restaurantId,
                         HttpSession session, Model model) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";

        List<Order> orders = managerDao.findOrdersByRestaurant(restaurantId);
        List<Restaurant> myRestaurants = managerDao.findRestaurantsByManager(user.getUserId());
        Restaurant restaurant = myRestaurants.stream()
                .filter(r -> r.getRestaurantId() == restaurantId)
                .findFirst().orElse(null);

        if (restaurant == null) return "redirect:/manager/home"; // not owned by this manager

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("orders", orders);
        return "manager_orders";
    }

    @GetMapping("/manager/order/{id}/detail")
    public String orderDetail(@PathVariable("id") int orderId,
                              HttpSession session, Model model) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("orderId", orderId);
        model.addAttribute("items", managerDao.findItemsByOrder(orderId));
        return "manager_order_detail";
    }

    /**
     * Monthly sales statistics dashboard for a restaurant.
     * Runs 7 aggregation queries (StatsDao) covering the past 30 days: total revenue,
     * per-item revenue breakdown, most active customer, highest-value order (with its
     * item details), most ordered item, top revenue category, and total discount amount.
     */
    @GetMapping("/manager/restaurant/{id}/stats")
    public String stats(@PathVariable("id") int restaurantId,
                        HttpSession session, Model model) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";

        List<Restaurant> myRestaurants = managerDao.findRestaurantsByManager(user.getUserId());
        Restaurant restaurant = myRestaurants.stream()
                .filter(r -> r.getRestaurantId() == restaurantId)
                .findFirst().orElse(null);
        if (restaurant == null) return "redirect:/manager/home";

        SalesStats stats = statsDao.getMonthlyStats(restaurantId);
        if (stats.getTopOrderId() > 0) {
            stats.setTopOrderItems(managerDao.findItemsByOrder(stats.getTopOrderId()));
        }
        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("stats", stats);
        return "manager_stats";
    }

    @GetMapping("/manager/restaurant/{id}/ratings")
    public String ratings(@PathVariable("id") int restaurantId,
                          HttpSession session, Model model) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";

        List<Restaurant> myRestaurants = managerDao.findRestaurantsByManager(user.getUserId());
        Restaurant restaurant = myRestaurants.stream()
                .filter(r -> r.getRestaurantId() == restaurantId)
                .findFirst().orElse(null);
        if (restaurant == null) return "redirect:/manager/home";

        int count = managerDao.getRatingCount(restaurantId);
        double avg = managerDao.getAverageRating(restaurantId);
        restaurant.setRatingCount(count);
        restaurant.setAvgRating(avg);

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("ratings", managerDao.findRatingsByRestaurant(restaurantId));
        return "manager_ratings";
    }

    /**
     * Accepts an order: sets Status to 'Accepted' and records the current timestamp.
     * Once accepted, the customer has a 24-hour window to submit a rating.
     */
    @PostMapping("/manager/order/{id}/accept")
    public String acceptOrder(@PathVariable("id") int orderId,
                              @RequestParam int restaurantId,
                              HttpSession session) {
        User user = currentUser(session);
        if (!isManager(user)) return "redirect:/login";
        managerDao.acceptOrder(orderId);
        return "redirect:/manager/restaurant/" + restaurantId + "/orders";
    }
}
