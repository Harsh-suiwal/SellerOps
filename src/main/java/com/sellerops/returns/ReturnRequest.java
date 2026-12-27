package com.sellerops.returns;

import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import com.sellerops.order.SalesOrder;
import com.sellerops.order.StockAllocation;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Path: REQUESTED, RECEIVED, COMPLETED. REQUESTED can also be REJECTED. */
@Entity
public class ReturnRequest extends BaseEntity {

    private String returnNo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private SalesOrder salesOrder;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private ReturnStatus status = ReturnStatus.REQUESTED;

    private String reason;
    private Instant createdAt;
    private Instant completedAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "returnRequest", cascade = CascadeType.ALL)
    private List<ReturnLine> lines = new ArrayList<>();

    protected ReturnRequest() {
    }

    /** returnNo is temporary here. The final number contains the id, which exists only after saving. */
    ReturnRequest(String temporaryNo, SalesOrder salesOrder, String reason, Instant createdAt) {
        this.returnNo = temporaryNo;
        this.salesOrder = salesOrder;
        this.reason = reason;
        this.createdAt = createdAt;
    }

    void assignNumber() {
        returnNo = "RET-" + getId();
    }

    void addLine(StockAllocation allocation, int quantity) {
        lines.add(new ReturnLine(this, allocation, quantity));
    }

    void receive() {
        move(ReturnStatus.REQUESTED, ReturnStatus.RECEIVED);
    }

    void reject() {
        move(ReturnStatus.REQUESTED, ReturnStatus.REJECTED);
    }

    void complete(Instant now) {
        move(ReturnStatus.RECEIVED, ReturnStatus.COMPLETED);
        completedAt = now;
    }

    private void move(ReturnStatus from, ReturnStatus to) {
        if (status != from) {
            throw new BusinessException("This return is " + status.name().toLowerCase() + ". Only a "
                    + from.name().toLowerCase() + " return can become " + to.name().toLowerCase() + ".");
        }
        status = to;
    }

    public String getReturnNo() {
        return returnNo;
    }

    public SalesOrder getSalesOrder() {
        return salesOrder;
    }

    public ReturnStatus getStatus() {
        return status;
    }

    public String getReason() {
        return reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }
}
