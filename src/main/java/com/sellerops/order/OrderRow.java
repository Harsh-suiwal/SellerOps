package com.sellerops.order;

import java.math.BigDecimal;
import java.time.Instant;

/** One order in the list. */
public record OrderRow(Long id, Channel channel, String externalOrderNo, String warehouse, OrderStatus status,
                       Instant placedAt, Long units, BigDecimal total) {
}
