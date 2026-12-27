package com.sellerops.returns;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/** Units of a delivered order that the customer sends back. */
public class ReturnForm {

    @NotNull
    private Long orderId;

    @NotBlank(message = "Enter the reason")
    @Size(max = 250)
    private String reason;

    @Valid
    private List<Line> lines = new ArrayList<>();

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<Line> getLines() {
        return lines;
    }

    public void setLines(List<Line> lines) {
        this.lines = lines;
    }

    /** One allocation, so the original batch is known. */
    public static class Line {

        @NotNull
        private Long allocationId;

        @Min(value = 0, message = "Can't be negative")
        @Max(value = 1000000, message = "This is too large")
        private Integer quantity;

        public Long getAllocationId() {
            return allocationId;
        }

        public void setAllocationId(Long allocationId) {
            this.allocationId = allocationId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
