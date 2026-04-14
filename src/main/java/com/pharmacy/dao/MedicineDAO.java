package com.pharmacy.dao;

import com.pharmacy.model.Medicine;
import com.pharmacy.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineDAO {

    public List<Medicine> findAll() throws SQLException {
        String sql = "SELECT * FROM medicines ORDER BY name ASC";
        List<Medicine> medicines = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                medicines.add(extractMedicine(rs));
            }
        }
        return medicines;
    }

    public Medicine findById(int id) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return extractMedicine(rs);
                }
            }
        }
        return null;
    }

    public List<Medicine> findByCategory(String category) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE category = ? ORDER BY name ASC";
        List<Medicine> medicines = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, category);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    medicines.add(extractMedicine(rs));
                }
            }
        }
        return medicines;
    }

    public List<Medicine> search(String keyword) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE name LIKE ? OR description LIKE ? OR category LIKE ? ORDER BY name ASC";
        List<Medicine> medicines = new ArrayList<>();
        String searchTerm = "%" + keyword + "%";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    medicines.add(extractMedicine(rs));
                }
            }
        }
        return medicines;
    }

    public List<Medicine> findInStock() throws SQLException {
        String sql = "SELECT * FROM medicines WHERE stock > 0 ORDER BY name ASC";
        List<Medicine> medicines = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                medicines.add(extractMedicine(rs));
            }
        }
        return medicines;
    }

    public List<String> findAllCategories() throws SQLException {
        String sql = "SELECT DISTINCT category FROM medicines WHERE category IS NOT NULL ORDER BY category ASC";
        List<String> categories = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                categories.add(rs.getString("category"));
            }
        }
        return categories;
    }

    public boolean addMedicine(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines (name, description, price, stock, category, image_url, requires_prescription, manufacturer) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getDescription());
            stmt.setBigDecimal(3, medicine.getPrice());
            stmt.setInt(4, medicine.getStock());
            stmt.setString(5, medicine.getCategory());
            stmt.setString(6, medicine.getImageUrl());
            stmt.setBoolean(7, medicine.isRequiresPrescription());
            stmt.setString(8, medicine.getManufacturer());
            
            int affected = stmt.executeUpdate();
            
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        medicine.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        }
        return false;
    }

    public boolean updateMedicine(Medicine medicine) throws SQLException {
        String sql = "UPDATE medicines SET name = ?, description = ?, price = ?, stock = ?, category = ?, image_url = ?, requires_prescription = ?, manufacturer = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getDescription());
            stmt.setBigDecimal(3, medicine.getPrice());
            stmt.setInt(4, medicine.getStock());
            stmt.setString(5, medicine.getCategory());
            stmt.setString(6, medicine.getImageUrl());
            stmt.setBoolean(7, medicine.isRequiresPrescription());
            stmt.setString(8, medicine.getManufacturer());
            stmt.setInt(9, medicine.getId());
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStock(int medicineId, int newStock) throws SQLException {
        String sql = "UPDATE medicines SET stock = ? WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, newStock);
            stmt.setInt(2, medicineId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean reduceStock(int medicineId, int quantity) throws SQLException {
        String sql = "UPDATE medicines SET stock = stock - ? WHERE id = ? AND stock >= ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, medicineId);
            stmt.setInt(3, quantity);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean deleteMedicine(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, medicineId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Medicine extractMedicine(ResultSet rs) throws SQLException {
        Medicine medicine = new Medicine();
        medicine.setId(rs.getInt("id"));
        medicine.setName(rs.getString("name"));
        medicine.setDescription(rs.getString("description"));
        medicine.setPrice(rs.getBigDecimal("price"));
        medicine.setStock(rs.getInt("stock"));
        medicine.setCategory(rs.getString("category"));
        medicine.setImageUrl(rs.getString("image_url"));
        medicine.setRequiresPrescription(rs.getBoolean("requires_prescription"));
        medicine.setManufacturer(rs.getString("manufacturer"));
        medicine.setCreatedAt(rs.getTimestamp("created_at"));
        return medicine;
    }
}
