package com.sellerops.purchasing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

/** Goods that arrived for one purchase order. */
public class ReceiveForm {

    @Valid
    @Size(min = 1, message = "Enter at least one batch")
    private List<Line> lines = new ArrayList<>();

    /** Rows without a batch number, date and quantity are ignored. */
    public void removeBlankLines() {
        lines.removeIf(line -> line == null || line.isBlank());
    }

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }

    /** One batch of one purchase order line. */
    public static class Line {

        @NotNull(message = "Choose a product")
        private Long lineId;

        @NotBlank(message = "Enter a batch number")
        @Size(max = 40)
        @Pattern(regexp = "[A-Za-z0-9._/-]*", message = "Use only letters, digits and . _ / -")
        private String batchNo;

        @NotNull(message = "Enter the expiry date")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate expiryDate;

        @NotNull(message = "Enter a quantity")
        @Min(value = 1, message = "Must be at least 1")
        @Max(value = 1000000, message = "This is too large")
        private Integer quantity;

        boolean isBlank() {
            return (batchNo == null || batchNo.isBlank()) && expiryDate == null && quantity == null;
        }

        public Long getLineId() {
            return lineId;
        }

        public void setLineId(Long lineId) {
            this.lineId = lineId;
        }

        public String getBatchNo() {
            return batchNo;
        }

        public void setBatchNo(String batchNo) {
            this.batchNo = batchNo;
        }

        public LocalDate getExpiryDate() {
            return expiryDate;
        }

        public void setExpiryDate(LocalDate expiryDate) {
            this.expiryDate = expiryDate;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
