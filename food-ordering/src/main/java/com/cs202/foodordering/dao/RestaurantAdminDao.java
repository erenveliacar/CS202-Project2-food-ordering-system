package com.cs202.foodordering.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/**
 * Manager-side CRUD for Restaurant profiles and keyword associations.
 * All SQL manually written.
 */
@Repository
public class RestaurantAdminDao {

    private final JdbcTemplate jdbc;
    public RestaurantAdminDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Creates a new restaurant and returns the generated RestaurantID. */
    public int insertRestaurant(int managerId, String name, String cuisine,
                                String city, String address) {
        String sql = "INSERT INTO Restaurant (ManagerID, RestaurantName, CuisineType, City, AddressText) "
                   + "VALUES (?, ?, ?, ?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, managerId);
            ps.setString(2, name.trim());
            ps.setString(3, cuisine.trim());
            ps.setString(4, city.trim());
            ps.setString(5, address.trim());
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    /** Updates an existing restaurant's profile fields. */
    public void updateRestaurant(int restaurantId, String name, String cuisine,
                                 String city, String address) {
        jdbc.update(
            "UPDATE Restaurant SET RestaurantName=?, CuisineType=?, City=?, AddressText=? "
          + "WHERE RestaurantID=?",
            name.trim(), cuisine.trim(), city.trim(), address.trim(), restaurantId);
    }

    /** Returns keywords currently linked to this restaurant. */
    public List<Map<String, Object>> findKeywordsByRestaurant(int restaurantId) {
        return jdbc.queryForList(
            "SELECT k.KeywordID, k.KeywordName "
          + "FROM RestaurantKeyword rk JOIN Keyword k ON rk.KeywordID=k.KeywordID "
          + "WHERE rk.RestaurantID=? ORDER BY k.KeywordName",
            restaurantId);
    }

    /**
     * Adds a keyword to a restaurant.
     * Finds or creates the keyword, then links it if not already linked.
     * Returns true if newly linked, false if already present.
     */
    public boolean addKeyword(int restaurantId, String keywordName) {
        String name = keywordName.trim().toLowerCase();
        if (name.isEmpty()) return false;

        // Find existing keyword
        List<Integer> ids = jdbc.query(
            "SELECT KeywordID FROM Keyword WHERE LOWER(KeywordName)=?",
            (rs, n) -> rs.getInt("KeywordID"), name);

        int keywordId;
        if (ids.isEmpty()) {
            // Create new keyword
            KeyHolder kh = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO Keyword (KeywordName) VALUES (?)",
                    Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, name);
                return ps;
            }, kh);
            keywordId = kh.getKey().intValue();
        } else {
            keywordId = ids.get(0);
        }

        // Check if already linked
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM RestaurantKeyword WHERE RestaurantID=? AND KeywordID=?",
            Integer.class, restaurantId, keywordId);
        if (count != null && count > 0) return false;

        jdbc.update("INSERT INTO RestaurantKeyword (RestaurantID, KeywordID) VALUES (?,?)",
                restaurantId, keywordId);
        return true;
    }

    /** Removes a keyword link from a restaurant. */
    public void removeKeyword(int restaurantId, int keywordId) {
        jdbc.update("DELETE FROM RestaurantKeyword WHERE RestaurantID=? AND KeywordID=?",
                restaurantId, keywordId);
    }
}
