package com.sellerops.purchasing;

import com.sellerops.common.BaseEntity;
import jakarta.persistence.Entity;

@Entity
public class Supplier extends BaseEntity {

    private String name;
    private String email;
    private String phone;
    private boolean active;

    protected Supplier() {
    }

    public Supplier(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.active = true;
    }

    public void changeDetails(String name, String email, String phone, boolean active) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.active = active;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isActive() {
        return active;
    }
}
