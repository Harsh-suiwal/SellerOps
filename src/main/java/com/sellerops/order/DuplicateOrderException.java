package com.sellerops.order;

import com.sellerops.common.BusinessException;

/** The marketplace sent the same order again. */
public class DuplicateOrderException extends BusinessException {

    private final Long existingOrderId;

    public DuplicateOrderException(Long existingOrderId) {
        super("This order was already placed.");
        this.existingOrderId = existingOrderId;
    }

    public Long getExistingOrderId() {
        return existingOrderId;
    }
}
