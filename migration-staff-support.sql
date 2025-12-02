-- ============================================
-- MIGRATION: Add Staff Dashboard Support
-- ============================================
-- Jalankan SQL ini di Aiven MySQL console!

-- 1. Tambah kolom outlet_code di table outlets
ALTER TABLE outlets ADD COLUMN outlet_code VARCHAR(20) UNIQUE AFTER id_outlet;

-- 2. Update outlet_code untuk outlets yang sudah ada
UPDATE outlets SET outlet_code = 'PZ-DNY01' WHERE nama = 'Pizza Hut Dinoyo';
UPDATE outlets SET outlet_code = 'PZ-SHT02' WHERE nama = 'Pizza Hut Soekarno Hatta';
UPDATE outlets SET outlet_code = 'PZ-VET03' WHERE nama = 'Pizza Hut Veteran';
UPDATE outlets SET outlet_code = 'PZ-DNG04' WHERE nama = 'Pizza Hut Dieng';
UPDATE outlets SET outlet_code = 'PZ-TLG05' WHERE nama = 'Pizza Hut Tlogomas';

-- 3. Tambah kolom outlet_id di table users (untuk staff)
ALTER TABLE users ADD COLUMN outlet_id BIGINT AFTER role;
ALTER TABLE users ADD CONSTRAINT fk_user_outlet FOREIGN KEY (outlet_id) REFERENCES outlets(id_outlet) ON DELETE SET NULL;

-- 4. Update outlet_id untuk staff yang sudah ada
UPDATE users SET outlet_id = 1 WHERE email = 'staff.dinoyo1@pizzadelivery.com';
UPDATE users SET outlet_id = 1 WHERE email = 'staff.dinoyo2@pizzadelivery.com';
UPDATE users SET outlet_id = 2 WHERE email = 'staff.suhat1@pizzadelivery.com';
UPDATE users SET outlet_id = 2 WHERE email = 'staff.suhat2@pizzadelivery.com';
UPDATE users SET outlet_id = 3 WHERE email = 'staff.veteran1@pizzadelivery.com';
UPDATE users SET outlet_id = 3 WHERE email = 'staff.veteran2@pizzadelivery.com';
UPDATE users SET outlet_id = 4 WHERE email = 'staff.dieng1@pizzadelivery.com';
UPDATE users SET outlet_id = 4 WHERE email = 'staff.dieng2@pizzadelivery.com';
UPDATE users SET outlet_id = 5 WHERE email = 'staff.tlogo1@pizzadelivery.com';
UPDATE users SET outlet_id = 5 WHERE email = 'staff.tlogo2@pizzadelivery.com';

-- 5. Tambah kolom menu_name di order_items (untuk laporan top selling)
ALTER TABLE order_items ADD COLUMN menu_name VARCHAR(100) AFTER pizza_id;

-- 6. Update menu_name dari pizzas (kalau order_items sudah ada data)
UPDATE order_items oi
JOIN pizzas p ON oi.pizza_id = p.id_menu
SET oi.menu_name = p.nama_menu
WHERE oi.menu_name IS NULL;

-- 7. Tambah index untuk performa query staff dashboard
CREATE INDEX idx_users_outlet ON users(outlet_id);
CREATE INDEX idx_order_status ON orders(status_pesanan);
CREATE INDEX idx_order_outlet ON orders(id_outlet);

-- 8. Create VIEW staff (virtual table untuk compatibility)
CREATE OR REPLACE VIEW staff AS
SELECT 
    u.id_akun as id,
    u.outlet_id,
    u.nama as full_name,
    SUBSTRING_INDEX(u.email, '@', 1) as username,
    u.password,
    u.created_at
FROM users u
WHERE u.role = 'STAFF' AND u.active = TRUE;

-- ============================================
-- VERIFICATION QUERIES (Run these to check)
-- ============================================
-- SELECT * FROM staff;
-- SELECT id_outlet, outlet_code, nama FROM outlets;
-- SELECT id_akun, nama, email, role, outlet_id FROM users WHERE role = 'STAFF';
