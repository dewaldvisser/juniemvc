package guru.springframework.juniemvc.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a beer order
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
public class BeerOrder extends BaseEntity {

    @Column(nullable = false)
    private String customerRef;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal paymentAmount;

    @Column(nullable = false)
    private String status;

    @OneToMany(mappedBy = "beerOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private Set<BeerOrderLine> beerOrderLines = new HashSet<>();

    @OneToMany(mappedBy = "beerOrder", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private Set<BeerOrderShipment> beerOrderShipments = new HashSet<>();

    /**
     * Convenience method to add a beer order line
     * @param beerOrderLine the beer order line to add
     */
    public void addBeerOrderLine(BeerOrderLine beerOrderLine) {
        beerOrderLines.add(beerOrderLine);
        beerOrderLine.setBeerOrder(this);
    }

    /**
     * Convenience method to remove a beer order line
     * @param beerOrderLine the beer order line to remove
     */
    public void removeBeerOrderLine(BeerOrderLine beerOrderLine) {
        beerOrderLines.remove(beerOrderLine);
        beerOrderLine.setBeerOrder(null);
    }

    /**
     * Convenience method to add a beer order shipment
     * @param beerOrderShipment the beer order shipment to add
     */
    public void addBeerOrderShipment(BeerOrderShipment beerOrderShipment) {
        beerOrderShipments.add(beerOrderShipment);
        beerOrderShipment.setBeerOrder(this);
    }

    /**
     * Convenience method to remove a beer order shipment
     * @param beerOrderShipment the beer order shipment to remove
     */
    public void removeBeerOrderShipment(BeerOrderShipment beerOrderShipment) {
        beerOrderShipments.remove(beerOrderShipment);
        beerOrderShipment.setBeerOrder(null);
    }
}
