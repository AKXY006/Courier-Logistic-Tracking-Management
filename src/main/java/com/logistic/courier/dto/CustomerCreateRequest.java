package com.logistic.courier.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerCreateRequest(
        @NotBlank(message = "Customer name is required")
        @Size(max = 100, message = "Customer name must not exceed 100 characters")
        String customerName,

        @NotBlank(message = "Customer email is required")
        @Email(message = "Customer email must be valid")
        @Size(max = 255, message = "Customer email must not exceed 255 characters")
        String customerEmail,

        @NotBlank(message = "Customer phone number is required")
        @Pattern(regexp = "^\\d{10}$", message = "Customer phone number must contain exactly 10 digits")
        String customerPhoneNumber,

        @NotBlank(message = "Customer address is required")
        @Size(max = 255, message = "Customer address must not exceed 255 characters")
        String customerAddress) {
}
