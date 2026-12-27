package com.sellerops.stock;

import com.sellerops.common.BaseEntity;
import com.sellerops.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** History of on_hand. The movements of a batch always add up to its on_hand. */
@Entity
public class StockMovement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private StockBatch batch;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private MovementType movementType;

    private int quantity;
    private String referenceType;
    private Long referenceId;
    private String reason;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser actor;

    private Instant createdAt;

    protected StockMovement() {
    }

    StockMovement(StockBatch batch, MovementType movementType, int quantity, String referenceType, Long referenceId,
                  String reason, AppUser actor, Instant createdAt) {
        this.batch = batch;
        this.movementType = movementType;
        this.quantity = quantity;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.reason = reason;
        this.actor = actor;
        this.createdAt = createdAt;
    }
}
