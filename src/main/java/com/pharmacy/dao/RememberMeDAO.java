package com.pharmacy.dao;

import com.pharmacy.model.User;
import com.pharmacy.util.DBConnection;

import java.sql.*;
import java.util.UUID;

public class RememberMeDAO {
    private static final int TOKEN_VALIDITY_DAYS = 7;

    public String createToken(int userId) throws SQLException {
        String token = UUID.randomUUID().toString();
        String sql = "INSERT INTO remember_me_tokens (user_id, token, expiry_date) VALUES (?, ?, ?)";
        
        Timestamp expiryDate = new Timestamp(System.currentTimeMillis() + (TOKEN_VALIDITY_DAYS * 24 * 60 * 60 * 1000L));
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.setString(2, token);
            stmt.setTimestamp(3, expiryDate);
            
            stmt.executeUpdate();
        }
        return token;
    }

    public User validateToken(String token) throws SQLException {
        String sql = "SELECT u.* FROM users u " +
                     "JOIN remember_me_tokens r ON u.id = r.user_id " +
                     "WHERE r.token = ? AND r.expiry_date > NOW()";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getInt("id"));
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setRole(rs.getString("role"));
                    return user;
                }
            }
        }
        return null;
    }

    public void deleteToken(String token) throws SQLException {
        String sql = "DELETE FROM remember_me_tokens WHERE token = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, token);
            stmt.executeUpdate();
        }
    }

    public void deleteTokenByUserId(int userId) throws SQLException {
        String sql = "DELETE FROM remember_me_tokens WHERE user_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        }
    }

    public void deleteExpiredTokens() throws SQLException {
        String sql = "DELETE FROM remember_me_tokens WHERE expiry_date < NOW()";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate(sql);
        }
    }
}
