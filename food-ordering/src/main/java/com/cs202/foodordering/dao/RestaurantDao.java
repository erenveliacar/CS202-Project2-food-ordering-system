package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.MenuItem;
import com.cs202.foodordering.model.Restaurant;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class RestaurantDao {

    private final JdbcTemplate jdbc;

    public RestaurantDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Returns all restaurants in a given city, along with their rating count and average.
     * Uses LEFT JOIN so restaurants with no ratings still appear in the list (RatingCount=0).
     * Count and average are computed via COUNT/AVG; the "New" label decision is made in the model.
     */
    public List<Restaurant> findByCity(String city) {
        String sql =
            "SELECT r.RestaurantID, r.RestaurantName, r.CuisineType, r.City, r.AddressText, "
          + "       COUNT(rt.RatingID)            AS RatingCount, "
          + "       COALESCE(AVG(rt.RatingValue), 0) AS AvgRating "
          + "FROM Restaurant r "
          + "LEFT JOIN Rating rt ON r.RestaurantID = rt.RestaurantID "
          + "WHERE r.City = ? "
          + "GROUP BY r.RestaurantID, r.RestaurantName, r.CuisineType, r.City, r.AddressText "
          + "ORDER BY AvgRating DESC, r.RestaurantName ASC";

        return jdbc.query(sql, (rs, rowNum) -> {
            Restaurant r = new Restaurant();
            r.setRestaurantId(rs.getInt("RestaurantID"));
            r.setRestaurantName(rs.getString("RestaurantName"));
            r.setCuisineType(rs.getString("CuisineType"));
            r.setCity(rs.getString("City"));
            r.setAddressText(rs.getString("AddressText"));
            r.setRatingCount(rs.getInt("RatingCount"));
            r.setAvgRating(rs.getDouble("AvgRating"));
            return r;
        }, city);
    }

    /**
     * Searches restaurants in a given city by a free-text term and ranks the results.
     *
     * Spec: a customer searches by keyword, only sees restaurants in their own city,
     * and results are ranked by keyword match and then average rating.
     *
     * Matching: the term is matched (case-insensitively, via MySQL's default collation)
     * against the restaurant's keywords, its name, and its cuisine type. A restaurant is
     * returned if ANY of these match.
     *
     * Ranking: KeywordMatches (how many of the restaurant's keywords contain the term)
     * is the primary sort key, then average rating, then name. This puts keyword hits
     * above name/cuisine-only hits, exactly as the spec requires.
     *
     * Rating stats are computed with the SAME single LEFT JOIN pattern as findByCity,
     * so there is no row fan-out from the keyword tables; the keyword counting/EXISTS
     * checks are done with correlated subqueries instead. "New" vs. average is decided
     * in the Restaurant model (fewer than 10 ratings -> "New").
     */
    public List<Restaurant> searchByCityAndKeyword(String city, String term) {
        String like = "%" + term + "%";

        String sql =
            "SELECT r.RestaurantID, r.RestaurantName, r.CuisineType, r.City, r.AddressText, "
          + "       COUNT(rt.RatingID)              AS RatingCount, "
          + "       COALESCE(AVG(rt.RatingValue), 0) AS AvgRating, "
          + "       (SELECT COUNT(*) FROM RestaurantKeyword rk "
          + "          JOIN Keyword k ON rk.KeywordID = k.KeywordID "
          + "         WHERE rk.RestaurantID = r.RestaurantID "
          + "           AND k.KeywordName LIKE ?) AS KeywordMatches "
          + "FROM Restaurant r "
          + "LEFT JOIN Rating rt ON r.RestaurantID = rt.RestaurantID "
          + "WHERE r.City = ? "
          + "  AND ( r.RestaurantName LIKE ? "
          + "        OR r.CuisineType LIKE ? "
          + "        OR EXISTS (SELECT 1 FROM RestaurantKeyword rk2 "
          + "                     JOIN Keyword k2 ON rk2.KeywordID = k2.KeywordID "
          + "                    WHERE rk2.RestaurantID = r.RestaurantID "
          + "                      AND k2.KeywordName LIKE ?) ) "
          + "GROUP BY r.RestaurantID, r.RestaurantName, r.CuisineType, r.City, r.AddressText "
          + "ORDER BY KeywordMatches DESC, AvgRating DESC, r.RestaurantName ASC";

        return jdbc.query(sql, (rs, rowNum) -> {
            Restaurant r = new Restaurant();
            r.setRestaurantId(rs.getInt("RestaurantID"));
            r.setRestaurantName(rs.getString("RestaurantName"));
            r.setCuisineType(rs.getString("CuisineType"));
            r.setCity(rs.getString("City"));
            r.setAddressText(rs.getString("AddressText"));
            r.setRatingCount(rs.getInt("RatingCount"));
            r.setAvgRating(rs.getDouble("AvgRating"));
            return r;
        }, like, city, like, like, like);
    }

    /** Finds a single restaurant by ID (used to display the restaurant name in page headers). */
    public Restaurant findById(int restaurantId) {
        String sql = "SELECT RestaurantID, RestaurantName, CuisineType, City, AddressText "
                   + "FROM Restaurant WHERE RestaurantID = ?";
        List<Restaurant> list = jdbc.query(sql, (rs, rowNum) -> {
            Restaurant r = new Restaurant();
            r.setRestaurantId(rs.getInt("RestaurantID"));
            r.setRestaurantName(rs.getString("RestaurantName"));
            r.setCuisineType(rs.getString("CuisineType"));
            r.setCity(rs.getString("City"));
            r.setAddressText(rs.getString("AddressText"));
            return r;
        }, restaurantId);
        return list.isEmpty() ? null : list.get(0);
    }

    /**
     * Returns all menu items for a restaurant, joined with their category name.
     * Results are sorted by category name then item name so the UI can group by category.
     */
    public List<MenuItem> findMenuByRestaurant(int restaurantId) {
        String sql =
            "SELECT mi.MenuItemID, mi.RestaurantID, mc.CategoryName, mi.ItemName, "
          + "       mi.Description, mi.Price, mi.ImageURL, mi.IsAvailable "
          + "FROM MenuItem mi "
          + "JOIN MenuCategory mc ON mi.CategoryID = mc.CategoryID "
          + "WHERE mi.RestaurantID = ? "
          + "ORDER BY mc.CategoryName ASC, mi.ItemName ASC";

        return jdbc.query(sql, (rs, rowNum) -> {
            MenuItem m = new MenuItem();
            m.setMenuItemId(rs.getInt("MenuItemID"));
            m.setRestaurantId(rs.getInt("RestaurantID"));
            m.setCategoryName(rs.getString("CategoryName"));
            m.setItemName(rs.getString("ItemName"));
            m.setDescription(rs.getString("Description"));
            m.setPrice(rs.getBigDecimal("Price"));
            m.setImageUrl(rs.getString("ImageURL"));
            m.setAvailable(rs.getBoolean("IsAvailable"));
            return m;
        }, restaurantId);
    }

    /**
     * Returns only available items for the customer-facing menu.
     * Unavailable items (toggled off by manager) are hidden from customers.
     */
    public List<MenuItem> findAvailableMenuByRestaurant(int restaurantId) {
        String sql =
            "SELECT mi.MenuItemID, mi.RestaurantID, mc.CategoryName, mi.ItemName, "
          + "mi.Description, mi.Price, mi.ImageURL, mi.IsAvailable "
          + "FROM MenuItem mi "
          + "JOIN MenuCategory mc ON mi.CategoryID = mc.CategoryID "
          + "WHERE mi.RestaurantID = ? AND mi.IsAvailable = TRUE "
          + "ORDER BY mc.CategoryName ASC, mi.ItemName ASC";

        return jdbc.query(sql, (rs, rowNum) -> {
            MenuItem m = new MenuItem();
            m.setMenuItemId(rs.getInt("MenuItemID"));
            m.setRestaurantId(rs.getInt("RestaurantID"));
            m.setCategoryName(rs.getString("CategoryName"));
            m.setItemName(rs.getString("ItemName"));
            m.setDescription(rs.getString("Description"));
            m.setPrice(rs.getBigDecimal("Price"));
            m.setImageUrl(rs.getString("ImageURL"));
            m.setAvailable(rs.getBoolean("IsAvailable"));
            return m;
        }, restaurantId);
    }
}
