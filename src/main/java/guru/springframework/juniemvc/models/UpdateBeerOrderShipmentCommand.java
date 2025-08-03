package guru.springframework.juniemvc.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * Command object for updating an existing beer order shipment
 */
public record UpdateBeerOrderShipmentCommand(
        @NotNull(message = "Shipment date is required")
        LocalDateTime shipmentDate,

        @NotBlank(message = "Carrier is required")
        String carrier,

        @NotBlank(message = "Tracking number is required")
        String trackingNumber
) {
}