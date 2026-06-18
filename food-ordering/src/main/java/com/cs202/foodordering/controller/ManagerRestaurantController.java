package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.ManagerDao;
import com.cs202.foodordering.dao.RestaurantAdminDao;
import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.model.Restaurant;
import com.cs202.foodordering.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Manager CRUD for Restaurant profiles and keyword associations.
 * Create a new restaurant or edit an existing one.
 */
@Controller
public class ManagerRestaurantController {

    private final ManagerDao managerDao;
    private final RestaurantAdminDao restaurantAdminDao;
    private final RestaurantDao restaurantDao;

    public ManagerRestaurantController(ManagerDao managerDao,
                                        RestaurantAdminDao restaurantAdminDao,
                                        RestaurantDao restaurantDao) {
        this.managerDao = managerDao;
        this.restaurantAdminDao = restaurantAdminDao;
        this.restaurantDao = restaurantDao;
    }

    private User currentManager(HttpSession session) {
        Object u = session.getAttribute("user");
        if (u instanceof User usr && "Manager".equals(usr.getUserType())) return usr;
        return null;
    }

    private boolean canManage(User user, int restaurantId) {
        return user != null && managerDao.isManagerOf(user.getUserId(), restaurantId);
    }

    // ---- CREATE NEW RESTAURANT ----

    @GetMapping("/manager/restaurant/new")
    public String newForm(HttpSession session, Model model) {
        User user = currentManager(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("restaurant", new Restaurant());
        model.addAttribute("keywords", List.of());
        model.addAttribute("editMode", false);
        return "manager_restaurant_form";
    }

    @PostMapping("/manager/restaurant/new")
    public String createRestaurant(@RequestParam String restaurantName,
                                   @RequestParam String cuisineType,
                                   @RequestParam String city,
                                   @RequestParam String addressText,
                                   HttpSession session, Model model) {
        User user = currentManager(session);
        if (user == null) return "redirect:/login";

        if (restaurantName.isBlank() || cuisineType.isBlank()
                || city.isBlank() || addressText.isBlank()) {
            model.addAttribute("error", "All fields are required.");
            model.addAttribute("user", user);
            model.addAttribute("restaurant", new Restaurant());
            model.addAttribute("keywords", List.of());
            model.addAttribute("editMode", false);
            return "manager_restaurant_form";
        }

        int restaurantId = restaurantAdminDao.insertRestaurant(
                user.getUserId(), restaurantName, cuisineType, city, addressText);
        return "redirect:/manager/restaurant/" + restaurantId + "/edit?success=Restaurant+created.";
    }

    // ---- EDIT EXISTING RESTAURANT ----

    @GetMapping("/manager/restaurant/{id}/edit")
    public String editForm(@PathVariable("id") int restaurantId,
                           @RequestParam(required = false) String error,
                           @RequestParam(required = false) String success,
                           HttpSession session, Model model) {
        User user = currentManager(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        Restaurant restaurant = restaurantDao.findById(restaurantId);
        List<Map<String, Object>> keywords =
                restaurantAdminDao.findKeywordsByRestaurant(restaurantId);

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("keywords", keywords);
        model.addAttribute("editMode", true);
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        return "manager_restaurant_form";
    }

    @PostMapping("/manager/restaurant/{id}/edit")
    public String updateRestaurant(@PathVariable("id") int restaurantId,
                                   @RequestParam String restaurantName,
                                   @RequestParam String cuisineType,
                                   @RequestParam String city,
                                   @RequestParam String addressText,
                                   HttpSession session, RedirectAttributes ra) {
        User user = currentManager(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        if (restaurantName.isBlank() || cuisineType.isBlank()
                || city.isBlank() || addressText.isBlank()) {
            ra.addAttribute("error", "All fields are required.");
            return "redirect:/manager/restaurant/" + restaurantId + "/edit";
        }

        restaurantAdminDao.updateRestaurant(restaurantId, restaurantName,
                cuisineType, city, addressText);
        ra.addAttribute("success", "Restaurant profile updated.");
        return "redirect:/manager/restaurant/" + restaurantId + "/edit";
    }

    // ---- KEYWORD MANAGEMENT ----

    @PostMapping("/manager/restaurant/{id}/keyword/add")
    public String addKeyword(@PathVariable("id") int restaurantId,
                             @RequestParam String keywordName,
                             HttpSession session, RedirectAttributes ra) {
        User user = currentManager(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        if (keywordName.isBlank()) {
            ra.addAttribute("error", "Keyword cannot be empty.");
        } else {
            boolean added = restaurantAdminDao.addKeyword(restaurantId, keywordName);
            ra.addAttribute(added ? "success" : "error",
                    added ? "Keyword '" + keywordName.trim().toLowerCase() + "' added."
                          : "Keyword already linked to this restaurant.");
        }
        return "redirect:/manager/restaurant/" + restaurantId + "/edit";
    }

    @PostMapping("/manager/restaurant/{id}/keyword/{keywordId}/remove")
    public String removeKeyword(@PathVariable("id") int restaurantId,
                                @PathVariable("keywordId") int keywordId,
                                HttpSession session, RedirectAttributes ra) {
        User user = currentManager(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        restaurantAdminDao.removeKeyword(restaurantId, keywordId);
        ra.addAttribute("success", "Keyword removed.");
        return "redirect:/manager/restaurant/" + restaurantId + "/edit";
    }
}
