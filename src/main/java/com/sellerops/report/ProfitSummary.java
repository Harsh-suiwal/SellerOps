package com.sellerops.report;

import java.math.BigDecimal;

/** The parts of the profit of one period. */
public record ProfitSummary(long orders, BigDecimal sales, BigDecimal refunds, BigDecimal goodsCost,
                            BigDecimal restockedCost, BigDecimal fees, BigDecimal feeReversals,
                            BigDecimal writtenOff, BigDecimal damagedCost, long ordersWithoutFeeRule) {

    /** Damaged returns are not subtracted again, because their cost is already in goodsCost. */
    public BigDecimal profit() {
        return sales.subtract(refunds).subtract(goodsCost).add(restockedCost).subtract(fees).add(feeReversals)
                .subtract(writtenOff);
    }
}
