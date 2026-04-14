package com.pharmacy.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Timestamp;

public class CartItem implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int userId;
    private int medicineId;
    private int quantity;
    private Timestamp createdAt;
    
    private Medicine medicine;

    public CartItem() {}

    public CartItem(int userId, int medicineId, int quantity) {
        this.userId = userId;
        this.medicineId = medicineId;
        this.quantity = quantity;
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

    public int getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(int medicineId) {
        this.medicineId = medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Medicine getMedicine() {
        return medicine;
    }

    public void setMedicine(Medicine medicine) {
        this.medicine = medicine;
    }

    public BigDecimal getSubtotal() {
        if (medicine != null && medicine.getPrice() != null) {
            return medicine.getPrice().multiply(BigDecimal.valueOf(quantity));
        }
        return BigDecimal.ZERO;
    }
}
