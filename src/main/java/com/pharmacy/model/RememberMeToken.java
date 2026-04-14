package com.pharmacy.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class RememberMeToken implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int userId;
    private String token;
    private Timestamp expiryDate;
    private Timestamp createdAt;

    public RememberMeToken() {}

    public RememberMeToken(int userId, String token, Timestamp expiryDate) {
        this.userId = userId;
        this.token = token;
        this.expiryDate = expiryDate;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Timestamp getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(Timestamp expiryDate) {
        this.expiryDate = expiryDate;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.before(new Timestamp(System.currentTimeMillis()));
    }
}
