package com.sellerops.report;

import java.math.BigDecimal;

public record ProductProfit(Long productId, String sku, String name, long units, BigDecimal sales, BigDecimal cost) {

    public BigDecimal margin() {
        return sales.subtract(cost);
    }
}
