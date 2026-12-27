package com.sellerops.settlement;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Reads the settlement CSV. It accepts the whole file or reports every malformed row. */
final class SettlementCsv {

    static final String HEADER = "external_order_no,return_no,line_type,gross,fees,net";

    private static final Pattern CODE = Pattern.compile("[A-Z0-9._/-]{1,40}");
    private static final Pattern AMOUNT = Pattern.compile("-?\\d{1,10}(\\.\\d{1,2})?");

    private SettlementCsv() {
    }

    static List<CsvRow> parse(byte[] content) {
        List<String> errors = new ArrayList<>();
        List<CsvRow> rows = new ArrayList<>();
        String[] lines = decode(content).split("\\r?\\n");
        if (!lines[0].trim().equalsIgnoreCase(HEADER)) {
            throw new CsvFormatException(List.of("Line 1: the header must be " + HEADER));
        }
        for (int i = 1; i < lines.length; i++) {
            if (!lines[i].isBlank()) {
                parseRow(i + 1, lines[i], rows, errors);
            }
        }
        if (rows.isEmpty() && errors.isEmpty()) {
            errors.add("The file has no rows below the header.");
        }
        if (!errors.isEmpty()) {
            throw new CsvFormatException(errors);
        }
        return rows;
    }

    private static void parseRow(int lineNo, String line, List<CsvRow> rows, List<String> errors) {
        String at = "Line " + lineNo + ": ";
        String[] cells = line.split(",", -1);
        if (cells.length != 6) {
            errors.add(at + "expected 6 columns, found " + cells.length + ".");
            return;
        }
        int errorsBefore = errors.size();
        String orderNo = cells[0].trim().toUpperCase();
        String returnNo = cells[1].trim().toUpperCase();
        String type = cells[2].trim().toUpperCase();
        if (!CODE.matcher(orderNo).matches()) {
            errors.add(at + "the order number is missing or has characters that aren't allowed.");
        }
        if (!type.equals("SALE") && !type.equals("REFUND")) {
            errors.add(at + "line_type must be SALE or REFUND.");
        } else if (type.equals("SALE") && !returnNo.isEmpty()) {
            errors.add(at + "return_no must be empty for SALE.");
        } else if (type.equals("REFUND") && !CODE.matcher(returnNo).matches()) {
            errors.add(at + "return_no is required for REFUND.");
        }
        String[] names = {"gross", "fees", "net"};
        for (int i = 0; i < names.length; i++) {
            if (!AMOUNT.matcher(cells[3 + i].trim()).matches()) {
                errors.add(at + names[i] + " must be a number with at most 2 decimals.");
            }
        }
        if (errors.size() == errorsBefore) {
            rows.add(new CsvRow(lineNo, orderNo, returnNo.isEmpty() ? null : returnNo, LineType.valueOf(type),
                    new BigDecimal(cells[3].trim()), new BigDecimal(cells[4].trim()), new BigDecimal(cells[5].trim())));
        }
    }

    /** Refuses text that is not UTF-8, and removes the invisible mark Excel puts at the start. */
    private static String decode(byte[] content) {
        try {
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(content)).toString();
            return text.startsWith("\uFEFF") ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            throw new CsvFormatException(List.of("The file isn't UTF-8 text. Save it as \"CSV UTF-8\"."));
        }
    }
}
