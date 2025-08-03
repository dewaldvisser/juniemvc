package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderLine;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.InsufficientInventoryException;
import guru.springframework.juniemvc.exceptions.InvalidOrderStatusException;
import guru.springframework.juniemvc.mappers.BeerOrderMapper;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.repositories.BeerOrderRepository;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Implementation of BeerOrderService interface
 */
@Service
public class BeerOrderServiceImpl implements BeerOrderService {

    private final BeerOrderRepository beerOrderRepository;
    private final BeerRepository beerRepository;
    private final BeerOrderMapper beerOrderMapper;

    // Valid order statuses
    private static final Set<String> VALID_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"
    );

    // Valid order line statuses
    private static final Set<String> VALID_LINE_STATUSES = Set.of(
            "CONFIRMED", "ALLOCATED", "SHIPPED", "DELIVERED", "CANCELLED"
    );

    // Valid status transitions
    private static final Set<List<String>> VALID_TRANSITIONS = Set.of(
            Arrays.asList("PENDING", "CONFIRMED"),
            Arrays.asList("PENDING", "CANCELLED"),
            Arrays.asList("CONFIRMED", "SHIPPED"),
            Arrays.asList("CONFIRMED", "CANCELLED"),
            Arrays.asList("SHIPPED", "DELIVERED")
    );

    public BeerOrderServiceImpl(BeerOrderRepository beerOrderRepository,
                               BeerRepository beerRepository,
                               BeerOrderMapper beerOrderMapper) {
        this.beerOrderRepository = beerOrderRepository;
        this.beerRepository = beerRepository;
        this.beerOrderMapper = beerOrderMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeerOrderDto> getAllBeerOrders() {
        return beerOrderMapper.toDtoList(beerOrderRepository.findAllWithOrderLines());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BeerOrderDto> getBeerOrderById(Integer id) {
        BeerOrder beerOrder = beerOrderRepository.findByIdWithOrderLines(id);
        return beerOrder != null ? Optional.of(beerOrderMapper.toDto(beerOrder)) : Optional.empty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BeerOrderDto> getBeerOrdersByCustomerRef(String customerRef) {
        return beerOrderMapper.toDtoList(beerOrderRepository.findByCustomerRef(customerRef));
    }

    @Override
    @Transactional
    public BeerOrderDto createBeerOrder(CreateBeerOrderCommand command) {
        // Validate command
        validateCreateOrderCommand(command);

        // Create the order entity manually
        BeerOrder beerOrder = BeerOrder.builder()
                .customerRef(command.customerRef())
                .status("PENDING")
                .build();

        // Process order lines and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CreateBeerOrderLineCommand lineCommand : command.orderLines()) {
            // Validate beer exists and has sufficient inventory
            Beer beer = beerRepository.findById(lineCommand.beerId())
                    .orElseThrow(() -> new BeerNotFoundException(lineCommand.beerId()));

            // Check inventory availability
            if (beer.getQuantityOnHand() == null || beer.getQuantityOnHand() < lineCommand.orderQuantity()) {
                throw new InsufficientInventoryException(
                        lineCommand.beerId(), 
                        lineCommand.orderQuantity(), 
                        beer.getQuantityOnHand() != null ? beer.getQuantityOnHand() : 0
                );
            }

            // Create order line
            BeerOrderLine orderLine = BeerOrderLine.builder()
                    .beer(beer)
                    .orderQuantity(lineCommand.orderQuantity())
                    .quantityAllocated(0)
                    .status("PENDING")
                    .build();

            // Add to order
            beerOrder.addBeerOrderLine(orderLine);

            // Calculate line total and add to order total
            BigDecimal lineTotal = beer.getPrice().multiply(BigDecimal.valueOf(lineCommand.orderQuantity()));
            totalAmount = totalAmount.add(lineTotal);
        }

        // Set calculated payment amount
        beerOrder.setPaymentAmount(totalAmount);

        // Save the order
        BeerOrder savedOrder = beerOrderRepository.save(beerOrder);

        return beerOrderMapper.toDto(savedOrder);
    }

    @Override
    @Transactional
    public BeerOrderDto updateBeerOrderStatus(Integer id, String status) {
        // Validate status
        if (!StringUtils.hasText(status) || !VALID_STATUSES.contains(status.toUpperCase())) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        // Find the order
        BeerOrder beerOrder = beerOrderRepository.findById(id)
                .orElseThrow(() -> new BeerOrderNotFoundException(id));

        String normalizedStatus = status.toUpperCase();
        String currentStatus = beerOrder.getStatus();

        // Check if status transition is valid
        if (!isValidStatusTransition(currentStatus, normalizedStatus)) {
            throw new InvalidOrderStatusException(currentStatus, normalizedStatus);
        }

        // Update status
        beerOrder.setStatus(normalizedStatus);

        // Update order line statuses if needed
        updateOrderLineStatuses(beerOrder, normalizedStatus);

        // Save the updated order
        BeerOrder savedOrder = beerOrderRepository.save(beerOrder);

        return beerOrderMapper.toDto(savedOrder);
    }

    @Override
    @Transactional
    public void deleteBeerOrderById(Integer id) {
        if (!beerOrderRepository.existsById(id)) {
            throw new BeerOrderNotFoundException(id);
        }
        beerOrderRepository.deleteById(id);
    }

    /**
     * Validates the create order command
     * @param command the command to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateCreateOrderCommand(CreateBeerOrderCommand command) {
        if (!StringUtils.hasText(command.customerRef())) {
            throw new IllegalArgumentException("Customer reference cannot be empty");
        }

        if (command.orderLines() == null || command.orderLines().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one line item");
        }

        // Validate each order line
        for (CreateBeerOrderLineCommand lineCommand : command.orderLines()) {
            if (lineCommand.beerId() == null) {
                throw new IllegalArgumentException("Beer ID is required for order line");
            }
            if (lineCommand.orderQuantity() == null || lineCommand.orderQuantity() <= 0) {
                throw new IllegalArgumentException("Order quantity must be positive");
            }
        }
    }

    /**
     * Checks if a status transition is valid
     * @param currentStatus the current status
     * @param newStatus the new status
     * @return true if transition is valid
     */
    private boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus.equals(newStatus)) {
            return true; // Same status is always valid
        }

        return VALID_TRANSITIONS.contains(Arrays.asList(currentStatus, newStatus));
    }

    /**
     * Updates order line statuses based on order status
     * @param beerOrder the beer order
     * @param orderStatus the new order status
     */
    private void updateOrderLineStatuses(BeerOrder beerOrder, String orderStatus) {
        String lineStatus = switch (orderStatus) {
            case "CONFIRMED" -> "ALLOCATED";
            case "SHIPPED" -> "SHIPPED";
            case "DELIVERED" -> "DELIVERED";
            case "CANCELLED" -> "CANCELLED";
            default -> "PENDING";
        };

        beerOrder.getBeerOrderLines().forEach(line -> line.setStatus(lineStatus));
    }
}
