-- Disable foreign key checks untuk drop tables dengan dependencies
SET FOREIGN_KEY_CHECKS = 0;

-- Drop ALL tables termasuk yang mungkin ada dari schema lama
DROP TABLE IF EXISTS order_item_addons;
DROP TABLE IF EXISTS order_item_toppings;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS toppings;
DROP TABLE IF EXISTS crusts;
DROP TABLE IF EXISTS sizes;
DROP TABLE IF EXISTS pizzas;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS outlets;

-- Re-enable foreign key checks
SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- TABLE: users (User, Staff, Driver dalam 1 table)
-- ============================================
CREATE TABLE users (
    id_akun BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    no_hp VARCHAR(20) UNIQUE,
    role ENUM('USER', 'STAFF', 'DRIVER') NOT NULL DEFAULT 'USER',
    profile_image VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    reset_token VARCHAR(255),
    reset_token_expiry DATETIME,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: outlets
-- ============================================
CREATE TABLE outlets (
    id_outlet BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama VARCHAR(255) NOT NULL,
    address VARCHAR(500) NOT NULL,
    latitude DOUBLE NOT NULL,
    longitude DOUBLE NOT NULL,
    phone VARCHAR(20),
    operating_hours VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_active (active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: pizzas
-- ============================================
CREATE TABLE pizzas (
    id_menu BIGINT AUTO_INCREMENT PRIMARY KEY,
    nama_menu VARCHAR(255) NOT NULL,
    deskripsi TEXT,
    harga DOUBLE NOT NULL,
    gambar VARCHAR(500),
    kategori VARCHAR(50),
    stok INT NOT NULL DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'tersedia',
    rating DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_kategori (kategori),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: sizes
-- ============================================
CREATE TABLE sizes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    price_multiplier DOUBLE NOT NULL,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: crusts
-- ============================================
CREATE TABLE crusts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    additional_price DOUBLE NOT NULL,
    description VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: toppings
-- ============================================
CREATE TABLE toppings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    price DOUBLE NOT NULL,
    description VARCHAR(255),
    available BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: orders
-- ============================================
CREATE TABLE orders (
    id_pesanan BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_number VARCHAR(50) NOT NULL UNIQUE,
    id_akun BIGINT NOT NULL,
    id_outlet BIGINT NOT NULL,
    alamat_kirim TEXT NOT NULL,
    status_pesanan ENUM('PENDING', 'DIPROSES', 'SIAP_DIANTAR', 'DIKIRIM', 'DALAM_PERJALANAN', 'SELESAI', 'COMPLETED', 'DIBATALKAN') NOT NULL DEFAULT 'PENDING',
    metode_bayar ENUM('CASH', 'CREDIT_CARD', 'DEBIT_CARD', 'E_WALLET', 'BANK_TRANSFER'),
    total_harga DOUBLE NOT NULL,
    catatan TEXT,
    catatan_driver TEXT,
    id_driver BIGINT,
    tanggal_pesan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    waktu_selesai TIMESTAMP NULL,
    opsi_ulasan BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (id_akun) REFERENCES users(id_akun) ON DELETE CASCADE,
    FOREIGN KEY (id_outlet) REFERENCES outlets(id_outlet) ON DELETE RESTRICT,
    FOREIGN KEY (id_driver) REFERENCES users(id_akun) ON DELETE SET NULL,
    INDEX idx_user (id_akun),
    INDEX idx_outlet (id_outlet),
    INDEX idx_status (status_pesanan),
    INDEX idx_driver (id_driver),
    INDEX idx_tanggal (tanggal_pesan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: order_items
-- ============================================
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    pizza_id BIGINT NOT NULL,
    size_id BIGINT NOT NULL,
    crust_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price_per_item DOUBLE NOT NULL,
    subtotal DOUBLE NOT NULL,
    special_instructions TEXT,
    FOREIGN KEY (order_id) REFERENCES orders(id_pesanan) ON DELETE CASCADE,
    FOREIGN KEY (pizza_id) REFERENCES pizzas(id_menu) ON DELETE RESTRICT,
    FOREIGN KEY (size_id) REFERENCES sizes(id) ON DELETE RESTRICT,
    FOREIGN KEY (crust_id) REFERENCES crusts(id) ON DELETE RESTRICT,
    INDEX idx_order (order_id),
    INDEX idx_pizza (pizza_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: order_item_toppings (Many-to-Many)
-- ============================================
CREATE TABLE order_item_toppings (
    order_item_id BIGINT NOT NULL,
    topping_id BIGINT NOT NULL,
    PRIMARY KEY (order_item_id, topping_id),
    FOREIGN KEY (order_item_id) REFERENCES order_items(id) ON DELETE CASCADE,
    FOREIGN KEY (topping_id) REFERENCES toppings(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- TABLE: reviews
-- ============================================
CREATE TABLE reviews (
    id_ulasan BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_pesanan BIGINT NOT NULL,
    id_akun BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    komentar TEXT,
    tanggal_ulasan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pesanan) REFERENCES orders(id_pesanan) ON DELETE CASCADE,
    FOREIGN KEY (id_akun) REFERENCES users(id_akun) ON DELETE CASCADE,
    INDEX idx_order (id_pesanan),
    INDEX idx_user (id_akun),
    INDEX idx_rating (rating)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INSERT SAMPLE DATA
-- ============================================

-- Sample Users (password: "password123" - BCrypt hashed)
INSERT INTO users (nama, email, password, no_hp, role, active) VALUES
('Admin User', 'admin@pizzadelivery.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '081234567890', 'USER', TRUE),
('Customer John', 'john@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '081234567893', 'USER', TRUE),
-- Staff untuk setiap outlet (password: 123456 - BCrypt: $2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e)
('Budi Santoso', 'staff.dinoyo1@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234001', 'STAFF', TRUE),
('Siti Aminah', 'staff.dinoyo2@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234002', 'STAFF', TRUE),
('Rina Marlina', 'staff.suhat1@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234003', 'STAFF', TRUE),
('Doni Tata', 'staff.suhat2@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234004', 'STAFF', TRUE),
('Eko Patrio', 'staff.veteran1@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234005', 'STAFF', TRUE),
('Maya Esti', 'staff.veteran2@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234006', 'STAFF', TRUE),
('Fajar Sadboy', 'staff.dieng1@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234007', 'STAFF', TRUE),
('Gita Gutawa', 'staff.dieng2@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234008', 'STAFF', TRUE),
('Heri Poter', 'staff.tlogo1@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234009', 'STAFF', TRUE),
('Indah Permata', 'staff.tlogo2@pizzadelivery.com', '$2a$10$Wfke3k7YrNUtrT4bHf8JC.RXBo1pJ3mW/qGN7wL3zQq7l6PZN7W6e', '081234010', 'STAFF', TRUE),
-- Driver
('Driver Budi', 'driver@pizzadelivery.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '081234567892', 'DRIVER', TRUE);

-- Sample Outlets
INSERT INTO outlets (nama, address, latitude, longitude, phone, operating_hours, active) VALUES
('Pizza Hut Dinoyo', 'Jl. MT. Haryono No. 165, Dinoyo, Malang', -7.956567, 112.617829, '0341-12345678', '10:00 - 22:00', TRUE),
('Pizza Hut Soekarno Hatta', 'Jl. Soekarno Hatta No. 1A, Malang', -7.966620, 112.632632, '0341-23456789', '10:00 - 22:00', TRUE),
('Pizza Hut Veteran', 'Jl. Veteran No. 23, Malang', -7.952479, 112.614647, '0341-34567890', '10:00 - 22:00', TRUE),
('Pizza Hut Dieng', 'Jl. Raya Dieng No. 50, Malang', -7.938889, 112.616667, '0341-45678901', '10:00 - 22:00', TRUE),
('Pizza Hut Tlogomas', 'Jl. Tlogomas No. 45, Malang', -7.930000, 112.600000, '0341-56789012', '10:00 - 22:00', TRUE);

-- Sample Sizes
INSERT INTO sizes (name, price_multiplier, description) VALUES
('Small', 1.0, 'Personal size, 6 inches'),
('Medium', 1.5, 'Good for 2 people, 9 inches'),
('Large', 2.0, 'Good for 3-4 people, 12 inches'),
('Extra Large', 2.5, 'Party size, 15 inches');

-- Sample Crusts
INSERT INTO crusts (name, additional_price, description) VALUES
('Thin Crust', 0, 'Crispy thin crust'),
('Regular', 5000, 'Classic hand-tossed'),
('Thick Crust', 10000, 'Deep dish style'),
('Stuffed Crust', 15000, 'Crust stuffed with cheese'),
('Cheese Burst', 20000, 'Crust filled with cheese sauce');

-- Sample Toppings
INSERT INTO toppings (name, price, description, available) VALUES
('Extra Cheese', 10000, 'Double mozzarella cheese', TRUE),
('Pepperoni', 15000, 'Spicy Italian pepperoni', TRUE),
('Mushroom', 8000, 'Fresh button mushrooms', TRUE),
('Black Olives', 8000, 'Sliced black olives', TRUE),
('Green Peppers', 7000, 'Fresh green bell peppers', TRUE),
('Onions', 5000, 'Fresh sliced onions', TRUE),
('Italian Sausage', 15000, 'Seasoned Italian sausage', TRUE),
('Bacon', 15000, 'Crispy bacon strips', TRUE),
('Pineapple', 10000, 'Sweet pineapple chunks', TRUE),
('Jalapeños', 8000, 'Spicy jalapeño peppers', TRUE);

-- Sample Pizzas
INSERT INTO pizzas (nama_menu, deskripsi, harga, kategori, gambar, status) VALUES
('Margherita', 'Classic pizza with tomato sauce, mozzarella, and fresh basil', 65000, 'Classic', 'https://example.com/margherita.jpg', 'tersedia'),
('Pepperoni', 'Traditional pepperoni with extra cheese', 75000, 'Classic', 'https://example.com/pepperoni.jpg', 'tersedia'),
('Hawaiian', 'Ham and pineapple with mozzarella cheese', 70000, 'Classic', 'https://example.com/hawaiian.jpg', 'tersedia'),
('Meat Lovers', 'Loaded with pepperoni, sausage, bacon, and ham', 95000, 'Specialty', 'https://example.com/meat-lovers.jpg', 'tersedia'),
('Veggie Supreme', 'Loaded with fresh vegetables', 80000, 'Vegetarian', 'https://example.com/veggie.jpg', 'tersedia'),
('BBQ Chicken', 'BBQ sauce, chicken, onions, and cilantro', 85000, 'Specialty', 'https://example.com/bbq-chicken.jpg', 'tersedia'),
('Four Cheese', 'Mozzarella, parmesan, gorgonzola, and ricotta', 90000, 'Specialty', 'https://example.com/four-cheese.jpg', 'tersedia'),
('Seafood Deluxe', 'Shrimp, squid, and mussels with garlic sauce', 100000, 'Specialty', 'https://example.com/seafood.jpg', 'tersedia');
