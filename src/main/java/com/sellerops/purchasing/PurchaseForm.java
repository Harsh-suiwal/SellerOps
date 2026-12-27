package com.sellerops.purchasing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Fields of the purchase order form. */
public class PurchaseForm {

    private Long id;
    private Long version;
    @NotNull(message = "Choose a supplier")
    private Long supplierId;

    @NotNull(message = "Choose a warehouse")
    private Long warehouseId;

    @Valid
    @Size(min = 1, message = "Add at least one product")
    private List<Line> lines = new ArrayList<>();

    /** Adds empty rows, so the page always shows some to fill in. */
    public void padLines(int count) {
        while (lines.size() < count) {
            lines.add(new Line());
        }
    }

    public void removeBlankLines() {
        lines.removeIf(line -> line == null || line.isBlank());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public void setWarehouseId(Long warehouseId) {
        this.warehouseId = warehouseId;
    }

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }

    /** One product on the form. */
    public static class Line {

        @NotNull(message = "Choose a product")
        private Long productId;

        @NotNull(message = "Enter a quantity")
        @Min(value = 1, message = "Must be at least 1")
        @Max(value = 1000000, message = "This is too large")
        private Integer quantity;

        @NotNull(message = "Enter a cost")
        @DecimalMin(value = "0", message = "Can't be negative")
        @Digits(integer = 10, fraction = 2, message = "Use at most 2 decimals")
        private BigDecimal unitCost;

        boolean isBlank() {
            return productId == null && quantity == null && unitCost == null;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }

        public BigDecimal getUnitCost() {
            return unitCost;
        }

        public void setUnitCost(BigDecimal unitCost) {
            this.unitCost = unitCost;
        }
    }
}
