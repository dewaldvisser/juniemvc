package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;

/**
 * DTO for BeerOrderLine entity
 */
public record BeerOrderLineDto(
        // Read only
        Integer id,
        Integer version,

        @NotNull(message = "Beer ID is required")
        Integer beerId,

        BeerDto beer,

        @NotNull(message = "Order quantity is required")
        @Positive(message = "Order quantity must be positive")
        Integer orderQuantity,

        @PositiveOrZero(message = "Quantity allocated cannot be negative")
        Integer quantityAllocated,

        // Enum status of the order line, CONFIRMED, ALLOCATED, SHIPPED, DELIVERED, CANCELLED
        @NotBlank(message = "Status is required")
        String status,

        // Read only
        LocalDateTime createdDate,
        LocalDateTime updatedDate
) {
}
