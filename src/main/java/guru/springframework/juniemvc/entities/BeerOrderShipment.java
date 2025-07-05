package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

/**
 * Entity representing a beer order shipment
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class BeerOrderShipment extends BaseEntity {

    @Column(nullable = false)
    private LocalDateTime shipmentDate;

    @Column(nullable = false)
    private String carrier;

    @Column(nullable = false)
    private String trackingNumber;

    @ManyToOne
    @JoinColumn(name = "beer_order_id")
    private BeerOrder beerOrder;
}