package guru.springframework.juniemvc.exceptions;

/**
 * Exception thrown when a beer order shipment is not found
 */
public class BeerOrderShipmentNotFoundException extends RuntimeException {

    public BeerOrderShipmentNotFoundException(String message) {
        super(message);
    }

    public BeerOrderShipmentNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public static BeerOrderShipmentNotFoundException byId(Integer id) {
        return new BeerOrderShipmentNotFoundException("Beer order shipment with id " + id + " not found");
    }
}