package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Command object for creating a new beer order shipment
 */
public record CreateBeerOrderShipmentCommand(
        @NotNull(message = "Shipment date is required")
        LocalDateTime shipmentDate,

        @NotBlank(message = "Carrier is required")
        String carrier,

        @NotBlank(message = "Tracking number is required")
        String trackingNumber,

        @NotNull(message = "Beer order ID is required")
        Integer beerOrderId
) {
}