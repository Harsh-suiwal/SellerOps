package com.sellerops.web;

import com.sellerops.common.IndiaTime;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Functions used by the JSP pages as ${f:money(x)}. They are declared in WEB-INF/format.tld. */
public final class Format {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH).withZone(IndiaTime.ZONE);

    private Format() {
    }

    public static String date(LocalDate date) {
        return date == null ? "–" : DATE.format(date);
    }

    public static String dateTime(Instant instant) {
        return instant == null ? "–" : DATE_TIME.format(instant);
    }

    /** 1234567.5 becomes ₹12,34,567.50. */
    public static String money(BigDecimal amount) {
        if (amount == null) {
            return "–";
        }
        BigDecimal rounded = amount.setScale(2, RoundingMode.HALF_UP);
        String[] parts = rounded.abs().toPlainString().split("\\.");
        return (rounded.signum() < 0 ? "−₹" : "₹") + groupIndian(parts[0]) + "." + parts[1];
    }

    public static String number(Number value) {
        long number = value == null ? 0 : value.longValue();
        return (number < 0 ? "−" : "") + groupIndian(Long.toString(Math.abs(number)));
    }

    /** PARTIALLY_RECEIVED becomes "Partially received". */
    public static String label(Object code) {
        if (code == null) {
            return "–";
        }
        String text = code.toString().replace('_', ' ').toLowerCase(Locale.ENGLISH);
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /** Which badge style a status uses in app.css. */
    public static String tone(Object status) {
        return switch (String.valueOf(status)) {
            case "DELIVERED", "RECEIVED", "COMPLETED", "MATCHED", "RESTOCK", "RETURN", "RECEIPT", "ACTIVE" -> "good";
            case "RESERVED", "PACKED", "SHIPPED", "APPROVED", "PARTIALLY_RECEIVED", "REQUESTED", "SALE" -> "info";
            case "WRONG_AMOUNT", "NO_FEE_RULE", "DUPLICATE", "ADJUSTMENT", "SOON" -> "warn";
            case "UNKNOWN_ORDER", "DAMAGED", "WRITE_OFF", "REJECTED", "EXPIRED" -> "bad";
            default -> "muted";
        };
    }

    /** Indian grouping: the last three digits, then groups of two. */
    private static String groupIndian(String digits) {
        if (digits.length() <= 3) {
            return digits;
        }
        String head = digits.substring(0, digits.length() - 3);
        return head.replaceAll("(?<=\\d)(?=(\\d\\d)+$)", ",") + "," + digits.substring(digits.length() - 3);
    }
}
