package com.sellerops.settlement;

import java.math.BigDecimal;
import java.util.Map;

/** Totals at the top of a settlement page. */
public record FileSummary(FileRow file, Map<MatchStatus, Long> counts, BigDecimal net, BigDecimal difference) {
}
