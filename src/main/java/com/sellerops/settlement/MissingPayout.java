package com.sellerops.settlement;

import com.sellerops.order.Channel;
import java.math.BigDecimal;
import java.time.Instant;

/** A delivered order that no payout file mentions. */
public record MissingPayout(Long orderId, Channel channel, String orderNo, Instant deliveredAt, BigDecimal gross) {
}
