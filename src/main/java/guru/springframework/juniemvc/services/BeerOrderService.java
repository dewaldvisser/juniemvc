package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for managing beer orders
 */
public interface BeerOrderService {

    /**
     * Get all beer orders
     * @return list of all beer orders
     */
    List<BeerOrderDto> getAllBeerOrders();

    /**
     * Get beer order by id
     * @param id the order id
     * @return optional beer order
     */
    Optional<BeerOrderDto> getBeerOrderById(Integer id);

    /**
     * Get beer orders by customer reference
     * @param customerRef the customer reference
     * @return list of beer orders for the customer
     */
    List<BeerOrderDto> getBeerOrdersByCustomerRef(String customerRef);

    /**
     * Create a new beer order
     * @param command the create beer order command
     * @return the created beer order
     */
    BeerOrderDto createBeerOrder(CreateBeerOrderCommand command);

    /**
     * Update beer order status
     * @param id the order id
     * @param status the new status
     * @return the updated beer order
     */
    BeerOrderDto updateBeerOrderStatus(Integer id, String status);

    /**
     * Delete beer order by id
     * @param id the order id
     */
    void deleteBeerOrderById(Integer id);
}