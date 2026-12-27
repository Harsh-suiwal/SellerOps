package com.sellerops.report;

/** A product in the slow stock or low stock report. */
public record StockAlert(Long productId, String sku, String name, long units, int reorderLevel) {
}
