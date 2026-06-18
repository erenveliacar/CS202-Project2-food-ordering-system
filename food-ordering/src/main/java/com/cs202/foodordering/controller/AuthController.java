package com.cs202.foodordering.controller;

import com.cs202.foodordering.dao.UserDao;
import com.cs202.foodordering.model.User;
import com.cs202.foodordering.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Handles authentication: login, logout, and new customer registration.
 *
 * Login stores the User object in the HTTP session; all other controllers
 * check this session attribute to identify the current user and their role.
 * Registration creates a Customer account with an address and optional phone
 * number, all within a single transaction (see UserService).
 */
@Controller
public class AuthController {

    private final UserDao userDao;
    private final UserService userService;

    public AuthController(UserDao userDao, UserService userService) {
        this.userDao = userDao;
        this.userService = userService;
    }

    @GetMapping("/")
    public String index() { return "redirect:/login"; }

    @GetMapping("/login")
    public String loginForm() { return "login"; }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session, Model model) {
        User user = userDao.findByUsernameAndPassword(username, password);
        if (user == null) {
            model.addAttribute("error", "Invalid username or password.");
            return "login";
        }
        session.setAttribute("user", user);
        return "Customer".equals(user.getUserType())
                ? "redirect:/customer/home"
                : "redirect:/manager/home";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    /** Shows the customer registration form. */
    @GetMapping("/register")
    public String registerForm() { return "register"; }

    /**
     * Processes registration: inserts Users → UserAddress → LivesAt
     * → (optionally) UserPhoneNumber → HasPhoneNumber atomically.
     * On success, redirects to login. On duplicate username, shows error.
     */
    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String city,
                             @RequestParam(defaultValue = "N/A") String addressText,
                             @RequestParam(required = false) String phoneNumber,
                             Model model) {
        boolean success = userService.registerCustomer(username, password, addressText, city, phoneNumber);
        if (!success) {
            model.addAttribute("error", "Username '" + username + "' is already taken.");
            return "register";
        }
        model.addAttribute("success", "Account created! Please log in.");
        return "login";
    }
}
