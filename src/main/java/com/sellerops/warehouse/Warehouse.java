package com.sellerops.warehouse;

import com.sellerops.common.BaseEntity;
import jakarta.persistence.Entity;

@Entity
public class Warehouse extends BaseEntity {

    private String code;
    private String name;
    private boolean active;

    protected Warehouse() {
    }

    public Warehouse(String code, String name) {
        this.code = code;
        this.name = name;
        this.active = true;
    }

    public void changeDetails(String code, String name, boolean active) {
        this.code = code;
        this.name = name;
        this.active = active;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public boolean isActive() {
        return active;
    }
}
