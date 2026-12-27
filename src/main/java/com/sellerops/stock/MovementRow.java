package com.sellerops.stock;

import java.time.Instant;

public record MovementRow(Instant createdAt, String sku, String productName, String warehouse, String batchNo,
                          MovementType type, int quantity, String referenceType, Long referenceId, String reason,
                          String actor) {
}
