DROP DATABASE IF EXISTS food_ordering_system;
CREATE DATABASE food_ordering_system;
USE food_ordering_system;

-- =====================================
-- USERS, ADDRESSES, PHONE NUMBERS
-- =====================================
CREATE TABLE Users (
    UserID INT AUTO_INCREMENT PRIMARY KEY,
    Username VARCHAR(50) NOT NULL UNIQUE,
    Password VARCHAR(255) NOT NULL,
    UserType VARCHAR(20) NOT NULL,
    CHECK (UserType IN ('Customer', 'Manager'))
);

CREATE TABLE UserPhoneNumber (
    PhoneID INT AUTO_INCREMENT PRIMARY KEY,
    PhoneNumber VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE HasPhoneNumber (
    UserID INT NOT NULL,
    PhoneID INT NOT NULL,
    PRIMARY KEY (UserID, PhoneID),
    FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    FOREIGN KEY (PhoneID) REFERENCES UserPhoneNumber(PhoneID) ON DELETE CASCADE
);

CREATE TABLE UserAddress (
    AddressID INT AUTO_INCREMENT PRIMARY KEY,
    AddressText VARCHAR(255) NOT NULL,
    City VARCHAR(100) NOT NULL
);

CREATE TABLE LivesAt (
    UserID INT NOT NULL,
    AddressID INT NOT NULL,
    PRIMARY KEY (UserID, AddressID),
    FOREIGN KEY (UserID) REFERENCES Users(UserID) ON DELETE CASCADE,
    FOREIGN KEY (AddressID) REFERENCES UserAddress(AddressID) ON DELETE RESTRICT
);

-- =====================================
-- RESTAURANTS AND KEYWORDS
-- =====================================
CREATE TABLE Restaurant (
    RestaurantID INT AUTO_INCREMENT PRIMARY KEY,
    ManagerID INT NOT NULL,
    RestaurantName VARCHAR(100) NOT NULL,
    CuisineType VARCHAR(50) NOT NULL,
    City VARCHAR(100) NOT NULL,
    AddressText VARCHAR(255) NOT NULL,
    FOREIGN KEY (ManagerID) REFERENCES Users(UserID) ON DELETE CASCADE
);

CREATE TABLE Keyword (
    KeywordID INT AUTO_INCREMENT PRIMARY KEY,
    KeywordName VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE RestaurantKeyword (
    RestaurantID INT NOT NULL,
    KeywordID INT NOT NULL,
    PRIMARY KEY (RestaurantID, KeywordID),
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE,
    FOREIGN KEY (KeywordID) REFERENCES Keyword(KeywordID) ON DELETE CASCADE
);

-- =====================================
-- MENU CATEGORIES AND ITEMS
-- =====================================
CREATE TABLE MenuCategory (
    CategoryID INT AUTO_INCREMENT PRIMARY KEY,
    RestaurantID INT NOT NULL,
    CategoryName VARCHAR(50) NOT NULL,
    UNIQUE (RestaurantID, CategoryName),
    UNIQUE (RestaurantID, CategoryID),
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE
);

CREATE TABLE MenuItem (
    MenuItemID INT AUTO_INCREMENT PRIMARY KEY,
    RestaurantID INT NOT NULL,
    CategoryID INT NOT NULL,
    ItemName VARCHAR(100) NOT NULL,
    Description TEXT NOT NULL,         -- spec requires a description for each item
    Price DECIMAL(10,2) NOT NULL,
    ImageURL VARCHAR(255) NOT NULL,    -- spec requires an image for each item
    IsAvailable BOOLEAN NOT NULL DEFAULT TRUE,
    UNIQUE (RestaurantID, MenuItemID),
    CHECK (Price > 0),
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE,
    FOREIGN KEY (RestaurantID, CategoryID) REFERENCES MenuCategory(RestaurantID, CategoryID) ON DELETE RESTRICT
);

-- =====================================
-- COUPONS
-- =====================================
CREATE TABLE Coupon (
    CouponID INT AUTO_INCREMENT PRIMARY KEY,
    RestaurantID INT NOT NULL,
    CouponCode VARCHAR(30) NOT NULL UNIQUE,
    DiscountType VARCHAR(20) NOT NULL,
    DiscountValue DECIMAL(10,2) NOT NULL,
    StartDate DATE NOT NULL,
    EndDate DATE NOT NULL,
    UsageStatus VARCHAR(20) NOT NULL DEFAULT 'Unused',
    UNIQUE (RestaurantID, CouponID),
    CHECK (DiscountType IN ('Percentage', 'Amount')),
    CHECK (DiscountValue > 0),
    CHECK (UsageStatus IN ('Unused', 'Used')),
    CHECK (EndDate >= StartDate),
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE
);

-- =====================================
-- ORDERS AND ORDER ITEMS
-- =====================================
CREATE TABLE Orders (
    OrderID INT AUTO_INCREMENT PRIMARY KEY,
    CustomerID INT NOT NULL,
    RestaurantID INT NOT NULL,
    CouponID INT NULL,
    Status VARCHAR(20) NOT NULL,
    CreatedAt DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    SentAt DATETIME NULL,
    AcceptedAt DATETIME NULL,
    TotalAmount DECIMAL(10,2) NOT NULL DEFAULT 0,
    DiscountAmount DECIMAL(10,2) NOT NULL DEFAULT 0,
    UNIQUE (OrderID, RestaurantID),
    CHECK (Status IN ('Preparing', 'Sent', 'Accepted')),
    CHECK (TotalAmount >= 0),
    CHECK (DiscountAmount >= 0),
    FOREIGN KEY (CustomerID) REFERENCES Users(UserID) ON DELETE CASCADE,
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE,
    FOREIGN KEY (CouponID) REFERENCES Coupon(CouponID) ON DELETE SET NULL
);

CREATE TABLE OrderItem (
    OrderID INT NOT NULL,
    RestaurantID INT NOT NULL,
    MenuItemID INT NOT NULL,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (OrderID, MenuItemID),
    CHECK (Quantity > 0),
    CHECK (UnitPrice > 0),
    FOREIGN KEY (OrderID, RestaurantID) REFERENCES Orders(OrderID, RestaurantID) ON DELETE CASCADE,
    FOREIGN KEY (RestaurantID, MenuItemID) REFERENCES MenuItem(RestaurantID, MenuItemID) ON DELETE RESTRICT
);

-- =====================================
-- RATINGS
-- =====================================
CREATE TABLE Rating (
    RatingID INT AUTO_INCREMENT PRIMARY KEY,
    OrderID INT NOT NULL UNIQUE,
    CustomerID INT NOT NULL,
    RestaurantID INT NOT NULL,
    RatingValue INT NOT NULL,
    Comment TEXT,
    RatingDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (RatingValue BETWEEN 1 AND 5),
    FOREIGN KEY (OrderID, RestaurantID) REFERENCES Orders(OrderID, RestaurantID) ON DELETE CASCADE,
    FOREIGN KEY (CustomerID) REFERENCES Users(UserID) ON DELETE CASCADE,
    FOREIGN KEY (RestaurantID) REFERENCES Restaurant(RestaurantID) ON DELETE CASCADE
);

-- =====================================
-- USEFUL INDEXES FOR SEARCH AND REPORTS
-- =====================================
CREATE INDEX idx_restaurant_city ON Restaurant(City);
CREATE INDEX idx_restaurant_cuisine ON Restaurant(CuisineType);
CREATE INDEX idx_keyword_name ON Keyword(KeywordName);
CREATE INDEX idx_orders_customer ON Orders(CustomerID);
CREATE INDEX idx_orders_restaurant ON Orders(RestaurantID);
CREATE INDEX idx_orders_status ON Orders(Status);
CREATE INDEX idx_menuitem_restaurant ON MenuItem(RestaurantID);
CREATE INDEX idx_rating_restaurant ON Rating(RestaurantID);
