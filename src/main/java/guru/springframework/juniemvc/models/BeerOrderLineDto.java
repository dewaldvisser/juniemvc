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
        
        @NotBlank(message = "Status is required")
        String status,
        
        LocalDateTime createdDate,
        LocalDateTime updateDate
) {
}