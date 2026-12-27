package com.sellerops.order;

import com.sellerops.common.BaseEntity;
import com.sellerops.stock.StockBatch;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

/** Which batch an order line takes its units from. One line can use several batches. */
@Entity
public class StockAllocation extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private SalesOrderLine orderLine;

    @ManyToOne(fetch = FetchType.LAZY)
    private StockBatch batch;

    private int quantity;

    protected StockAllocation() {
    }

    StockAllocation(SalesOrderLine orderLine, StockBatch batch, int quantity) {
        this.orderLine = orderLine;
        this.batch = batch;
        this.quantity = quantity;
    }

    public SalesOrderLine getOrderLine() {
        return orderLine;
    }

    public StockBatch getBatch() {
        return batch;
    }

    public int getQuantity() {
        return quantity;
    }
}
