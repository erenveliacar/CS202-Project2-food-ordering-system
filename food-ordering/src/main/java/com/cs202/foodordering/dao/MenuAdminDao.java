package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.MenuCategory;
import com.cs202.foodordering.model.MenuItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Manager-side CRUD for MenuCategory and MenuItem.
 * All SQL manually written. Delete operations may throw
 * DataIntegrityViolationException (caught in controller).
 */
@Repository
public class MenuAdminDao {

    private final JdbcTemplate jdbc;
    public MenuAdminDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    // ---- CATEGORIES ----

    public List<MenuCategory> findCategoriesByRestaurant(int restaurantId) {
        return jdbc.query(
            "SELECT CategoryID, RestaurantID, CategoryName FROM MenuCategory "
          + "WHERE RestaurantID = ? ORDER BY CategoryName",
            (rs, n) -> new MenuCategory(rs.getInt("CategoryID"),
                                        rs.getInt("RestaurantID"),
                                        rs.getString("CategoryName")),
            restaurantId);
    }

    /**
     * Inserts a new category. Throws DataIntegrityViolationException if
     * the name already exists for that restaurant (UNIQUE constraint).
     */
    public void insertCategory(int restaurantId, String name) {
        jdbc.update("INSERT INTO MenuCategory (RestaurantID, CategoryName) VALUES (?, ?)",
                restaurantId, name.trim());
    }

    /**
     * Deletes a category. Throws DataIntegrityViolationException if
     * menu items still belong to it (RESTRICT FK on MenuItem).
     */
    public void deleteCategory(int categoryId, int restaurantId) {
        jdbc.update("DELETE FROM MenuCategory WHERE CategoryID = ? AND RestaurantID = ?",
                categoryId, restaurantId);
    }

    // ---- MENU ITEMS ----

    /**
     * Returns all items for a restaurant including CategoryID (for edit form).
     */
    public List<MenuItem> findItemsByRestaurant(int restaurantId) {
        String sql =
            "SELECT mi.MenuItemID, mi.RestaurantID, mi.CategoryID, mc.CategoryName, "
          + "mi.ItemName, mi.Description, mi.Price, mi.ImageURL, mi.IsAvailable "
          + "FROM MenuItem mi "
          + "JOIN MenuCategory mc ON mi.CategoryID = mc.CategoryID "
          + "WHERE mi.RestaurantID = ? "
          + "ORDER BY mc.CategoryName, mi.ItemName";

        return jdbc.query(sql, (rs, n) -> {
            MenuItem m = new MenuItem();
            m.setMenuItemId(rs.getInt("MenuItemID"));
            m.setRestaurantId(rs.getInt("RestaurantID"));
            m.setCategoryId(rs.getInt("CategoryID"));
            m.setCategoryName(rs.getString("CategoryName"));
            m.setItemName(rs.getString("ItemName"));
            m.setDescription(rs.getString("Description"));
            m.setPrice(rs.getBigDecimal("Price"));
            m.setImageUrl(rs.getString("ImageURL"));
            m.setAvailable(rs.getBoolean("IsAvailable"));
            return m;
        }, restaurantId);
    }

    public MenuItem findItemById(int menuItemId, int restaurantId) {
        List<MenuItem> list = jdbc.query(
            "SELECT mi.MenuItemID, mi.RestaurantID, mi.CategoryID, mc.CategoryName, "
          + "mi.ItemName, mi.Description, mi.Price, mi.ImageURL, mi.IsAvailable "
          + "FROM MenuItem mi JOIN MenuCategory mc ON mi.CategoryID=mc.CategoryID "
          + "WHERE mi.MenuItemID=? AND mi.RestaurantID=?",
            (rs, n) -> {
                MenuItem m = new MenuItem();
                m.setMenuItemId(rs.getInt("MenuItemID"));
                m.setRestaurantId(rs.getInt("RestaurantID"));
                m.setCategoryId(rs.getInt("CategoryID"));
                m.setCategoryName(rs.getString("CategoryName"));
                m.setItemName(rs.getString("ItemName"));
                m.setDescription(rs.getString("Description"));
                m.setPrice(rs.getBigDecimal("Price"));
                m.setImageUrl(rs.getString("ImageURL"));
                m.setAvailable(rs.getBoolean("IsAvailable"));
                return m;
            }, menuItemId, restaurantId);
        return list.isEmpty() ? null : list.get(0);
    }

    public void insertItem(int restaurantId, int categoryId, String name,
                           String description, BigDecimal price, String imageUrl,
                           boolean available) {
        jdbc.update(
            "INSERT INTO MenuItem (RestaurantID, CategoryID, ItemName, Description, Price, ImageURL, IsAvailable) "
          + "VALUES (?, ?, ?, ?, ?, ?, ?)",
            restaurantId, categoryId, name.trim(), description,
            price, imageUrl != null ? imageUrl.trim() : "", available);
    }

    public void updateItem(int menuItemId, int restaurantId, int categoryId, String name,
                           String description, BigDecimal price, String imageUrl,
                           boolean available) {
        jdbc.update(
            "UPDATE MenuItem SET CategoryID=?, ItemName=?, Description=?, "
          + "Price=?, ImageURL=?, IsAvailable=? "
          + "WHERE MenuItemID=? AND RestaurantID=?",
            categoryId, name.trim(), description, price,
            imageUrl != null ? imageUrl.trim() : "",
            available, menuItemId, restaurantId);
    }

    /**
     * Hard-deletes an item. Throws DataIntegrityViolationException if the
     * item is referenced in any OrderItem row (RESTRICT FK).
     * Controller catches this and suggests marking as unavailable instead.
     */
    public void deleteItem(int menuItemId, int restaurantId) {
        jdbc.update("DELETE FROM MenuItem WHERE MenuItemID=? AND RestaurantID=?",
                menuItemId, restaurantId);
    }

    /** Flips IsAvailable between TRUE and FALSE. */
    public void toggleAvailability(int menuItemId, int restaurantId) {
        jdbc.update("UPDATE MenuItem SET IsAvailable = NOT IsAvailable "
                  + "WHERE MenuItemID=? AND RestaurantID=?",
                menuItemId, restaurantId);
    }
}
