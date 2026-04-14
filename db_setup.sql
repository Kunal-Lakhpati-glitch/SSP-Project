CREATE DATABASE IF NOT EXISTS pharmacy_db;
USE pharmacy_db;

CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('customer', 'admin') DEFAULT 'customer',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS remember_me_tokens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    token VARCHAR(255) UNIQUE NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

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

CREATE TABLE IF NOT EXISTS cart (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    medicine_id INT NOT NULL,
    quantity INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_cart_item (user_id, medicine_id)
);

CREATE TABLE IF NOT EXISTS orders (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    status ENUM('pending', 'confirmed', 'shipped', 'delivered', 'cancelled') DEFAULT 'pending',
    shipping_address TEXT NOT NULL,
    contact_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS order_items (
    id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    medicine_id INT NOT NULL,
    medicine_name VARCHAR(100),
    quantity INT NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

INSERT IGNORE INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) VALUES
('Paracetamol 500mg', 'Pain reliever and fever reducer', 5.99, 500, 'Analgesics', 'https://via.placeholder.com/150?text=Paracetamol', FALSE, 'PharmaCare'),
('Ibuprofen 400mg', 'Anti-inflammatory pain killer', 8.49, 350, 'Analgesics', 'https://via.placeholder.com/150?text=Ibuprofen', FALSE, 'MediPharm'),
('Amoxicillin 250mg', 'Antibiotic for bacterial infections', 12.99, 200, 'Antibiotics', 'https://via.placeholder.com/150?text=Amoxicillin', TRUE, 'BioMed Labs'),
('Omeprazole 20mg', 'Proton pump inhibitor for acid reflux', 15.99, 400, 'Digestive Health', 'https://via.placeholder.com/150?text=Omeprazole', TRUE, 'GastroMed'),
('Cetirizine 10mg', 'Antihistamine for allergies', 7.99, 300, 'Allergy', 'https://via.placeholder.com/150?text=Cetirizine', FALSE, 'AllergyFree'),
('Vitamin D3 1000IU', 'Vitamin D supplement', 12.49, 600, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+D3', FALSE, 'VitaLife'),
('Vitamin C 500mg', 'Immune system support', 6.99, 800, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+C', FALSE, 'VitaLife'),
('Multivitamin Complex', 'Daily multivitamin supplement', 15.99, 500, 'Vitamins', 'https://via.placeholder.com/150?text=Multivitamin', FALSE, 'VitaLife');

INSERT IGNORE INTO users (username, email, password, role) VALUES
('admin', 'admin@pharmacy.com', '/n3.rsJ9V6p.1W2x4F8LHi', 'admin'),
('customer', 'customer@example.com', '.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'customer');
