package com.sellerops.settlement;

import com.sellerops.common.BusinessException;
import java.util.List;

/** The file has malformed rows. It carries every problem, so the user can fix them all at once. */
public class CsvFormatException extends BusinessException {

    private final List<String> errors;

    public CsvFormatException(List<String> errors) {
        super("Nothing was imported, because the file has " + errors.size()
                + (errors.size() == 1 ? " problem." : " problems."));
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }
}
