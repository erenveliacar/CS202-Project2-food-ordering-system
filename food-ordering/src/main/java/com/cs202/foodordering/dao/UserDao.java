package com.cs202.foodordering.dao;

import com.cs202.foodordering.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * Database operations for Users, UserAddress, LivesAt,
 * UserPhoneNumber, and HasPhoneNumber tables.
 * All SQL is manually written — no ORM.
 */
@Repository
public class UserDao {

    private final JdbcTemplate jdbc;

    public UserDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    /** Login check. Returns the User if credentials match, null otherwise. */
    public User findByUsernameAndPassword(String username, String password) {
        String sql = "SELECT UserID, Username, UserType FROM Users "
                   + "WHERE Username = ? AND Password = ?";
        List<User> result = jdbc.query(sql,
                (rs, rowNum) -> new User(rs.getInt("UserID"),
                        rs.getString("Username"),
                        rs.getString("UserType")),
                username, password);
        return result.isEmpty() ? null : result.get(0);
    }

    /** Returns distinct cities for the given user via LivesAt + UserAddress. */
    public List<String> findCitiesByUser(int userId) {
        String sql = "SELECT DISTINCT ua.City "
                   + "FROM LivesAt la "
                   + "JOIN UserAddress ua ON la.AddressID = ua.AddressID "
                   + "WHERE la.UserID = ?";
        return jdbc.query(sql, (rs, rowNum) -> rs.getString("City"), userId);
    }

    /** Checks whether a username is already taken (for registration). */
    public boolean existsByUsername(String username) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM Users WHERE Username = ?",
                Integer.class, username);
        return count != null && count > 0;
    }

    /**
     * Inserts a new user and returns the generated UserID.
     * UserType is always 'Customer' for self-registration.
     */
    public int insertUser(String username, String password, String userType) {
        String sql = "INSERT INTO Users (Username, Password, UserType) VALUES (?, ?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, userType);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    /** Inserts a new address and returns the generated AddressID. */
    public int insertAddress(String addressText, String city) {
        String sql = "INSERT INTO UserAddress (AddressText, City) VALUES (?, ?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, addressText);
            ps.setString(2, city);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    /** Links a user to an address in LivesAt. */
    public void insertLivesAt(int userId, int addressId) {
        jdbc.update("INSERT INTO LivesAt (UserID, AddressID) VALUES (?, ?)",
                userId, addressId);
    }

    /** Inserts a phone number and returns the generated PhoneID. */
    public int insertPhoneNumber(String phoneNumber) {
        String sql = "INSERT INTO UserPhoneNumber (PhoneNumber) VALUES (?)";
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, phoneNumber);
            return ps;
        }, kh);
        return kh.getKey().intValue();
    }

    /** Links a user to a phone number in HasPhoneNumber. */
    public void insertHasPhoneNumber(int userId, int phoneId) {
        jdbc.update("INSERT INTO HasPhoneNumber (UserID, PhoneID) VALUES (?, ?)",
                userId, phoneId);
    }
}
