package com.cs202.foodordering.service;

import com.cs202.foodordering.dao.UserDao;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User registration business logic.
 * @Transactional ensures all inserts (Users, UserAddress, LivesAt,
 * and optionally UserPhoneNumber + HasPhoneNumber) succeed or roll back together.
 */
@Service
public class UserService {

    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Registers a new customer.
     * Steps: INSERT Users → INSERT UserAddress → INSERT LivesAt
     *        → (if phone provided) INSERT UserPhoneNumber → INSERT HasPhoneNumber.
     * Returns false if the username is already taken.
     */
    @Transactional
    public boolean registerCustomer(String username, String password,
                                    String addressText, String city,
                                    String phoneNumber) {
        if (userDao.existsByUsername(username)) return false;
        int userId = userDao.insertUser(username, password, "Customer");
        int addressId = userDao.insertAddress(addressText, city);
        userDao.insertLivesAt(userId, addressId);

        if (phoneNumber != null && !phoneNumber.isBlank()) {
            int phoneId = userDao.insertPhoneNumber(phoneNumber.trim());
            userDao.insertHasPhoneNumber(userId, phoneId);
        }
        return true;
    }
}
