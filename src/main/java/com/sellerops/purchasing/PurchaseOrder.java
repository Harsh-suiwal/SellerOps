package com.sellerops.purchasing;

import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import com.sellerops.user.AppUser;
import com.sellerops.warehouse.Warehouse;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Path: DRAFT, APPROVED, PARTIALLY_RECEIVED, RECEIVED. DRAFT and APPROVED can be CANCELLED. */
@Entity
public class PurchaseOrder extends BaseEntity {

    private String poNo;

    @ManyToOne(fetch = FetchType.LAZY)
    private Supplier supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    private Warehouse warehouse;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private PurchaseStatus status = PurchaseStatus.DRAFT;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private AppUser createdBy;

    private Instant createdAt;

    @Version
    private long version;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<PurchaseOrderLine> lines = new ArrayList<>();

    protected PurchaseOrder() {
    }

    /** poNo is temporary here. The final number contains the id, which exists only after saving. */
    PurchaseOrder(String temporaryNo, Supplier supplier, Warehouse warehouse, AppUser createdBy, Instant createdAt) {
        this.poNo = temporaryNo;
        this.supplier = supplier;
        this.warehouse = warehouse;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
    }

    void assignNumber() {
        poNo = "PO-" + getId();
    }

    void changeHeader(Supplier supplier, Warehouse warehouse) {
        requireDraft();
        this.supplier = supplier;
        this.warehouse = warehouse;
    }

    void requireDraft() {
        if (status != PurchaseStatus.DRAFT) {
            throw new BusinessException("Only a draft can be edited.");
        }
    }

    void approve() {
        if (status != PurchaseStatus.DRAFT) {
            throw new BusinessException("Only a draft can be approved.");
        }
        status = PurchaseStatus.APPROVED;
    }

    void cancel() {
        if (!isCancellable()) {
            throw new BusinessException("Goods have already arrived or the order is closed, so it can't be cancelled.");
        }
        status = PurchaseStatus.CANCELLED;
    }

    void requireReceivable() {
        if (!isReceivable()) {
            throw new BusinessException("Goods can be received only for an approved order that isn't complete.");
        }
    }

    void updateReceivedStatus() {
        boolean complete = lines.stream().allMatch(line -> line.getRemainingQty() == 0);
        status = complete ? PurchaseStatus.RECEIVED : PurchaseStatus.PARTIALLY_RECEIVED;
    }

    public boolean isCancellable() {
        return status == PurchaseStatus.DRAFT || status == PurchaseStatus.APPROVED;
    }

    public boolean isReceivable() {
        return status == PurchaseStatus.APPROVED || status == PurchaseStatus.PARTIALLY_RECEIVED;
    }

    public String getPoNo() {
        return poNo;
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public Warehouse getWarehouse() {
        return warehouse;
    }

    public PurchaseStatus getStatus() {
        return status;
    }

    public AppUser getCreatedBy() {
        return createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public long getVersion() {
        return version;
    }

    List<PurchaseOrderLine> getLines() {
        return lines;
    }
}
