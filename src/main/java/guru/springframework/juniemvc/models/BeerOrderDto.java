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
        Integer id,
        Integer version,
        
        @NotBlank(message = "Customer reference is required")
        String customerRef,
        
        @NotNull(message = "Payment amount is required")
        @Positive(message = "Payment amount must be positive")
        BigDecimal paymentAmount,
        
        @NotBlank(message = "Status is required")
        String status,
        
        LocalDateTime createdDate,
        LocalDateTime updateDate,
        
        @Valid
        Set<BeerOrderLineDto> beerOrderLines
) {
}