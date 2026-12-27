package com.sellerops.catalog;

import com.sellerops.common.BaseEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.Version;
import java.math.BigDecimal;

@Entity
public class Product extends BaseEntity {

    private String sku;
    private String name;
    private BigDecimal sellingPrice;
    private int reorderLevel;
    private boolean active;

    /** Raised by Hibernate at every change, to detect two people editing the same product. */
    @Version
    private long version;

    protected Product() {
    }

    public Product(String sku, String name, BigDecimal sellingPrice, int reorderLevel) {
        this.sku = sku;
        this.name = name;
        this.sellingPrice = sellingPrice;
        this.reorderLevel = reorderLevel;
        this.active = true;
    }

    public void changeDetails(String sku, String name, BigDecimal sellingPrice, int reorderLevel, boolean active) {
        this.sku = sku;
        this.name = name;
        this.sellingPrice = sellingPrice;
        this.reorderLevel = reorderLevel;
        this.active = active;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public boolean isActive() {
        return active;
    }

    public long getVersion() {
        return version;
    }
}
