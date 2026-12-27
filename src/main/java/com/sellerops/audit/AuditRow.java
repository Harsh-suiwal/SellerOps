package com.sellerops.audit;

import java.time.Instant;

public record AuditRow(Instant createdAt, String actor, String action, String entityType, Long entityId, String detail) {
}
