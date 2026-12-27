package com.sellerops.stock;

import com.sellerops.common.BaseEntity;
import jakarta.persistence.Entity;

/**
 * One row per product and warehouse. It holds no quantity. A transaction locks it before
 * it changes any batch of that product, so two orders can't take the same units.
 */
@Entity
public class StockLevel extends BaseEntity {

    private Long productId;
    private Long warehouseId;

    protected StockLevel() {
    }
}
