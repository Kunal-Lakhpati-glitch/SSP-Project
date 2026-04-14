package com.pharmacy.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String DRIVER = "org.h2.Driver";
    private static final String URL = "jdbc:h2:file:./pharmacy_db;AUTO_SERVER=TRUE;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";
    private static volatile boolean initialized = false;

    public static synchronized void initialize() {
        if (initialized) return;
        
        try {
            Class.forName(DRIVER);
            try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {
                
                stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "username VARCHAR(50) UNIQUE NOT NULL, " +
                    "email VARCHAR(100) UNIQUE NOT NULL, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(20) DEFAULT 'customer', " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

                stmt.execute("CREATE TABLE IF NOT EXISTS remember_me_tokens (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "user_id INT NOT NULL, " +
                    "token VARCHAR(255) UNIQUE NOT NULL, " +
                    "expiry_date TIMESTAMP NOT NULL, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

                stmt.execute("CREATE TABLE IF NOT EXISTS medicines (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "description VARCHAR(500), " +
                    "price DECIMAL(10,2) NOT NULL, " +
                    "stock INT DEFAULT 0, " +
                    "category VARCHAR(50), " +
                    "image_url VARCHAR(255), " +
                    "requires_prescription BOOLEAN DEFAULT FALSE, " +
                    "manufacturer VARCHAR(100), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

                stmt.execute("CREATE TABLE IF NOT EXISTS cart (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "user_id INT NOT NULL, " +
                    "medicine_id INT NOT NULL, " +
                    "quantity INT DEFAULT 1, " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                    "UNIQUE(user_id, medicine_id))");

                stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "user_id INT NOT NULL, " +
                    "total_amount DECIMAL(10,2) NOT NULL, " +
                    "status VARCHAR(20) DEFAULT 'pending', " +
                    "shipping_address VARCHAR(500) NOT NULL, " +
                    "contact_number VARCHAR(20), " +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

                stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT, " +
                    "order_id INT NOT NULL, " +
                    "medicine_id INT NOT NULL, " +
                    "medicine_name VARCHAR(100), " +
                    "quantity INT NOT NULL, " +
                    "price DECIMAL(10,2) NOT NULL)");

                stmt.execute("INSERT INTO users (username, email, password, role) SELECT 'admin', 'admin@pharmacy.com', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'admin' WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='admin')");
                stmt.execute("INSERT INTO users (username, email, password, role) SELECT 'customer', 'customer@example.com', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'customer' WHERE NOT EXISTS (SELECT 1 FROM users WHERE username='customer')");

                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Paracetamol 500mg', 'Pain reliever and fever reducer', 5.99, 500, 'Analgesics', 'https://via.placeholder.com/150?text=Paracetamol', FALSE, 'PharmaCare' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Paracetamol 500mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Ibuprofen 400mg', 'Anti-inflammatory pain killer', 8.49, 350, 'Analgesics', 'https://via.placeholder.com/150?text=Ibuprofen', FALSE, 'MediPharm' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Ibuprofen 400mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Amoxicillin 250mg', 'Antibiotic for bacterial infections', 12.99, 200, 'Antibiotics', 'https://via.placeholder.com/150?text=Amoxicillin', TRUE, 'BioMed Labs' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Amoxicillin 250mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Omeprazole 20mg', 'Proton pump inhibitor', 15.99, 400, 'Digestive Health', 'https://via.placeholder.com/150?text=Omeprazole', TRUE, 'GastroMed' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Omeprazole 20mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Cetirizine 10mg', 'Antihistamine for allergies', 7.99, 300, 'Allergy', 'https://via.placeholder.com/150?text=Cetirizine', FALSE, 'AllergyFree' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Cetirizine 10mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Vitamin D3 1000IU', 'Vitamin D supplement', 12.49, 600, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+D3', FALSE, 'VitaLife' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Vitamin D3 1000IU')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Vitamin C 500mg', 'Immune system support', 6.99, 800, 'Vitamins', 'https://via.placeholder.com/150?text=Vitamin+C', FALSE, 'VitaLife' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Vitamin C 500mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Multivitamin Complex', 'Daily multivitamin', 15.99, 500, 'Vitamins', 'https://via.placeholder.com/150?text=Multivitamin', FALSE, 'VitaLife' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Multivitamin Complex')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Metformin 500mg', 'Diabetes medication', 9.99, 250, 'Diabetes', 'https://via.placeholder.com/150?text=Metformin', TRUE, 'DiabeCare' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Metformin 500mg')");
                stmt.execute("INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) SELECT 'Atorvastatin 20mg', 'Cholesterol lowering statin', 18.99, 180, 'Cardiovascular', 'https://via.placeholder.com/150?text=Atorvastatin', TRUE, 'HeartHealth' WHERE NOT EXISTS (SELECT 1 FROM medicines WHERE name='Atorvastatin 20mg')");
                
                initialized = true;
                System.out.println("Database initialized successfully!");
            }
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!initialized) {
            initialize();
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
