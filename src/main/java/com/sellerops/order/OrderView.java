package com.sellerops.order;

import com.sellerops.returns.ReturnStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Everything the order page and the new return page show. */
public record OrderView(Long id, Channel channel, String externalOrderNo, String warehouse, OrderStatus status,
                        Instant placedAt, Instant shippedAt, Instant deliveredAt, boolean cancellable,
                        BigDecimal total, List<Line> lines, List<Return> returns) {

    public record Line(String sku, String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal,
                       List<Allocation> allocations) {
    }

    /** returnable = shipped units that are not in another return yet. */
    public record Allocation(Long id, String batchNo, LocalDate expiryDate, int quantity, int returnable) {
    }

    public record Return(Long id, String returnNo, ReturnStatus status, Instant createdAt) {
    }

    public boolean hasReturnableUnits() {
        return status == OrderStatus.DELIVERED && lines.stream()
                .flatMap(line -> line.allocations().stream())
                .anyMatch(allocation -> allocation.returnable() > 0);
    }
}
