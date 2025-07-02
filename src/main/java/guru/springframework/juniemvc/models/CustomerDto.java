package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Data Transfer Object for Customer
 */
public record CustomerDto(
        // Read only
        Integer id,
        Integer version,
        
        @NotBlank(message = "Customer name is required")
        @Size(max = 255, message = "Customer name must not exceed 255 characters")
        String name,

        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email must not exceed 255 characters")
        String email,

        @Size(max = 255, message = "Phone number must not exceed 255 characters")
        String phoneNumber,

        @NotBlank(message = "Address line 1 is required")
        @Size(max = 255, message = "Address line 1 must not exceed 255 characters")
        String addressLine1,

        @Size(max = 255, message = "Address line 2 must not exceed 255 characters")
        String addressLine2,

        @NotBlank(message = "City is required")
        @Size(max = 255, message = "City must not exceed 255 characters")
        String city,

        @NotBlank(message = "State is required")
        @Size(max = 255, message = "State must not exceed 255 characters")
        String state,

        @NotBlank(message = "Postal code is required")
        @Size(max = 255, message = "Postal code must not exceed 255 characters")
        String postalCode,

        // Read only
        LocalDateTime createdDate,
        LocalDateTime updateDate
) {
}