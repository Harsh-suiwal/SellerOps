package com.sellerops.stock;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One batch on a page. unitCost is null for users who may not see costs. */
public record BatchRow(Long id, Long productId, String sku, String productName, String warehouse, String batchNo,
                       LocalDate expiryDate, long daysLeft, int onHand, int reserved, BigDecimal unitCost) {

    public int available() {
        return onHand - reserved;
    }

    /** EXPIRED, SOON (30 days or less) or FRESH. */
    public String state() {
        if (daysLeft <= 0) {
            return "EXPIRED";
        }
        return daysLeft <= 30 ? "SOON" : "FRESH";
    }
}
