USE food_ordering_system;

-- =====================================
-- USERS: 3 MANAGERS + 5 CUSTOMERS
-- =====================================
INSERT INTO Users (Username, Password, UserType) VALUES
('kayra_manager', 'pass123', 'Manager'),
('eren_manager', 'pass123', 'Manager'),
('ozge_manager', 'pass123', 'Manager'),
('zeynep_customer', 'pass123', 'Customer'),
('berke_customer', 'pass123', 'Customer'),
('cagla_customer', 'pass123', 'Customer'),
('cenk_customer', 'pass123', 'Customer'),
('atakan_customer', 'pass123', 'Customer');

INSERT INTO UserPhoneNumber (PhoneNumber) VALUES
('05551234567'),
('05332221100'),
('05447894512'),
('05079998811'),
('05331112233'),
('05050001112'),
('05325548877'),
('05313912414');

INSERT INTO HasPhoneNumber (UserID, PhoneID) VALUES
(1,1), (2,2), (3,3), (4,4), (5,5), (6,6), (7,7), (8,8);

INSERT INTO UserAddress (AddressText, City) VALUES
('Catalca Mah. No:5', 'Istanbul'),
('Bornova Mah. No:12', 'Izmir'),
('Cankaya Mah. No:8', 'Ankara'),
('Nisantepe Mah. No:21', 'Istanbul'),
('Kadikoy Mah. No:14', 'Istanbul'),
('Alsancak Mah. No:9', 'Izmir'),
('Cankaya Mah. No:33', 'Ankara'),
('Atasehir Mah. No:17', 'Istanbul');

INSERT INTO LivesAt (UserID, AddressID) VALUES
(1,1), (2,2), (3,3), (4,4), (5,5), (6,6), (7,7), (8,8);

-- =====================================
-- 5 RESTAURANTS
-- =====================================
INSERT INTO Restaurant (ManagerID, RestaurantName, CuisineType, City, AddressText) VALUES
(1, 'Mammamia', 'Italian', 'Istanbul', 'Kartal Mah. No:5'),
(2, 'Burger King', 'American', 'Istanbul', 'Atasehir Bulv. No:12'),
(1, 'Sushico', 'Japanese', 'Istanbul', 'Kadikoy Cad. No:7'),
(3, 'Vegan Sofra', 'Vegan', 'Izmir', 'Kibris Sok. No:3'),
(3, 'Kebapci Bekir', 'Turkish', 'Ankara', 'Sanayi Mah. No:8');

INSERT INTO Keyword (KeywordName) VALUES
('pasta'),
('burger'),
('sushi'),
('vegan'),
('kebab'),
('healthy'),
('dessert'),
('fast');

INSERT INTO RestaurantKeyword (RestaurantID, KeywordID) VALUES
(1,1), (1,7),
(2,2), (2,8),
(3,3), (3,6),
(4,4), (4,6),
(5,5), (5,8);

-- =====================================
-- MENU CATEGORIES: AT LEAST 5
-- =====================================
INSERT INTO MenuCategory (RestaurantID, CategoryName) VALUES
(1, 'Main Dishes'),
(1, 'Desserts'),
(1, 'Drinks'),
(2, 'Burgers'),
(2, 'Sides'),
(2, 'Drinks'),
(3, 'Rolls'),
(3, 'Bowls'),
(3, 'Drinks'),
(4, 'Vegan Mains'),
(4, 'Salads'),
(4, 'Drinks'),
(5, 'Kebabs'),
(5, 'Traditional Dishes'),
(5, 'Drinks');

-- =====================================
-- 15 MENU ITEMS
-- CategoryID values follow insertion order above.
-- =====================================
INSERT INTO MenuItem (RestaurantID, CategoryID, ItemName, Description, Price, ImageURL) VALUES
(1, 1, 'Spaghetti Bolognese', 'Pasta with tomato sauce and minced meat', 145.00, 'https://images.unsplash.com/photo-1622973536968-3ead9e780960?q=80&w=400&auto=format&fit=crop'),
(1, 1, 'Four Cheese Pasta', 'Pasta with four cheese sauce', 155.00, 'https://images.unsplash.com/photo-1612152328178-4a6c83d96429?q=80&w=400&auto=format&fit=crop'),
(1, 2, 'Tiramisu', 'Classic Italian dessert', 90.00, 'https://plus.unsplash.com/premium_photo-1695028378225-97fbe39df62a?q=80&w=400&auto=format&fit=crop'),
(2, 4, 'Mega Burger', 'Beef burger with cheddar and special sauce', 180.00, 'https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?q=80&w=400&auto=format&fit=crop'),
(2, 4, 'Chicken Burger', 'Crispy chicken burger', 150.00, 'https://images.unsplash.com/photo-1700937244987-92488ab2ada5?q=80&w=400&auto=format&fit=crop'),
(2, 5, 'French Fries', 'Crispy potato fries', 65.00, 'https://images.unsplash.com/photo-1598679253544-2c97992403ea?q=80&w=400&auto=format&fit=crop'),
(3, 7, 'Salmon Roll', 'Sushi roll with fresh salmon', 190.00, 'https://plus.unsplash.com/premium_photo-1668146927669-f2edf6e86f6f?q=80&w=400&auto=format&fit=crop'),
(3, 7, 'Tuna Roll', 'Sushi roll with tuna', 185.00, 'https://plus.unsplash.com/premium_photo-1723485605996-2f0e04e82575?q=80&w=400&auto=format&fit=crop'),
(3, 8, 'Teriyaki Bowl', 'Rice bowl with teriyaki chicken', 170.00, 'https://images.unsplash.com/photo-1619371000980-ec90e765eb32?q=80&w=400&auto=format&fit=crop'),
(4, 10, 'Tofu Bowl', 'Tofu with vegetables and rice', 135.00, 'https://images.unsplash.com/photo-1623509636544-4cfcb1195b40?q=80&w=400&auto=format&fit=crop'),
(4, 10, 'Vegan Wrap', 'Wrap with hummus and vegetables', 120.00, 'https://images.unsplash.com/photo-1632660346941-023cc64e1252?q=80&w=400&auto=format&fit=crop'),
(4, 11, 'Avocado Salad', 'Fresh salad with avocado', 110.00, 'https://images.unsplash.com/photo-1546554137-f86b9593a222?q=80&w=400&auto=format&fit=crop'),
(5, 13, 'Adana Durum', 'Spicy minced meat wrap', 140.00, 'https://plus.unsplash.com/premium_photo-1664478294917-c11274b9ce79?q=80&w=400&auto=format&fit=crop'),
(5, 13, 'Chicken Shish', 'Grilled chicken skewers', 160.00, 'https://images.unsplash.com/photo-1705359573325-f2006d5e459f?q=80&w=400&auto=format&fit=crop'),
(5, 14, 'Lahmacun', 'Thin Turkish flatbread with minced meat', 80.00, 'https://images.unsplash.com/photo-1777891257696-29f0d175f236?q=80&w=400&auto=format&fit=crop');

-- =====================================
-- 5 COUPONS
-- =====================================
INSERT INTO Coupon (RestaurantID, CouponCode, DiscountType, DiscountValue, StartDate, EndDate, UsageStatus) VALUES
(1, 'PASTA10', 'Percentage', 10.00, '2026-05-01', '2026-06-30', 'Used'),
(2, 'BURGER50', 'Amount', 50.00, '2026-05-01', '2026-06-30', 'Used'),
(3, 'SUSHI15', 'Percentage', 15.00, '2026-05-01', '2026-06-30', 'Used'),
(4, 'VEGAN20', 'Percentage', 20.00, '2026-05-01', '2026-06-30', 'Unused'),
(5, 'KEBAP30', 'Amount', 30.00, '2026-05-01', '2026-06-30', 'Unused');

-- Extra UNUSED coupons for the Istanbul restaurants (1,2,3) so the default
-- Istanbul customer (zeynep_customer) can demo coupon application out of the box.
-- Wide 2026 validity window so they remain valid whenever the demo is run.
INSERT INTO Coupon (RestaurantID, CouponCode, DiscountType, DiscountValue, StartDate, EndDate, UsageStatus) VALUES
(1, 'WELCOME15', 'Percentage', 15.00, '2026-01-01', '2026-12-31', 'Unused'),
(2, 'BKWELCOME', 'Amount',     40.00, '2026-01-01', '2026-12-31', 'Unused'),
(3, 'SUSHINEW',  'Percentage', 20.00, '2026-01-01', '2026-12-31', 'Unused');

-- =====================================
-- 10 ORDERS
-- Status values: Preparing, Sent, Accepted
-- =====================================
INSERT INTO Orders (CustomerID, RestaurantID, CouponID, Status, CreatedAt, SentAt, AcceptedAt, TotalAmount, DiscountAmount) VALUES
(4, 1, 1, 'Accepted', '2026-05-02 12:00:00', '2026-05-02 12:05:00', '2026-05-02 12:15:00', 342.00, 38.00),
(5, 1, NULL, 'Accepted', '2026-05-03 13:10:00', '2026-05-03 13:15:00', '2026-05-03 13:25:00', 145.00, 0.00),
(6, 2, 2, 'Accepted', '2026-05-04 18:30:00', '2026-05-04 18:33:00', '2026-05-04 18:40:00', 195.00, 50.00),
(7, 2, NULL, 'Accepted', '2026-05-05 19:00:00', '2026-05-05 19:03:00', '2026-05-05 19:12:00', 215.00, 0.00),
(8, 3, 3, 'Accepted', '2026-05-06 20:00:00', '2026-05-06 20:05:00', '2026-05-06 20:15:00', 323.00, 57.00),
(4, 3, NULL, 'Accepted', '2026-05-07 21:20:00', '2026-05-07 21:25:00', '2026-05-07 21:40:00', 185.00, 0.00),
(6, 4, NULL, 'Accepted', '2026-05-08 12:40:00', '2026-05-08 12:45:00', '2026-05-08 13:00:00', 245.00, 0.00),
(8, 4, NULL, 'Accepted', '2026-05-09 14:10:00', '2026-05-09 14:12:00', '2026-05-09 14:25:00', 135.00, 0.00),
(7, 5, NULL, 'Accepted', '2026-05-10 17:30:00', '2026-05-10 17:35:00', '2026-05-10 17:50:00', 300.00, 0.00),
(5, 5, NULL, 'Accepted', '2026-05-11 18:10:00', '2026-05-11 18:15:00', '2026-05-11 18:30:00', 220.00, 0.00);

-- =====================================
-- ORDER ITEMS
-- RestaurantID is repeated to enforce single-restaurant menu items by composite FK.
-- =====================================
INSERT INTO OrderItem (OrderID, RestaurantID, MenuItemID, Quantity, UnitPrice) VALUES
(1, 1, 1, 2, 145.00),
(1, 1, 3, 1, 90.00),
(2, 1, 1, 1, 145.00),
(3, 2, 4, 1, 180.00),
(3, 2, 6, 1, 65.00),
(4, 2, 5, 1, 150.00),
(4, 2, 6, 1, 65.00),
(5, 3, 7, 2, 190.00),
(6, 3, 8, 1, 185.00),
(7, 4, 10, 1, 135.00),
(7, 4, 12, 1, 110.00),
(8, 4, 10, 1, 135.00),
(9, 5, 13, 1, 140.00),
(9, 5, 14, 1, 160.00),
(10, 5, 15, 1, 80.00),
(10, 5, 13, 1, 140.00);

-- =====================================
-- 10 RATINGS
-- All ratings are linked to accepted orders.
-- =====================================
INSERT INTO Rating (OrderID, CustomerID, RestaurantID, RatingValue, Comment, RatingDate) VALUES
(1, 4, 1, 5, 'Very delicious pasta and quick service.', '2026-05-02 13:00:00'),
(2, 5, 1, 4, 'Good taste, portion could be larger.', '2026-05-03 14:00:00'),
(3, 6, 2, 5, 'Burger was hot and tasty.', '2026-05-04 19:00:00'),
(4, 7, 2, 4, 'Fries were crispy, burger was nice.', '2026-05-05 20:00:00'),
(5, 8, 3, 5, 'Fresh sushi and nice packaging.', '2026-05-06 21:00:00'),
(6, 4, 3, 3, 'Taste was fine but delivery was slow.', '2026-05-07 22:00:00'),
(7, 6, 4, 4, 'Healthy and filling meal.', '2026-05-08 14:00:00'),
(8, 8, 4, 5, 'Excellent vegan bowl.', '2026-05-09 15:00:00'),
(9, 7, 5, 4, 'Kebab was tasty.', '2026-05-10 18:30:00'),
(10, 5, 5, 5, 'Lahmacun was fresh and hot.', '2026-05-11 19:00:00');
