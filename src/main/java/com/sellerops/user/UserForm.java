package com.sellerops.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Fields of the user form. */
public class UserForm {

    private Long id;
    @NotBlank(message = "Enter an email")
    @Email(message = "Enter a valid email")
    @Size(max = 120)
    private String email;

    @NotBlank(message = "Enter a name")
    @Size(max = 100)
    private String fullName;

    @NotNull(message = "Choose a role")
    private Role role;

    private boolean active = true;
    @Pattern(regexp = "|.{8,60}", message = "Use 8 to 60 characters")
    private String password;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
