package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.dao.UserDao;
import com.cs202.foodordering.model.Cart;
import com.cs202.foodordering.model.MenuItem;
import com.cs202.foodordering.model.Restaurant;
import com.cs202.foodordering.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Customer screens: restaurants in the customer's city + selected restaurant's menu.
 */
@Controller
public class CustomerController {

    private final UserDao userDao;
    private final RestaurantDao restaurantDao;

    public CustomerController(UserDao userDao, RestaurantDao restaurantDao) {
        this.userDao = userDao;
        this.restaurantDao = restaurantDao;
    }

    /** Returns the logged-in user from the session, or null if not logged in. */
    private User currentUser(HttpSession session) {
        Object u = session.getAttribute("user");
        return (u instanceof User) ? (User) u : null;
    }

    /**
     * Customer home page: lists restaurants in the customer's city/cities.
     * Customers can only see restaurants located in their own city (spec requirement).
     */
    @GetMapping("/customer/home")
    public String home(@RequestParam(value = "q", required = false) String q,
                       HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) {
            return "redirect:/login"; // must be logged in
        }

        // If a search term is provided, search by keyword/name/cuisine and rank results;
        // otherwise list all restaurants in the customer's city. City filter applies in both cases.
        List<String> cities = userDao.findCitiesByUser(user.getUserId());
        boolean searching = q != null && !q.isBlank();
        String term = searching ? q.trim() : "";

        List<Restaurant> restaurants = new ArrayList<>();
        for (String city : cities) {
            if (searching) {
                restaurants.addAll(restaurantDao.searchByCityAndKeyword(city, term));
            } else {
                restaurants.addAll(restaurantDao.findByCity(city));
            }
        }

        model.addAttribute("user", user);
        model.addAttribute("cities", cities);
        model.addAttribute("restaurants", restaurants);
        model.addAttribute("query", term); // search box value + result heading
        return "customer_home";
    }

    /**
     * Displays the selected restaurant's menu, grouped by category.
     * Grouping is done here in the backend; Thymeleaf only renders it.
     */
    @GetMapping("/customer/restaurant/{id}/menu")
    public String menu(@PathVariable("id") int restaurantId,
                       HttpSession session, Model model) {
        User user = currentUser(session);
        if (user == null) {
            return "redirect:/login";
        }

        Restaurant restaurant = restaurantDao.findById(restaurantId);
        List<MenuItem> items = restaurantDao.findAvailableMenuByRestaurant(restaurantId);

        // Category name -> items in that category. LinkedHashMap preserves insertion order.
        Map<String, List<MenuItem>> grouped = new LinkedHashMap<>();
        for (MenuItem item : items) {
            grouped.computeIfAbsent(item.getCategoryName(), k -> new ArrayList<>()).add(item);
        }

        // Cart item count for the cart badge in the header
        Cart cart = (Cart) session.getAttribute("cart");
        int cartItemCount = (cart != null) ? cart.getTotalItemCount() : 0;

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("menuByCategory", grouped);
        model.addAttribute("cartItemCount", cartItemCount);
        return "menu";
    }
}
