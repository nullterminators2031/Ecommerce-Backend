-- Seed Data for E-commerce Application
USE ecommerce_db;

-- 1. Seed Users (Password: 123456, pre-hashed using BCrypt)
-- Hash: $2a$10$wN1G2X9vj4oE5S1tW3Jt5eU3nC0rR4tG5a8G7S9F2J4a8T4H5M3kC
INSERT INTO users (id, name, email, password, phone)
VALUES (1, 'John Doe', 'test@test.com', '$2a$10$wN1G2X9vj4oE5S1tW3Jt5eU3nC0rR4tG5a8G7S9F2J4a8T4H5M3kC', '+15551234567')
ON DUPLICATE KEY UPDATE email=email;

-- 2. Seed Products
INSERT INTO products (id, name, description, image_url, price, stock_quantity)
VALUES 
(1, 'Premium Wireless Headphones', 'Experience rich, immersive audio with active noise-cancelling technology and 40-hour battery life.', 'http://localhost:8080/images/headphones.png', 199.99, 50),
(2, 'Minimalist Smart Watch', 'Track your fitness metrics, receive notifications, and enjoy a sleek 1.4-inch AMOLED display with a 7-day battery life.', 'http://localhost:8080/images/watch.png', 149.50, 120),
(3, 'Genuine Leather Wallet', 'Handcrafted from premium full-grain leather, featuring RFID-blocking lining, 8 card slots, and a slim profile.', 'http://localhost:8080/images/wallet.png', 45.00, 200),
(4, 'Performance Running Shoes', 'Engineered with responsive cushioning and a breathable knit upper to support your daily run with comfort and speed.', 'http://localhost:8080/images/shoes.png', 120.00, 75),
(5, 'Ergonomic Desk Chair', 'Designed for premium lumbar support, with adjustable armrests, height, and recline, featuring breathable mesh back.', 'http://localhost:8080/images/chair.png', 249.99, 30)
ON DUPLICATE KEY UPDATE name=name;

-- 3. Seed Cart for User 1
INSERT INTO cart (id, user_id)
VALUES (1, 1)
ON DUPLICATE KEY UPDATE user_id=user_id;

-- 4. Seed Cart Items
INSERT INTO cart_items (id, cart_id, product_id, quantity)
VALUES 
(1, 1, 1, 1),
(2, 1, 3, 2)
ON DUPLICATE KEY UPDATE quantity=quantity;
