package com.sellerops.purchasing;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

/** Everything the purchase order page shows. Costs are null for users who may not see them. */
public record PurchaseView(Long id, String poNo, String supplier, String warehouse, PurchaseStatus status,
                           String createdBy, Instant createdAt, boolean cancellable, boolean receivable,
                           BigDecimal total, List<Line> lines, List<Receipt> receipts) {

    public record Line(Long id, String sku, String name, int ordered, int received, int remaining,
                       BigDecimal unitCost, BigDecimal lineCost) {
    }

    /** One received batch. */
    public record Receipt(Instant receivedAt, String receivedBy, String sku, String name, String batchNo,
                          LocalDate expiryDate, int quantity) {
    }
}
