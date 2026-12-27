package com.sellerops.purchasing;

import com.sellerops.common.BaseEntity;
import com.sellerops.stock.StockBatch;
import com.sellerops.user.AppUser;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** One delivery from a supplier. */
@Entity
public class GoodsReceipt extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "received_by")
    private AppUser receivedBy;

    private Instant receivedAt;

    @OneToMany(mappedBy = "goodsReceipt", cascade = CascadeType.ALL)
    private List<GoodsReceiptLine> lines = new ArrayList<>();

    protected GoodsReceipt() {
    }

    GoodsReceipt(PurchaseOrder purchaseOrder, AppUser receivedBy, Instant receivedAt) {
        this.purchaseOrder = purchaseOrder;
        this.receivedBy = receivedBy;
        this.receivedAt = receivedAt;
    }

    void addLine(PurchaseOrderLine orderLine, StockBatch batch, int quantity) {
        lines.add(new GoodsReceiptLine(this, orderLine, batch, quantity));
    }
}
