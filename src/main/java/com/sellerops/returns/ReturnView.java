package com.sellerops.returns;

import com.sellerops.order.Channel;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Everything the return page shows. */
public record ReturnView(Long id, String returnNo, Long orderId, Channel channel, String orderNo, ReturnStatus status,
                         String reason, Instant createdAt, Instant completedAt, BigDecimal refund, List<Line> lines) {

    public record Line(Long id, String sku, String name, String batchNo, LocalDate expiryDate, boolean expired,
                       int quantity, Disposition disposition, BigDecimal refund) {
    }
}
