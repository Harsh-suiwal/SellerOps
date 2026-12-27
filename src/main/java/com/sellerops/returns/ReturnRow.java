package com.sellerops.returns;

import com.sellerops.order.Channel;
import java.math.BigDecimal;
import java.time.Instant;

/** One return in the list. */
public record ReturnRow(Long id, String returnNo, Long orderId, Channel channel, String orderNo, ReturnStatus status,
                        String reason, Instant createdAt, BigDecimal refund) {
}
