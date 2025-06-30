package guru.springframework.juniemvc.controllers;

import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.services.BeerOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST controller for managing beer orders
 */
@RestController
@RequestMapping("/api/v1/beer-orders")
public class BeerOrderController {

    private final BeerOrderService beerOrderService;

    public BeerOrderController(BeerOrderService beerOrderService) {
        this.beerOrderService = beerOrderService;
    }

    /**
     * Get all beer orders or filter by customer reference
     * @param customerRef optional customer reference filter
     * @return list of beer orders
     */
    @GetMapping
    ResponseEntity<List<BeerOrderDto>> getAllBeerOrders(
            @RequestParam(required = false) String customerRef) {
        
        List<BeerOrderDto> orders;
        if (customerRef != null && !customerRef.trim().isEmpty()) {
            orders = beerOrderService.getBeerOrdersByCustomerRef(customerRef.trim());
        } else {
            orders = beerOrderService.getAllBeerOrders();
        }
        
        return ResponseEntity.ok(orders);
    }

    /**
     * Get beer order by id
     * @param id the order id
     * @return beer order if found
     */
    @GetMapping("/{id}")
    ResponseEntity<BeerOrderDto> getBeerOrderById(@PathVariable Integer id) {
        Optional<BeerOrderDto> beerOrder = beerOrderService.getBeerOrderById(id);
        
        return beerOrder.map(order -> ResponseEntity.ok(order))
                       .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Create a new beer order
     * @param command the create beer order command
     * @return the created beer order
     */
    @PostMapping
    ResponseEntity<BeerOrderDto> createBeerOrder(@Valid @RequestBody CreateBeerOrderCommand command) {
        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdOrder);
    }

    /**
     * Update beer order status
     * @param id the order id
     * @param statusRequest the status update request
     * @return the updated beer order
     */
    @PutMapping("/{id}/status")
    ResponseEntity<BeerOrderDto> updateBeerOrderStatus(
            @PathVariable Integer id,
            @Valid @RequestBody StatusUpdateRequest statusRequest) {
        
        BeerOrderDto updatedOrder = beerOrderService.updateBeerOrderStatus(id, statusRequest.status());
        return ResponseEntity.ok(updatedOrder);
    }

    /**
     * Delete beer order by id
     * @param id the order id
     * @return no content response
     */
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteBeerOrder(@PathVariable Integer id) {
        beerOrderService.deleteBeerOrderById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Request record for status updates
     */
    public record StatusUpdateRequest(
            @jakarta.validation.constraints.NotBlank(message = "Status is required")
            String status
    ) {}
}