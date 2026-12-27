package com.sellerops.settlement;

import com.sellerops.order.Channel;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Fields of the fee rule form. */
public class FeeRuleForm {

    private Long id;
    @NotNull(message = "Choose a channel")
    private Channel channel;

    @NotNull(message = "Enter the commission")
    @DecimalMin(value = "0", message = "Can't be negative")
    @DecimalMax(value = "100", message = "Can't be more than 100")
    @Digits(integer = 3, fraction = 2, message = "Use at most 2 decimals")
    private BigDecimal commissionPercent;

    @NotNull(message = "Enter the fixed fee, or 0")
    @DecimalMin(value = "0", message = "Can't be negative")
    @Digits(integer = 10, fraction = 2, message = "Use at most 2 decimals")
    private BigDecimal fixedFee;

    @NotNull(message = "Enter the first day")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validFrom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate validTo;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }

    public BigDecimal getCommissionPercent() {
        return commissionPercent;
    }

    public void setCommissionPercent(BigDecimal commissionPercent) {
        this.commissionPercent = commissionPercent;
    }

    public BigDecimal getFixedFee() {
        return fixedFee;
    }

    public void setFixedFee(BigDecimal fixedFee) {
        this.fixedFee = fixedFee;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }
}
