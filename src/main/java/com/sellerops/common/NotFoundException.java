package com.sellerops.common;

/** The requested record does not exist (HTTP 404). */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }

    /** Returns the value, or fails when it is null. */
    public static <T> T require(T value, String name) {
        if (value == null) {
            throw new NotFoundException(name + " was not found.");
        }
        return value;
    }
}
