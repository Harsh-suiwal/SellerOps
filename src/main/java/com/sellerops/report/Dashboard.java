package com.sellerops.report;

import java.math.BigDecimal;
import java.util.List;

/** Numbers and charts of the first page. openDifferences and missingPayouts are null for other roles. */
public record Dashboard(long toPack, long toShip, long onTheWay, long openReturns, long lowStock,
                        long expiringUnits, long expiredUnits, BigDecimal salesTotal, long deliveredOrders,
                        Long openDifferences, Long missingPayouts, List<ChartPoint> dailySales,
                        List<ChartPoint> channelSales, List<ExpiryBucket> shelf) {
}
