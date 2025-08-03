package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing beer order shipments
 */
public interface BeerOrderShipmentService {

    /**
     * Get all beer order shipments
     * @return list of all beer order shipments
     */
    List<BeerOrderShipmentDto> getAllBeerOrderShipments();

    /**
     * Get beer order shipment by ID
     * @param id the shipment ID
     * @return optional beer order shipment
     */
    Optional<BeerOrderShipmentDto> getBeerOrderShipmentById(Integer id);

    /**
     * Get all shipments for a specific beer order
     * @param beerOrderId the beer order ID
     * @return list of shipments for the beer order
     */
    List<BeerOrderShipmentDto> getBeerOrderShipmentsByBeerOrderId(Integer beerOrderId);

    /**
     * Create a new beer order shipment
     * @param command the create command
     * @return the created beer order shipment
     */
    BeerOrderShipmentDto createBeerOrderShipment(CreateBeerOrderShipmentCommand command);

    /**
     * Update an existing beer order shipment
     * @param id the shipment ID
     * @param command the update command
     * @return the updated beer order shipment
     */
    BeerOrderShipmentDto updateBeerOrderShipment(Integer id, UpdateBeerOrderShipmentCommand command);

    /**
     * Delete a beer order shipment by ID
     * @param id the shipment ID
     */
    void deleteBeerOrderShipmentById(Integer id);
}