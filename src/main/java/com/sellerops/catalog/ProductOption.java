package com.sellerops.catalog;

import java.math.BigDecimal;

/** One choice in a product drop-down. stock looks like "1:20,2:5" (warehouse id : sellable units). */
public record ProductOption(Long id, String sku, String name, BigDecimal price, String stock) {
}
