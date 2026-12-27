package com.sellerops.settlement;

import java.math.BigDecimal;

/** One valid row of the settlement file. returnNo is null for SALE. */
record CsvRow(int lineNo, String orderNo, String returnNo, LineType type, BigDecimal gross, BigDecimal fees,
              BigDecimal net) {
}
