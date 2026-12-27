package com.sellerops.order;

import com.sellerops.catalog.Product;
import com.sellerops.common.BaseEntity;
import com.sellerops.stock.StockPick;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** One product of an order. The price is copied, so later price changes don't change old orders. */
@Entity
public class SalesOrderLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private SalesOrder salesOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    private Product product;

    private int quantity;
    private BigDecimal unitPrice;

    @OneToMany(mappedBy = "orderLine", cascade = CascadeType.ALL)
    private List<StockAllocation> allocations = new ArrayList<>();

    protected SalesOrderLine() {
    }

    SalesOrderLine(SalesOrder salesOrder, Product product, int quantity, List<StockPick> picks) {
        this.salesOrder = salesOrder;
        this.product = product;
        this.quantity = quantity;
        this.unitPrice = product.getSellingPrice();
        for (StockPick pick : picks) {
            allocations.add(new StockAllocation(this, pick.batch(), pick.quantity()));
        }
    }

    public SalesOrder getSalesOrder() {
        return salesOrder;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }
}
