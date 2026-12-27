package com.sellerops.purchasing;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Fields of the supplier form. */
public class SupplierForm {

    private Long id;
    @NotBlank(message = "Enter a name")
    @Size(max = 120)
    private String name;

    @Email(message = "Enter a valid email")
    @Size(max = 120)
    private String email;

    @Pattern(regexp = "[0-9+() -]{0,20}", message = "Enter a valid phone number")
    private String phone;

    private boolean active = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
