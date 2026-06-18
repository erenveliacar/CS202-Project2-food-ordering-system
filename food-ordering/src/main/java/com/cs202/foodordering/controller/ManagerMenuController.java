package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.ManagerDao;
import com.cs202.foodordering.dao.MenuAdminDao;
import com.cs202.foodordering.dao.RestaurantDao;
import com.cs202.foodordering.model.MenuCategory;
import com.cs202.foodordering.model.MenuItem;
import com.cs202.foodordering.model.Restaurant;
import com.cs202.foodordering.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;

/**
 * Manager CRUD for menu categories and menu items.
 * Every endpoint verifies ownership (isManagerOf) before acting.
 */
@Controller
public class ManagerMenuController {

    private final ManagerDao managerDao;
    private final MenuAdminDao menuAdminDao;
    private final RestaurantDao restaurantDao;

    public ManagerMenuController(ManagerDao managerDao, MenuAdminDao menuAdminDao,
                                  RestaurantDao restaurantDao) {
        this.managerDao = managerDao;
        this.menuAdminDao = menuAdminDao;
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

    /** Shows the menu admin page: categories list + items table + add forms. */
    @GetMapping("/manager/restaurant/{id}/menu")
    public String menuPage(@PathVariable("id") int restaurantId,
                           @RequestParam(required = false) String error,
                           @RequestParam(required = false) String success,
                           HttpSession session, Model model) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        Restaurant restaurant = restaurantDao.findById(restaurantId);
        List<MenuCategory> categories = menuAdminDao.findCategoriesByRestaurant(restaurantId);
        List<MenuItem> items = menuAdminDao.findItemsByRestaurant(restaurantId);

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurant);
        model.addAttribute("categories", categories);
        model.addAttribute("items", items);
        model.addAttribute("error", error);
        model.addAttribute("success", success);
        return "manager_menu";
    }

    // ---- CATEGORY ACTIONS ----

    @PostMapping("/manager/restaurant/{id}/category/add")
    public String addCategory(@PathVariable("id") int restaurantId,
                              @RequestParam String categoryName,
                              HttpSession session,
                              RedirectAttributes ra) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        if (categoryName == null || categoryName.isBlank()) {
            ra.addAttribute("error", "Category name cannot be empty.");
            return "redirect:/manager/restaurant/" + restaurantId + "/menu";
        }
        try {
            menuAdminDao.insertCategory(restaurantId, categoryName);
            ra.addAttribute("success", "Category added.");
        } catch (DataIntegrityViolationException e) {
            ra.addAttribute("error", "Category '" + categoryName + "' already exists.");
        }
        return "redirect:/manager/restaurant/" + restaurantId + "/menu";
    }

    @PostMapping("/manager/restaurant/{id}/category/{catId}/delete")
    public String deleteCategory(@PathVariable("id") int restaurantId,
                                 @PathVariable("catId") int categoryId,
                                 HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        try {
            menuAdminDao.deleteCategory(categoryId, restaurantId);
            ra.addAttribute("success", "Category deleted.");
        } catch (DataIntegrityViolationException e) {
            ra.addAttribute("error", "Cannot delete: move or delete its items first.");
        }
        return "redirect:/manager/restaurant/" + restaurantId + "/menu";
    }

    // ---- ITEM ACTIONS ----

    /** Shows the Add Item form. */
    @GetMapping("/manager/restaurant/{id}/item/new")
    public String newItemForm(@PathVariable("id") int restaurantId,
                              HttpSession session, Model model) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurantDao.findById(restaurantId));
        model.addAttribute("categories", menuAdminDao.findCategoriesByRestaurant(restaurantId));
        model.addAttribute("item", new MenuItem());
        model.addAttribute("editMode", false);
        return "manager_item_form";
    }

    @PostMapping("/manager/restaurant/{id}/item/new")
    public String addItem(@PathVariable("id") int restaurantId,
                          @RequestParam int categoryId,
                          @RequestParam String itemName,
                          @RequestParam String description,
                          @RequestParam BigDecimal price,
                          @RequestParam(defaultValue = "") String imageUrl,
                          @RequestParam(defaultValue = "false") boolean available,
                          HttpSession session, Model model) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            model.addAttribute("error", "Price must be greater than 0.");
            model.addAttribute("user", user);
            model.addAttribute("restaurant", restaurantDao.findById(restaurantId));
            model.addAttribute("categories", menuAdminDao.findCategoriesByRestaurant(restaurantId));
            model.addAttribute("item", new MenuItem());
            model.addAttribute("editMode", false);
            return "manager_item_form";
        }

        menuAdminDao.insertItem(restaurantId, categoryId, itemName, description,
                                price, imageUrl, available);
        return "redirect:/manager/restaurant/" + restaurantId + "/menu?success=Item+added.";
    }

    /** Shows the Edit Item form. */
    @GetMapping("/manager/restaurant/{id}/item/{itemId}/edit")
    public String editItemForm(@PathVariable("id") int restaurantId,
                               @PathVariable("itemId") int menuItemId,
                               HttpSession session, Model model) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        MenuItem item = menuAdminDao.findItemById(menuItemId, restaurantId);
        if (item == null) return "redirect:/manager/restaurant/" + restaurantId + "/menu";

        model.addAttribute("user", user);
        model.addAttribute("restaurant", restaurantDao.findById(restaurantId));
        model.addAttribute("categories", menuAdminDao.findCategoriesByRestaurant(restaurantId));
        model.addAttribute("item", item);
        model.addAttribute("editMode", true);
        return "manager_item_form";
    }

    @PostMapping("/manager/restaurant/{id}/item/{itemId}/edit")
    public String updateItem(@PathVariable("id") int restaurantId,
                             @PathVariable("itemId") int menuItemId,
                             @RequestParam int categoryId,
                             @RequestParam String itemName,
                             @RequestParam String description,
                             @RequestParam BigDecimal price,
                             @RequestParam(defaultValue = "") String imageUrl,
                             @RequestParam(defaultValue = "false") boolean available,
                             HttpSession session) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";

        menuAdminDao.updateItem(menuItemId, restaurantId, categoryId,
                                itemName, description, price, imageUrl, available);
        return "redirect:/manager/restaurant/" + restaurantId + "/menu?success=Item+updated.";
    }

    @PostMapping("/manager/restaurant/{id}/item/{itemId}/toggle")
    public String toggleItem(@PathVariable("id") int restaurantId,
                             @PathVariable("itemId") int menuItemId,
                             HttpSession session) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        menuAdminDao.toggleAvailability(menuItemId, restaurantId);
        return "redirect:/manager/restaurant/" + restaurantId + "/menu";
    }

    @PostMapping("/manager/restaurant/{id}/item/{itemId}/delete")
    public String deleteItem(@PathVariable("id") int restaurantId,
                             @PathVariable("itemId") int menuItemId,
                             HttpSession session, RedirectAttributes ra) {
        User user = currentUser(session);
        if (!canManage(user, restaurantId)) return "redirect:/manager/home";
        try {
            menuAdminDao.deleteItem(menuItemId, restaurantId);
            ra.addAttribute("success", "Item deleted.");
        } catch (DataIntegrityViolationException e) {
            ra.addAttribute("error",
                "Cannot delete: item appears in existing orders. Mark it as unavailable instead.");
        }
        return "redirect:/manager/restaurant/" + restaurantId + "/menu";
    }
}
