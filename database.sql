-- Garage Management System Database Schema
-- For 2 modules: Customer Search & Warehouse Import Parts

-- Drop tables if exist
DROP TABLE IF EXISTS import_item;
DROP TABLE IF EXISTS import_payment;
DROP TABLE IF EXISTS import_transaction;
DROP TABLE IF EXISTS supplier;
DROP TABLE IF EXISTS part;
DROP TABLE IF EXISTS service;
DROP TABLE IF EXISTS warehouse_staff;

-- Service table (for customer search)
CREATE TABLE service (
    service_id VARCHAR(50) PRIMARY KEY,
    service_name VARCHAR(200) NOT NULL,
    description TEXT,
    price FLOAT NOT NULL,
    duration INT COMMENT 'Duration in minutes'
);

-- Part table (for customer search and warehouse import)
CREATE TABLE part (
    part_id VARCHAR(50) PRIMARY KEY,
    part_name VARCHAR(200) NOT NULL,
    description TEXT,
    unit_price FLOAT NOT NULL,
    current_stock INT DEFAULT 0
);

-- Supplier table (for warehouse import)
CREATE TABLE supplier (
    supplier_id VARCHAR(50) PRIMARY KEY,
    supplier_name VARCHAR(200) NOT NULL,
    address VARCHAR(255),
    phone VARCHAR(20),
    email VARCHAR(100)
);

-- Warehouse Staff table
CREATE TABLE warehouse_staff (
    staff_id VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    warehouse_location VARCHAR(100),
    shift_schedule VARCHAR(50)
);

-- Import Transaction table (import invoice)
CREATE TABLE import_transaction (
    transaction_id VARCHAR(50) PRIMARY KEY,
    supplier_id VARCHAR(50) NOT NULL,
    warehouse_staff_id VARCHAR(50) NOT NULL,
    import_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    total_amount FLOAT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id),
    FOREIGN KEY (warehouse_staff_id) REFERENCES warehouse_staff(staff_id)
);

-- Import Item table (import invoice detail)
CREATE TABLE import_item (
    item_id VARCHAR(50) PRIMARY KEY,
    transaction_id VARCHAR(50) NOT NULL,
    part_id VARCHAR(50) NOT NULL,
    quantity INT NOT NULL,
    unit_price FLOAT NOT NULL,
    total_amount FLOAT NOT NULL,
    FOREIGN KEY (transaction_id) REFERENCES import_transaction(transaction_id) ON DELETE CASCADE,
    FOREIGN KEY (part_id) REFERENCES part(part_id)
);

-- Import Payment table
CREATE TABLE import_payment (
    payment_id VARCHAR(50) PRIMARY KEY,
    transaction_id VARCHAR(50) NOT NULL,
    payment_amount FLOAT NOT NULL,
    payment_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (transaction_id) REFERENCES import_transaction(transaction_id)
);

-- Insert sample data for testing

-- Sample Services
INSERT INTO service (service_id, service_name, description, price, duration) VALUES
('SV001', 'Oil Change', 'Complete oil change service with filter replacement', 500000, 30),
('SV002', 'Brake Inspection', 'Full brake system inspection and adjustment', 300000, 45),
('SV003', 'Tire Rotation', 'Rotate all four tires and balance', 200000, 30),
('SV004', 'Engine Diagnostic', 'Computer diagnostic scan for engine issues', 800000, 60),
('SV005', 'Car Wash', 'Full exterior and interior cleaning', 150000, 45),
('SV006', 'Battery Check', 'Battery health check and replacement if needed', 100000, 20),
('SV007', 'Air Conditioning Service', 'AC system check and gas refill', 600000, 60);

-- Sample Parts
INSERT INTO part (part_id, part_name, description, unit_price, current_stock) VALUES
('PT001', 'Engine Oil 5W-30', 'Synthetic engine oil 5W-30, 4 liters', 450000, 50),
('PT002', 'Oil Filter', 'Standard oil filter for sedan cars', 80000, 100),
('PT003', 'Brake Pad Set', 'Front brake pad set, ceramic', 850000, 30),
('PT004', 'Air Filter', 'Engine air filter', 120000, 60),
('PT005', 'Spark Plug', 'Iridium spark plug', 150000, 80),
('PT006', 'Battery 12V', '12V car battery, 60Ah', 1500000, 20),
('PT007', 'Wiper Blade', 'Front windshield wiper blade', 200000, 40),
('PT008', 'Brake Fluid', 'DOT 4 brake fluid, 1 liter', 180000, 45),
('PT009', 'Coolant', 'Engine coolant, 5 liters', 250000, 35),
('PT010', 'Transmission Oil', 'Automatic transmission fluid', 350000, 25);

-- Sample Suppliers
INSERT INTO supplier (supplier_id, supplier_name, address, phone, email) VALUES
('SUP001', 'Auto Parts Vietnam', '789 Tran Hung Dao, Ha Noi', '0901234567', 'contact@autoparts.vn'),
('SUP002', 'Global Motor Supplies', '321 Vo Van Tan, TP HCM', '0909876543', 'info@globalmotorsupplies.com'),
('SUP003', 'Premium Parts Co.', '555 Hai Ba Trung, Da Nang', '0912345678', 'sales@premiumparts.vn');

-- Sample Warehouse Staff
INSERT INTO warehouse_staff (staff_id, full_name, warehouse_location, shift_schedule) VALUES
('WH001', 'Nguyen Van A', 'Warehouse 1 - Ha Noi', 'Morning Shift'),
('WH002', 'Tran Thi B', 'Warehouse 2 - TP HCM', 'Afternoon Shift');

-- Sample Import Transaction
INSERT INTO import_transaction (transaction_id, supplier_id, warehouse_staff_id, import_date, total_amount, status) VALUES
('IMP001', 'SUP001', 'WH001', '2025-01-15 10:30:00', 5000000, 'PAID');

-- Sample Import Items
INSERT INTO import_item (item_id, transaction_id, part_id, quantity, unit_price, total_amount) VALUES
('ITEM001', 'IMP001', 'PT001', 20, 450000, 9000000),
('ITEM002', 'IMP001', 'PT002', 50, 80000, 4000000),
('ITEM003', 'IMP001', 'PT003', 10, 850000, 8500000);

-- Sample Import Payment
INSERT INTO import_payment (payment_id, transaction_id, payment_amount, payment_date) VALUES
('PAY001', 'IMP001', 5000000, '2025-01-15 14:00:00');


CREATE TABLE supplier_part (
    supplier_id VARCHAR(50) NOT NULL,
    part_id VARCHAR(50) NOT NULL,
    supplier_price FLOAT COMMENT 'Price from this supplier (can differ from standard price)',
    is_available BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (supplier_id, part_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id) ON DELETE CASCADE,
    FOREIGN KEY (part_id) REFERENCES part(part_id) ON DELETE CASCADE
);

-- Sample Supplier-Part relationships
-- SUP001 (Auto Parts Vietnam) supplies multiple parts
INSERT INTO supplier_part (supplier_id, part_id, supplier_price, is_available) VALUES
('SUP001', 'PT001', 450000, TRUE),
('SUP001', 'PT002', 80000, TRUE),
('SUP001', 'PT003', 850000, TRUE),
('SUP001', 'PT004', 120000, TRUE),
('SUP001', 'PT005', 150000, TRUE);

-- SUP002 (Global Motor Supplies) supplies different parts
INSERT INTO supplier_part (supplier_id, part_id, supplier_price, is_available) VALUES
('SUP002', 'PT003', 820000, TRUE),
('SUP002', 'PT006', 1500000, TRUE),
('SUP002', 'PT007', 200000, TRUE),
('SUP002', 'PT008', 180000, TRUE),
('SUP002', 'PT009', 250000, TRUE);

-- SUP003 (Premium Parts Co.) supplies premium parts
INSERT INTO supplier_part (supplier_id, part_id, supplier_price, is_available) VALUES
('SUP003', 'PT005', 160000, TRUE),
('SUP003', 'PT006', 1550000, TRUE),
('SUP003', 'PT009', 270000, TRUE),
('SUP003', 'PT010', 350000, TRUE);



-- Update script to add supplier_part table
-- This will NOT delete existing data

-- Create supplier_part table if not exists
CREATE TABLE IF NOT EXISTS supplier_part (
    supplier_id VARCHAR(50) NOT NULL,
    part_id VARCHAR(50) NOT NULL,
    supplier_price FLOAT COMMENT 'Price from this supplier (can differ from standard price)',
    is_available BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (supplier_id, part_id),
    FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id) ON DELETE CASCADE,
    FOREIGN KEY (part_id) REFERENCES part(part_id) ON DELETE CASCADE
);

-- Insert sample data (ignore if already exists)
INSERT IGNORE INTO supplier_part (supplier_id, part_id, supplier_price, is_available) VALUES
-- SUP001 (Auto Parts Vietnam) supplies multiple parts
('SUP001', 'PT001', 450000, TRUE),
('SUP001', 'PT002', 80000, TRUE),
('SUP001', 'PT003', 850000, TRUE),
('SUP001', 'PT004', 120000, TRUE),
('SUP001', 'PT005', 150000, TRUE),

-- SUP002 (Global Motor Supplies) supplies different parts
('SUP002', 'PT003', 820000, TRUE),
('SUP002', 'PT006', 1500000, TRUE),
('SUP002', 'PT007', 200000, TRUE),
('SUP002', 'PT008', 180000, TRUE),
('SUP002', 'PT009', 250000, TRUE),

-- SUP003 (Premium Parts Co.) supplies premium parts
('SUP003', 'PT005', 160000, TRUE),
('SUP003', 'PT006', 1550000, TRUE),
('SUP003', 'PT009', 270000, TRUE),
('SUP003', 'PT010', 350000, TRUE);

USE garage_management;
  ALTER TABLE import_transaction
  MODIFY COLUMN supplier_id VARCHAR(50) NULL;
select * from supplier_part

