# Online Food Ordering System — CS202 Database Systems Project 2

A full-stack web application for online food ordering, built with **Spring Boot**, **JdbcTemplate**, **Thymeleaf**, and **MySQL**. Developed as a CS202 Database Systems term project 2 (Spring 2026).

The system serves two user roles — **Customers** who browse restaurants, build carts, apply coupons, place orders, and leave ratings; and **Restaurant Managers** who manage their restaurant profiles, menus, coupons, and incoming orders with a monthly sales analytics dashboard.

---

## Features

### Customer

- **Registration & Login** — sign up with username, password, city, address, and an optional phone number. All related rows (Users, UserAddress, LivesAt, UserPhoneNumber, HasPhoneNumber) are inserted atomically inside a single `@Transactional` block.
- **City-Based Restaurant Listing** — customers see only the restaurants located in their city.
- **Keyword Search & Ranking** — search by keyword, restaurant name, or cuisine type. Results are ranked by keyword match count first, then by average rating.
- **Menu Browsing** — items are grouped by category. Only items marked as *Available* by the manager are shown.
- **Shopping Cart** — add items, adjust quantities, clear cart. Switching restaurants automatically clears the previous cart.
- **Coupon Application** — enter a coupon code on the cart page. The system validates the code against the correct restaurant, date window, and usage status, then calculates and displays the discount (percentage or fixed amount, capped at the subtotal).
- **Order Placement** — creates the order, all order items, and marks the coupon as used in a single `@Transactional` operation. Orders start with status `Sent`.
- **Order Tracking** — view all past and current orders with their live status (Sent → Accepted).
- **Rating & Review** — after a manager accepts an order, the customer has a 24-hour window to submit a 1–5 star rating with an optional comment.

### Restaurant Manager

- **Restaurant Profile Management** — create new restaurants or edit existing ones (name, cuisine type, city, address). Add or remove searchable keywords.
- **Menu Category Management** — add and delete categories. Deletion is blocked if the category still contains items (enforced by a foreign key with `ON DELETE RESTRICT`).
- **Menu Item Management** — add, edit, toggle availability, and delete menu items. Each item has a name, description, price, image URL, category, and availability flag. Deletion is blocked if the item appears in any existing order.
- **Coupon Management** — create new coupon codes (percentage or fixed amount, with validity dates) and delete existing ones.
- **Order Management** — view incoming orders per restaurant, inspect order contents, and accept orders (sets status to `Accepted` and records the timestamp).
- **Ratings Dashboard** — view all customer ratings and comments for a restaurant, with average score and total count. Restaurants with fewer than 10 ratings are labeled as "New."
- **Monthly Sales Statistics** — seven analytics queries covering the last 30 days:
  1. Total revenue and order count
  2. Revenue breakdown per menu item
  3. Customer who placed the most orders
  4. Highest-value single order (including its item details)
  5. Most frequently ordered menu item
  6. Top revenue-generating menu category
  7. Total discount amount applied through coupons

### General

- **Error Handling** — a custom `GlobalErrorController` replaces the default Whitelabel Error Page and displays proper HTTP status codes (404, 500, etc.).
- **Session-Based Authentication** — login state is managed through HTTP sessions; every controller action verifies the user's role and ownership before proceeding.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.5.0 |
| Database Access | Spring JdbcTemplate — **all SQL is written manually** (no ORM, no JPA, no Hibernate, no auto-generated queries) |
| Frontend | Thymeleaf server-side templates, vanilla CSS |
| Database | MySQL 8.0+ |
| Build Tool | Maven |

---

## Prerequisites

- **Java JDK 17** or later — verify with `java -version`
- **Maven 3.6+** — verify with `mvn -version` (or use the Maven wrapper if provided by your IDE)
- **MySQL 8.0+** — running and accessible on `localhost:3306`

---

## Setup & Run

### 1. Create the Database

Open MySQL Workbench (or any MySQL client) and execute the following files **in order**:

```
1. DDL.sql   — drops and recreates the food_ordering_system database with all tables
2. DML.sql   — inserts sample data (users, restaurants, menu items, coupons, orders, ratings)
```

> **Tip:** If your connection is already using `food_ordering_system`, run `USE mysql;` first to avoid a lock conflict when DDL drops the database.

### 2. Configure the Database Password

Open `src/main/resources/application.properties` and replace the placeholder:

```properties
spring.datasource.password=write_your_own_mysql_pwd
```

If your MySQL username is not `root`, update `spring.datasource.username` as well.

### 3. Run the Application

From the project root directory:

```bash
mvn spring-boot:run
```

Then open your browser at **http://localhost:8080**.

---

## Sample Credentials

### Customers

| Username | Password | City |
|---|---|---|
| `zeynep_customer` | `pass123` | Istanbul |
| `berke_customer` | `pass123` | Istanbul |
| `cagla_customer` | `pass123` | Izmir |
| `cenk_customer` | `pass123` | Ankara |
| `atakan_customer` | `pass123` | Istanbul |

### Managers

| Username | Password | Restaurants |
|---|---|---|
| `kayra_manager` | `pass123` | Mammamia (Istanbul), Sushico (Istanbul) |
| `eren_manager` | `pass123` | Burger King (Istanbul) |
| `ozge_manager` | `pass123` | Vegan Sofra (Izmir), Kebapci Bekir (Ankara) |

### Sample Coupon Codes

| Code | Restaurant | Type | Value | Valid | Status | Demo-Ready? |
|---|---|---|---|---|---|---|
| `PASTA10` | Mammamia | Percentage | 10% | May–Jun 2026 | Used | No (already used in sample orders) |
| `BURGER50` | Burger King | Amount | 50 TL | May–Jun 2026 | Used | No (already used in sample orders) |
| `SUSHI15` | Sushico | Percentage | 15% | May–Jun 2026 | Used | No (already used in sample orders) |
| `VEGAN20` | Vegan Sofra | Percentage | 20% | May–Jun 2026 | Unused | Yes — for Izmir customers |
| `KEBAP30` | Kebapci Bekir | Amount | 30 TL | May–Jun 2026 | Unused | Yes — for Ankara customers |
| `WELCOME15` | Mammamia | Percentage | 15% | Jan–Dec 2026 | Unused | ✅ Demo with `zeynep_customer` |
| `BKWELCOME` | Burger King | Amount | 40 TL | Jan–Dec 2026 | Unused | ✅ Demo with `zeynep_customer` |
| `SUSHINEW` | Sushico | Percentage | 20% | Jan–Dec 2026 | Unused | ✅ Demo with `zeynep_customer` |

> **Demo tip:** Log in as `zeynep_customer` (Istanbul). Add items from Mammamia, Burger King, or Sushico, then enter `WELCOME15`, `BKWELCOME`, or `SUSHINEW` on the cart page to see the discount applied.

---

## Project Structure

```
food-ordering/
├── DDL.sql                          # Database schema
├── DML.sql                          # Sample data
├── pom.xml                          # Maven config (Spring Boot 3.5.0, Java 17)
└── src/main/
    ├── java/com/cs202/foodordering/
    │   ├── FoodOrderingApplication.java       # Spring Boot entry point
    │   │
    │   ├── model/                             # POJOs (data carriers)
    │   │   ├── User.java
    │   │   ├── Restaurant.java
    │   │   ├── MenuItem.java
    │   │   ├── MenuCategory.java
    │   │   ├── Cart.java & CartLine.java
    │   │   ├── Order.java
    │   │   ├── Rating.java
    │   │   ├── Coupon.java & CouponValidation.java
    │   │   └── SalesStats.java
    │   │
    │   ├── dao/                               # Data access (manual SQL via JdbcTemplate)
    │   │   ├── UserDao.java                   #   user login, register, address & phone
    │   │   ├── RestaurantDao.java             #   city listing, keyword search, menu queries
    │   │   ├── RestaurantAdminDao.java        #   restaurant CRUD, keyword management
    │   │   ├── MenuAdminDao.java              #   category & menu item CRUD
    │   │   ├── OrderDao.java                  #   order & order-item insertion
    │   │   ├── CouponDao.java                 #   coupon lookup, insert, delete, mark used
    │   │   ├── RatingDao.java                 #   rating insert, customer order queries
    │   │   ├── ManagerDao.java                #   manager order/rating queries, accept order
    │   │   └── StatsDao.java                  #   7 monthly sales statistics queries
    │   │
    │   ├── service/                           # Business logic
    │   │   ├── UserService.java               #   transactional user registration
    │   │   └── OrderService.java              #   transactional order placement & coupon validation
    │   │
    │   └── controller/                        # Request handlers
    │       ├── AuthController.java            #   login, logout, register
    │       ├── CustomerController.java        #   home (city restaurants), menu browse
    │       ├── CartController.java            #   cart ops, coupon apply/remove, place order
    │       ├── CustomerOrderController.java   #   order tracking, rating submission
    │       ├── ManagerController.java         #   order list/accept, ratings, stats
    │       ├── ManagerMenuController.java     #   category & item CRUD
    │       ├── ManagerCouponController.java   #   coupon CRUD
    │       ├── ManagerRestaurantController.java  # restaurant profile & keyword CRUD
    │       └── GlobalErrorController.java     #   custom error page
    │
    └── resources/
        ├── application.properties             # DB connection, server port, Thymeleaf config
        └── templates/                         # Thymeleaf HTML templates (18 pages)
            ├── login.html, register.html
            ├── customer_home.html, menu.html
            ├── cart.html, order_success.html, my_orders.html
            ├── rate.html
            ├── manager_home.html
            ├── manager_orders.html, manager_order_detail.html
            ├── manager_ratings.html, manager_stats.html
            ├── manager_menu.html, manager_item_form.html
            ├── manager_coupons.html
            ├── manager_restaurant_form.html
            └── error.html
```

---

## Database Schema

The database (`food_ordering_system`) contains 12 tables organized around users, restaurants, menus, orders, and ratings:

**Users & Addresses:** `Users` stores login credentials and role (Customer/Manager). Addresses and phone numbers are normalized into separate tables (`UserAddress`, `LivesAt`, `UserPhoneNumber`, `HasPhoneNumber`) to handle multi-valued attributes properly.

**Restaurants & Keywords:** Each `Restaurant` belongs to a manager and has a city, cuisine type, and address. Searchable keywords are stored in a many-to-many relationship through `Keyword` and `RestaurantKeyword`.

**Menus:** `MenuCategory` groups items per restaurant (unique category names per restaurant). `MenuItem` holds the food items with prices, descriptions, images, and an availability flag. A composite foreign key `(RestaurantID, CategoryID)` ensures items belong to a valid category of the same restaurant.

**Coupons:** Each `Coupon` is tied to a restaurant and can be either a percentage or a fixed-amount discount. Coupons are single-use (`UsageStatus: Unused → Used`) with a date validity window.

**Orders:** `Orders` tracks status transitions (Sent → Accepted) with timestamps. `OrderItem` links orders to menu items with quantities and the unit price at the time of ordering. A composite foreign key ensures all items in an order come from the same restaurant.

**Ratings:** One rating per order (`OrderID UNIQUE`), with a 1–5 star value and optional comment. The 24-hour window is enforced in application logic, not in the database.

---

## Architecture Notes

- **No ORM** — the project uses Spring's `JdbcTemplate` exclusively. Every SQL query is written by hand inside the DAO classes. There is no JPA, Hibernate, or any auto-generated SQL anywhere in the codebase.
- **Layered Separation** — Model (POJOs) → DAO (database) → Service (transactions & business rules) → Controller (HTTP + session) → Templates (UI). No layer skips another.
- **Transactional Integrity** — `UserService.registerCustomer` and `OrderService.placeOrder` use `@Transactional` to ensure multi-table inserts either all succeed or all roll back.
- **Ownership Guards** — every manager CRUD action verifies that the restaurant belongs to the logged-in manager via `ManagerDao.isManagerOf()` before proceeding.
- **Constraint-Aware Error Handling** — delete operations that may violate foreign keys (`ON DELETE RESTRICT`) are wrapped in try-catch blocks, returning user-friendly messages instead of stack traces.

---

## License

This project was developed for academic purposes as part of the CS202 Database Systems course.
