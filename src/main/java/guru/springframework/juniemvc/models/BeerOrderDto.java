package guru.springframework.juniemvc.models;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * DTO for BeerOrder entity
 */
public record BeerOrderDto(
        // Read only
        Integer id,
        Integer version,

        // Reference information from customer
        @NotBlank(message = "Customer reference is required")
        String customerRef,

        // Customer ID reference (foreign key)
        Integer customerId,

        @NotNull(message = "Payment amount is required")
        @Positive(message = "Payment amount must be positive")
        BigDecimal paymentAmount,

        // Enum status of the order, PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED
        @NotBlank(message = "Status is required")
        String status,

        // Read only
        LocalDateTime createdDate,
        LocalDateTime updatedDate,

        @Valid
        Set<BeerOrderLineDto> beerOrderLines,

        @Valid
        Set<BeerOrderShipmentDto> beerOrderShipments
) {
}
