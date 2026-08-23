package com.qnbeyondplus.digital_banking_transfer_ledger.customer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerCreateRequest {

    @Schema(
            description = "Customer full name",
            example = "Ahmed Mohamed"
    )
    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    @Pattern(
            regexp = "^[A-Za-z]+(?: [A-Za-z]+)*$",
            message = "Full name must contain letters only"
    )
    private String fullName;


    @Schema(
            description = "Customer email address",
            example = "ahmed@gmail.com"
    )
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;


    @Schema(
            description = "Egyptian phone number",
            example = "01012345678"
    )
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^(010|011|012|015)[0-9]{8}$",
            message = "Phone number must be 11 digits and start with 010, 011, 012, or 015"
    )
    private String phoneNumber;


    @Schema(
            description = "Customer password containing uppercase letter, number and special character",
            example = "Password@123"
    )
    @NotBlank(message = "Password is required")
    @Pattern(
            regexp = "^(?=.*[A-Z])(?=.*[0-9])(?=.*[^A-Za-z0-9]).+$",
            message = "Password must contain at least one uppercase letter, one number, and one special character"
    )
    private String password;


    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }


    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}