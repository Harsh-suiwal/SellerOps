package com.sellerops.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

/** Fields of the new order form. */
public class OrderForm {

    @NotNull(message = "Choose a channel")
    private Channel channel;

    @NotBlank(message = "Enter the order number")
    @Size(max = 50)
    @Pattern(regexp = "[A-Za-z0-9._/-]*", message = "Use only letters, digits and . _ / -")
    private String externalOrderNo;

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

    public Channel getChannel() {
        return channel;
    }

    public void setChannel(Channel channel) {
        this.channel = channel;
    }

    public String getExternalOrderNo() {
        return externalOrderNo;
    }

    public void setExternalOrderNo(String externalOrderNo) {
        this.externalOrderNo = externalOrderNo;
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

        boolean isBlank() {
            return productId == null && quantity == null;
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
    }
}
