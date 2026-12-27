package com.sellerops.stock;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Correction or write-off of one batch. */
public class AdjustForm {

    @NotNull
    private Long batchId;

    @NotNull(message = "Choose a type")
    private MovementType type = MovementType.ADJUSTMENT;

    @NotNull(message = "Enter a quantity")
    @Min(value = -1000000, message = "This is too small")
    @Max(value = 1000000, message = "This is too large")
    private Integer quantity;

    @NotBlank(message = "Enter the reason")
    @Size(max = 250)
    private String reason;

    public Long getBatchId() {
        return batchId;
    }

    public void setBatchId(Long batchId) {
        this.batchId = batchId;
    }

    public MovementType getType() {
        return type;
    }

    public void setType(MovementType type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
