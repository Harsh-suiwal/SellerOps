package com.sellerops.stock;

import com.sellerops.catalog.Product;
import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Units of one product that arrived together and expire on the same day.
 * The methods that change quantities are only visible in this package, so all
 * changes go through StockService, which also writes the movement.
 */
@Entity
public class StockBatch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    private Warehouse warehouse;

    private String batchNo;
    private LocalDate expiryDate;
    private BigDecimal unitCost;
    private int onHand;
    private int reserved;

    protected StockBatch() {
    }

    StockBatch(Product product, Warehouse warehouse, String batchNo, LocalDate expiryDate, BigDecimal unitCost) {
        this.product = product;
        this.warehouse = warehouse;
        this.batchNo = batchNo;
        this.expiryDate = expiryDate;
        this.unitCost = unitCost;
    }

    /** Units that are not promised to an order yet. */
    public int available() {
        return onHand - reserved;
    }

    /** A batch can't be sold on its expiry date. */
    public boolean isExpired(LocalDate today) {
        return !expiryDate.isAfter(today);
    }

    void reserve(int quantity) {
        if (quantity > available()) {
            throw new BusinessException("Batch " + batchNo + " has only " + available() + " units available.");
        }
        reserved += quantity;
    }

    void release(int quantity) {
        reserved -= quantity;
    }

    void ship(int quantity) {
        reserved -= quantity;
        onHand -= quantity;
    }

    /** Changes the physical stock. It may never go below the reserved units. */
    void changeOnHand(int change) {
        if (onHand + change < reserved) {
            throw new BusinessException("Batch " + batchNo + " has " + onHand + " units, and " + reserved
                    + " of them are reserved for orders. At most " + available() + " can be removed.");
        }
        onHand += change;
    }

    public Product getProduct() {
        return product;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public int getOnHand() {
        return onHand;
    }

    public int getReserved() {
        return reserved;
    }
}
