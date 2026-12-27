package com.sellerops.purchasing;

import java.time.Instant;

/** One purchase order in the list. */
public record PurchaseRow(Long id, String poNo, String supplier, String warehouse, PurchaseStatus status,
                          Instant createdAt, Long orderedUnits, Long receivedUnits) {
}
