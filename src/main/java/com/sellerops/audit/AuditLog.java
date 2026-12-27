package com.sellerops.audit;

import com.sellerops.common.BaseEntity;
import com.sellerops.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import java.time.Instant;

/** Who did what, and when. Rows are never changed. */
@Entity
public class AuditLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser actor;

    private String action;
    private String entityType;
    private Long entityId;
    private String detail;
    private Instant createdAt;

    protected AuditLog() {
    }

    public AuditLog(AppUser actor, String action, String entityType, Long entityId, String detail, Instant createdAt) {
        this.actor = actor;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.detail = detail;
        this.createdAt = createdAt;
    }
}
