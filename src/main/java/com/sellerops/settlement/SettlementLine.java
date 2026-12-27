package com.sellerops.settlement;

import com.sellerops.common.BaseEntity;
import com.sellerops.common.BusinessException;
import com.sellerops.user.AppUser;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** One row of a payout file. The importer writes these rows with JDBC; here they are read and resolved. */
@Entity
public class SettlementLine extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    private SettlementFile file;

    private int lineNo;
    private String externalOrderNo;
    private String returnNo;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private LineType lineType;

    private BigDecimal gross;
    private BigDecimal fees;
    private BigDecimal net;
    private BigDecimal expectedNet;
    private BigDecimal difference;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private MatchStatus matchStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private AppUser resolvedBy;

    private Instant resolvedAt;
    private String resolutionNote;

    protected SettlementLine() {
    }

    /** Adds a note. The imported numbers never change. */
    void resolve(AppUser user, Instant now, String note) {
        if (matchStatus == MatchStatus.MATCHED) {
            throw new BusinessException("This line already matches.");
        }
        if (resolvedAt != null) {
            throw new BusinessException("This difference is already resolved.");
        }
        resolvedBy = user;
        resolvedAt = now;
        resolutionNote = note;
    }

    public boolean isOpen() {
        return matchStatus != MatchStatus.MATCHED && resolvedAt == null;
    }

    public SettlementFile getFile() {
        return file;
    }

    public int getLineNo() {
        return lineNo;
    }

    public String getExternalOrderNo() {
        return externalOrderNo;
    }

    public String getReturnNo() {
        return returnNo;
    }

    public LineType getLineType() {
        return lineType;
    }

    public BigDecimal getGross() {
        return gross;
    }

    public BigDecimal getFees() {
        return fees;
    }

    public BigDecimal getNet() {
        return net;
    }

    public BigDecimal getExpectedNet() {
        return expectedNet;
    }

    public BigDecimal getDifference() {
        return difference;
    }

    public MatchStatus getMatchStatus() {
        return matchStatus;
    }

    public AppUser getResolvedBy() {
        return resolvedBy;
    }

    public Instant getResolvedAt() {
        return resolvedAt;
    }

    public String getResolutionNote() {
        return resolutionNote;
    }
}
