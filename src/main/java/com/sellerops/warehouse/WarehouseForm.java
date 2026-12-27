package com.sellerops.warehouse;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Fields of the warehouse form. */
public class WarehouseForm {

    private Long id;
    @NotBlank(message = "Enter a code")
    @Size(max = 20)
    @Pattern(regexp = "[A-Za-z0-9._/-]*", message = "Use only letters, digits and . _ / -")
    private String code;

    @NotBlank(message = "Enter a name")
    @Size(max = 100)
    private String name;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
