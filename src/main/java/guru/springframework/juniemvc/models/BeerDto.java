package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for Beer
 */
public record BeerDto(
        // Read only
        Integer id,
        Integer version,
        
        @NotBlank(message = "Beer name is required")
        String beerName,

        // Style of the beer, ALE, PALE ALE, IPA, etc
        @NotBlank(message = "Beer style is required")
        String beerStyle,

        // Universal Product Code, a 13-digit number assigned to each unique beer product by the Federal Bar Association
        @NotBlank(message = "UPC is required")
        String upc,
        
        @NotNull(message = "Quantity on hand is required")
        @PositiveOrZero(message = "Quantity on hand must be zero or greater")
        Integer quantityOnHand,
        
        @NotNull(message = "Price is required")
        @Positive(message = "Price must be greater than zero")
        BigDecimal price,

        // Read only
        LocalDateTime createdDate,
        LocalDateTime updateDate
) {
}