package com.cs202.foodordering.model;

/**
 * Represents a user from the Users table (data carrier / POJO).
 * The password is not stored here because there is no need to carry it to the UI.
 */
public class User {
    private int userId;
    private String username;
    private String userType; // 'Customer' or 'Manager'

    public User() {}

    public User(int userId, String username, String userType) {
        this.userId = userId;
        this.username = username;
        this.userType = userType;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getUserType() { return userType; }
    public void setUserType(String userType) { this.userType = userType; }
}
