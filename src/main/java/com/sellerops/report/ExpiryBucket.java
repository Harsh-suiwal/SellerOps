package com.sellerops.report;

import java.math.BigDecimal;

/** Stock that expires within a number of days. */
public record ExpiryBucket(String name, String state, long batches, long units, BigDecimal cost) {
}
