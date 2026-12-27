package com.sellerops.purchasing;

import com.sellerops.catalog.Product;
import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class PurchaseOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    private int orderedQty;
    private int receivedQty;
    private BigDecimal unitCost;

    protected PurchaseOrderLine() {
    }

    PurchaseOrderLine(PurchaseOrder purchaseOrder, Product product, int orderedQty, BigDecimal unitCost) {
        this.purchaseOrder = purchaseOrder;
        this.product = product;
        this.orderedQty = orderedQty;
        this.unitCost = unitCost;
    }

    void change(int orderedQty, BigDecimal unitCost) {
        this.orderedQty = orderedQty;
        this.unitCost = unitCost;
    }

    void receive(int quantity) {
        if (quantity > getRemainingQty()) {
            throw new BusinessException(product.getName() + ": " + quantity + " entered, but only "
                    + getRemainingQty() + " still to come.");
        }
        receivedQty += quantity;
    }

    public int getRemainingQty() {
        return orderedQty - receivedQty;
    }

    public Product getProduct() {
        return product;
    }

    public int getOrderedQty() {
        return orderedQty;
    }

    public int getReceivedQty() {
        return receivedQty;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }
}
