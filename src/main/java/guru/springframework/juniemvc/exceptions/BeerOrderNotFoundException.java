package guru.springframework.juniemvc.exceptions;

/**
 * Exception thrown when a beer order is not found in the system.
 */
public class BeerOrderNotFoundException extends RuntimeException {

    public BeerOrderNotFoundException(String message) {
        super(message);
    }

    public BeerOrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public BeerOrderNotFoundException(Integer orderId) {
        super("Beer order not found with id: " + orderId);
    }
}