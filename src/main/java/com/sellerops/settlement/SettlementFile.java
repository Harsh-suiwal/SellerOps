package com.sellerops.settlement;

import com.sellerops.common.BaseEntity;
import com.sellerops.order.Channel;
import com.sellerops.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** One imported payout file. sha256 is the fingerprint that stops a second import. */
@Entity
public class SettlementFile extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Channel channel;

    private String fileName;
    private String sha256;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "imported_by")
    private AppUser importedBy;

    private Instant createdAt;

    protected SettlementFile() {
    }

    SettlementFile(Channel channel, String fileName, String sha256, AppUser importedBy, Instant createdAt) {
        this.channel = channel;
        this.fileName = fileName;
        this.sha256 = sha256;
        this.importedBy = importedBy;
        this.createdAt = createdAt;
    }

    public Channel getChannel() {
        return channel;
    }

    public String getFileName() {
        return fileName;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
