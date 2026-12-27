package com.sellerops.order;

import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Path: RESERVED, PACKED, SHIPPED, DELIVERED. RESERVED and PACKED can be CANCELLED. */
@Entity
public class SalesOrder extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Channel channel;

    private String externalOrderNo;

    @ManyToOne(fetch = FetchType.LAZY)
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderStatus status = OrderStatus.RESERVED;

    private Instant placedAt;
    private Instant shippedAt;
    private Instant deliveredAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "salesOrder", cascade = CascadeType.ALL)
    private List<SalesOrderLine> lines = new ArrayList<>();

    protected SalesOrder() {
    }

    SalesOrder(Channel channel, String externalOrderNo, Warehouse warehouse, Instant placedAt) {
        this.channel = channel;
        this.externalOrderNo = externalOrderNo;
        this.warehouse = warehouse;
        this.placedAt = placedAt;
    }

    void addLine(SalesOrderLine line) {
        lines.add(line);
    }

    void pack() {
        move(OrderStatus.RESERVED, OrderStatus.PACKED);
    }

    void ship(Instant now) {
        move(OrderStatus.PACKED, OrderStatus.SHIPPED);
        shippedAt = now;
    }

    void deliver(Instant now) {
        move(OrderStatus.SHIPPED, OrderStatus.DELIVERED);
        deliveredAt = now;
    }

    void cancel() {
        if (!isCancellable()) {
            throw new BusinessException("This order is " + status.name().toLowerCase() + ", so it can't be cancelled."
                    + (status == OrderStatus.SHIPPED ? " Deliver it first, then create a return." : ""));
        }
        status = OrderStatus.CANCELLED;
    }

    private void move(OrderStatus from, OrderStatus to) {
        if (status != from) {
            throw new BusinessException("This order is " + status.name().toLowerCase() + ". Only a "
                    + from.name().toLowerCase() + " order can become " + to.name().toLowerCase() + ".");
        }
        status = to;
    }

    public boolean isCancellable() {
        return status == OrderStatus.RESERVED || status == OrderStatus.PACKED;
    }

    public Channel getChannel() {
        return channel;
    }

    public String getExternalOrderNo() {
        return externalOrderNo;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getPlacedAt() {
        return placedAt;
    }

    public Instant getShippedAt() {
        return shippedAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }
}
