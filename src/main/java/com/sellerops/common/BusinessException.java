package com.sellerops.common;

/** A business rule was broken. The message is safe to show to the user (HTTP 409). */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
