package guru.springframework.juniemvc.controllers;

import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.services.BeerOrderShipmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing beer order shipments
 */
@RestController
@RequestMapping("/api/v1/beer-order-shipments")
class BeerOrderShipmentController {

    private final BeerOrderShipmentService beerOrderShipmentService;

    BeerOrderShipmentController(BeerOrderShipmentService beerOrderShipmentService) {
        this.beerOrderShipmentService = beerOrderShipmentService;
    }

    /**
     * Get all beer order shipments or filter by beer order ID
     * @param beerOrderId optional beer order ID filter
     * @return list of beer order shipments
     */
    @GetMapping
    ResponseEntity<List<BeerOrderShipmentDto>> getAllBeerOrderShipments(
            @RequestParam(required = false) Integer beerOrderId) {
        
        List<BeerOrderShipmentDto> shipments;
        if (beerOrderId != null) {
            shipments = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(beerOrderId);
        } else {
            shipments = beerOrderShipmentService.getAllBeerOrderShipments();
        }
        
        return ResponseEntity.ok(shipments);
    }

    /**
     * Get beer order shipment by ID
     * @param id the shipment ID
     * @return beer order shipment if found
     */
    @GetMapping("/{id}")
    ResponseEntity<BeerOrderShipmentDto> getBeerOrderShipmentById(@PathVariable Integer id) {
        Optional<BeerOrderShipmentDto> shipment = beerOrderShipmentService.getBeerOrderShipmentById(id);
        
        return shipment.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new beer order shipment
     * @param command the create command
     * @return the created beer order shipment
     */
    @PostMapping
    ResponseEntity<BeerOrderShipmentDto> createBeerOrderShipment(@Valid @RequestBody CreateBeerOrderShipmentCommand command) {
        BeerOrderShipmentDto createdShipment = beerOrderShipmentService.createBeerOrderShipment(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdShipment);
    }

    /**
     * Update an existing beer order shipment
     * @param id the shipment ID
     * @param command the update command
     * @return the updated beer order shipment
     */
    @PutMapping("/{id}")
    ResponseEntity<BeerOrderShipmentDto> updateBeerOrderShipment(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateBeerOrderShipmentCommand command) {
        
        BeerOrderShipmentDto updatedShipment = beerOrderShipmentService.updateBeerOrderShipment(id, command);
        return ResponseEntity.ok(updatedShipment);
    }

    /**
     * Delete a beer order shipment by ID
     * @param id the shipment ID
     * @return no content response
     */
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteBeerOrderShipment(@PathVariable Integer id) {
        beerOrderShipmentService.deleteBeerOrderShipmentById(id);
        return ResponseEntity.noContent().build();
    }
}