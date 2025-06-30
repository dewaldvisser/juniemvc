package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Command object for creating a new beer order line
 */
public record CreateBeerOrderLineCommand(
        @NotNull(message = "Beer ID is required")
        Integer beerId,
        
        @NotNull(message = "Order quantity is required")
        @Positive(message = "Order quantity must be positive")
        Integer orderQuantity
) {
}