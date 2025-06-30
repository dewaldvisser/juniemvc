package guru.springframework.juniemvc.exceptions;

/**
 * Exception thrown when there is insufficient inventory to fulfill an order.
 */
public class InsufficientInventoryException extends RuntimeException {

    public InsufficientInventoryException(String message) {
        super(message);
    }

    public InsufficientInventoryException(String message, Throwable cause) {
        super(message, cause);
    }

    public InsufficientInventoryException(Integer beerId, Integer requested, Integer available) {
        super(String.format("Insufficient inventory for beer ID %d. Requested: %d, Available: %d", 
                beerId, requested, available));
    }
}