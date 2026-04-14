-- Pharmacy Management System Database Schema

CREATE DATABASE IF NOT EXISTS pharmacy_db;
USE pharmacy_db;

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('customer', 'admin') DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Remember me tokens table
CREATE TABLE IF NOT EXISTS remember_me_tokens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Medicines table
CREATE TABLE IF NOT EXISTS medicines (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    stock INT DEFAULT 0,
    category VARCHAR(50),
    image_url VARCHAR(255),
    requires_prescription BOOLEAN DEFAULT FALSE,
    manufacturer VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Cart items table
CREATE TABLE IF NOT EXISTS cart (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE,
    UNIQUE KEY unique_cart_item (user_id, medicine_id)
);

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('pending', 'confirmed', 'shipped', 'delivered', 'cancelled') DEFAULT 'pending',
    shipping_address TEXT NOT NULL,
    contact_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Order items table
CREATE TABLE IF NOT EXISTS order_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    medicine_id INT NOT NULL,
    medicine_name VARCHAR(100),
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (medicine_id) REFERENCES medicines(id)
);

-- Insert sample medicines
INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) VALUES
('Paracetamol 500mg', 'Pain reliever and fever reducer', 5.99, 500, 'Analgesics', 'https://via.placeholder.com/150?text=Paracetamol', FALSE, 'PharmaCare'),
('Ibuprofen 400mg', 'Anti-inflammatory pain killer', 8.49, 350, 'Analgesics', 'https://via.placeholder.com/150?text=Ibuprofen', FALSE, 'MediPharm'),
('Amoxicillin 250mg', 'Antibiotic for bacterial infections', 12.99, 200, 'Antibiotics', 'https://via.placeholder.com/150?text=Amoxicillin', TRUE, 'BioMed Labs'),
('Omeprazole 20mg', 'Proton pump inhibitor for acid reflux', 15.99, 400, 'Digestive Health', 'https://via.placeholder.com/150?text=Omeprazole', TRUE, 'GastroMed'),
('Cetirizine 10mg', 'Antihistamine for allergies', 7.99, 300, 'Allergy', 'https://via.placeholder.com/150?text=Cetirizine', FALSE, 'AllergyFree'),
('Metformin 500mg', 'Diabetes medication', 9.99, 250, 'Diabetes', 'https://via.placeholder.com/150?text=Metformin', TRUE, 'DiabeCare'),
('Atorvastatin 20mg', 'Cholesterol lowering statin', 18.99, 180, 'Cardiovascular', 'https://via.placeholder.com/150?text=Atorvastatin', TRUE, 'HeartHealth'),
('Vitamin D3 1000IU', 'Vitamin D supplement', 12.49, 600, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+D3', FALSE, 'VitaLife'),
('Vitamin C 500mg', 'Immune system support', 6.99, 800, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+C', FALSE, 'VitaLife'),
('Aspirin 75mg', 'Blood thinner and pain reliever', 4.99, 450, 'Cardiovascular', 'https://via.placeholder.com/150?text=Aspirin', FALSE, 'HeartHealth'),
('Azithromycin 500mg', 'Antibiotic for respiratory infections', 22.99, 150, 'Antibiotics', 'https://via.placeholder.com/150?text=Azithromycin', TRUE, 'BioMed Labs'),
('Loratadine 10mg', 'Non-drowsy allergy relief', 9.49, 380, 'Allergy', 'https://via.placeholder.com/150?text=Loratadine', FALSE, 'AllergyFree'),
('Ranitidine 150mg', 'Heartburn and acid reflux relief', 11.99, 320, 'Digestive Health', 'https://via.placeholder.com/150?text=Ranitidine', FALSE, 'GastroMed'),
('Multivitamin Complex', 'Daily multivitamin supplement', 15.99, 500, 'Vitamins', 'https://via.placeholder.com/150?text=Multivitamin', FALSE, 'VitaLife'),
('Calcium 500mg', 'Bone health supplement', 8.99, 420, 'Vitamins', 'https://via.placeholder.com/150?text=Calcium', FALSE, 'VitaLife');

-- Insert admin user (password: admin123)
INSERT INTO users (username, email, password, role) VALUES
('admin', 'admin@pharmacy.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsJ9V6p.1W2x4F8LHi', 'admin');

-- Insert sample customer (password: user123)
INSERT INTO users (username, email, password, role) VALUES
('customer', 'customer@example.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'customer');
