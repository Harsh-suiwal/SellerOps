package com.sellerops.catalog;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Fields of the product form. */
public class ProductForm {

    private Long id;
    private Long version;
    @NotBlank(message = "Enter a SKU")
    @Size(max = 40)
    @Pattern(regexp = "[A-Za-z0-9._/-]*", message = "Use only letters, digits and . _ / -")
    private String sku;

    @NotBlank(message = "Enter a name")
    @Size(max = 150)
    private String name;

    @NotNull(message = "Enter a price")
    @DecimalMin(value = "0.01", message = "Must be more than 0")
    @Digits(integer = 10, fraction = 2, message = "Use at most 2 decimals")
    private BigDecimal sellingPrice;

    @NotNull(message = "Enter a reorder level")
    @Min(value = 0, message = "Can't be negative")
    @Max(value = 1000000, message = "This is too large")
    private Integer reorderLevel;

    private boolean active = true;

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

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
