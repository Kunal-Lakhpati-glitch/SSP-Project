package com.pharmacy.dao;

import com.pharmacy.model.CartItem;
import com.pharmacy.model.Medicine;
import com.pharmacy.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {

    public List<CartItem> getCartItems(int userId) throws SQLException {
        String sql = "SELECT c.*, m.name, m.description, m.price, m.stock, m.category, m.image_url, m.requires_prescription, m.manufacturer " +
                     "FROM cart c " +
                     "JOIN medicines m ON c.medicine_id = m.id " +
                     "WHERE c.user_id = ?";
        List<CartItem> items = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CartItem item = extractCartItem(rs);
                    Medicine medicine = extractMedicine(rs);
                    item.setMedicine(medicine);
                    items.add(item);
                }
            }
        }
        return items;
    }

    public CartItem getCartItem(int userId, int medicineId) throws SQLException {
        String sql = "SELECT * FROM cart WHERE user_id = ? AND medicine_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, medicineId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    CartItem item = extractCartItem(rs);
                    MedicineDAO medicineDAO = new MedicineDAO();
                    item.setMedicine(medicineDAO.findById(medicineId));
                    return item;
                }
            }
        }
        return null;
    }

    public boolean addToCart(int userId, int medicineId, int quantity) throws SQLException {
        CartItem existingItem = getCartItem(userId, medicineId);
        
        if (existingItem != null) {
            return updateQuantity(userId, medicineId, existingItem.getQuantity() + quantity);
        }
        
        String sql = "INSERT INTO cart (user_id, medicine_id, quantity) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, medicineId);
            stmt.setInt(3, quantity);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateQuantity(int userId, int medicineId, int quantity) throws SQLException {
        if (quantity <= 0) {
            return removeFromCart(userId, medicineId);
        }
        
        String sql = "UPDATE cart SET quantity = ? WHERE user_id = ? AND medicine_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setInt(2, userId);
            stmt.setInt(3, medicineId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean removeFromCart(int userId, int medicineId) throws SQLException {
        String sql = "DELETE FROM cart WHERE user_id = ? AND medicine_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setInt(2, medicineId);
            
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean clearCart(int userId) throws SQLException {
        String sql = "DELETE FROM cart WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        }
    }

    public int getCartItemCount(int userId) throws SQLException {
        String sql = "SELECT SUM(quantity) FROM cart WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private CartItem extractCartItem(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setId(rs.getInt("id"));
        item.setUserId(rs.getInt("user_id"));
        item.setMedicineId(rs.getInt("medicine_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setCreatedAt(rs.getTimestamp("created_at"));
        return item;
    }

    private Medicine extractMedicine(ResultSet rs) throws SQLException {
        Medicine medicine = new Medicine();
        medicine.setId(rs.getInt("medicine_id"));
        medicine.setName(rs.getString("name"));
        medicine.setDescription(rs.getString("description"));
        medicine.setPrice(rs.getBigDecimal("price"));
        medicine.setStock(rs.getInt("stock"));
        medicine.setCategory(rs.getString("category"));
        medicine.setImageUrl(rs.getString("image_url"));
        medicine.setRequiresPrescription(rs.getBoolean("requires_prescription"));
        medicine.setManufacturer(rs.getString("manufacturer"));
        return medicine;
    }
}
