package guru.springframework.juniemvc.exceptions;

/**
 * Exception thrown when a beer is not found in the system.
 */
public class BeerNotFoundException extends RuntimeException {

    public BeerNotFoundException(String message) {
        super(message);
    }

    public BeerNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public BeerNotFoundException(Integer beerId) {
        super("Beer not found with id: " + beerId);
    }
}