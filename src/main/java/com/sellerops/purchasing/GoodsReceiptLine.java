package com.sellerops.purchasing;

import com.sellerops.common.BaseEntity;
import com.sellerops.stock.StockBatch;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
public class GoodsReceiptLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private GoodsReceipt goodsReceipt;

    @ManyToOne(fetch = FetchType.LAZY)
    private PurchaseOrderLine purchaseOrderLine;

    @ManyToOne(fetch = FetchType.LAZY)
    private StockBatch batch;

    private int quantity;

    protected GoodsReceiptLine() {
    }

    GoodsReceiptLine(GoodsReceipt goodsReceipt, PurchaseOrderLine purchaseOrderLine, StockBatch batch, int quantity) {
        this.goodsReceipt = goodsReceipt;
        this.purchaseOrderLine = purchaseOrderLine;
        this.batch = batch;
        this.quantity = quantity;
    }
}
