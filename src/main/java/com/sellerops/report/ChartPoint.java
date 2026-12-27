package com.sellerops.report;

import java.math.BigDecimal;

/** One bar of a chart. */
public record ChartPoint(String label, BigDecimal value) {
}
