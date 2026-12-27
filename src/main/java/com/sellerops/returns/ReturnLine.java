package com.sellerops.returns;

import com.sellerops.common.BaseEntity;
import com.sellerops.order.StockAllocation;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Returned units of one allocation, so the original batch is known. */
@Entity
public class ReturnLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "return_id")
    private ReturnRequest returnRequest;

    @ManyToOne(fetch = FetchType.LAZY)
    private StockAllocation allocation;

    private int quantity;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Disposition disposition;

    private BigDecimal refundAmount;

    protected ReturnLine() {
    }

    ReturnLine(ReturnRequest returnRequest, StockAllocation allocation, int quantity) {
        this.returnRequest = returnRequest;
        this.allocation = allocation;
        this.quantity = quantity;
        this.refundAmount = allocation.getOrderLine().getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }

    void inspect(Disposition result) {
        disposition = result;
    }

    public StockAllocation getAllocation() {
        return allocation;
    }

    public int getQuantity() {
        return quantity;
    }

    public Disposition getDisposition() {
        return disposition;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }
}
