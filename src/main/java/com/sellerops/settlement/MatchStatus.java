package com.sellerops.settlement;

/** Result of comparing one payout line with the amount we expected. */
public enum MatchStatus {
    MATCHED, WRONG_AMOUNT, UNKNOWN_ORDER, DUPLICATE, NO_FEE_RULE
}
