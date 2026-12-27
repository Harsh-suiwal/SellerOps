package com.sellerops.settlement;

import com.sellerops.common.BaseEntity;
import com.sellerops.order.Channel;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** What a channel keeps from each order: a percentage and a fixed amount. validTo is empty when open-ended. */
@Entity
public class FeeRule extends BaseEntity {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Channel channel;

    private BigDecimal commissionPercent;
    private BigDecimal fixedFee;
    private LocalDate validFrom;
    private LocalDate validTo;

    protected FeeRule() {
    }

    public FeeRule(Channel channel, BigDecimal commissionPercent, BigDecimal fixedFee, LocalDate validFrom,
                   LocalDate validTo) {
        change(channel, commissionPercent, fixedFee, validFrom, validTo);
    }

    final void change(Channel channel, BigDecimal commissionPercent, BigDecimal fixedFee, LocalDate validFrom,
                      LocalDate validTo) {
        this.channel = channel;
        this.commissionPercent = commissionPercent;
        this.fixedFee = fixedFee;
        this.validFrom = validFrom;
        this.validTo = validTo;
    }

    public boolean covers(LocalDate date) {
        return !date.isBefore(validFrom) && (validTo == null || !date.isAfter(validTo));
    }

    /** What the marketplace should pay for a delivered order. */
    public BigDecimal expectedForSale(BigDecimal gross) {
        BigDecimal fees = commission(gross).add(fixedFee).setScale(2, RoundingMode.HALF_UP);
        return gross.subtract(fees);
    }

    /** What the marketplace should take back for a return. The fixed fee isn't given back. */
    public BigDecimal expectedForRefund(BigDecimal refund) {
        BigDecimal gross = refund.negate();
        return gross.subtract(commission(gross).setScale(2, RoundingMode.HALF_UP));
    }

    private BigDecimal commission(BigDecimal gross) {
        return gross.multiply(commissionPercent).divide(HUNDRED);
    }

    public Channel getChannel() {
        return channel;
    }

    public BigDecimal getCommissionPercent() {
        return commissionPercent;
    }

    public BigDecimal getFixedFee() {
        return fixedFee;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }
}
