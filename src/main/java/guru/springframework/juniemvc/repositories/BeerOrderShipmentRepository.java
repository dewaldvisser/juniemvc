package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.BeerOrderShipment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BeerOrderShipment entity
 */
public interface BeerOrderShipmentRepository extends JpaRepository<BeerOrderShipment, Integer> {

    /**
     * Find all shipments by beer order ID
     * @param beerOrderId the beer order ID
     * @return list of shipments for the beer order
     */
    List<BeerOrderShipment> findByBeerOrderId(Integer beerOrderId);

    /**
     * Find shipment by tracking number
     * @param trackingNumber the tracking number
     * @return optional shipment
     */
    Optional<BeerOrderShipment> findByTrackingNumber(String trackingNumber);

    /**
     * Find all shipments by carrier
     * @param carrier the carrier name
     * @return list of shipments for the carrier
     */
    List<BeerOrderShipment> findByCarrier(String carrier);
}