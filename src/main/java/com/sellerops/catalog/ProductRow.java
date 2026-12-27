package com.sellerops.catalog;

import java.math.BigDecimal;

/** One product in the product list. */
public record ProductRow(Long id, String sku, String name, BigDecimal sellingPrice, int reorderLevel, boolean active,
                         Long onHand, Long reserved) {

    public long available() {
        return onHand - reserved;
    }

    public boolean low() {
        return active && available() <= reorderLevel;
    }
}
