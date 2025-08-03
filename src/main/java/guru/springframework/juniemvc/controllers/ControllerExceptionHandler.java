package guru.springframework.juniemvc.controllers;

import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderShipmentNotFoundException;
import guru.springframework.juniemvc.exceptions.CustomerNotFoundException;
import guru.springframework.juniemvc.exceptions.InsufficientInventoryException;
import guru.springframework.juniemvc.exceptions.InvalidOrderStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for controllers
 */
@ControllerAdvice
public class ControllerExceptionHandler {

    /**
     * Handle BeerNotFoundException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(BeerNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBeerNotFoundException(BeerNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Beer Not Found");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/beer-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    /**
     * Handle BeerOrderNotFoundException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(BeerOrderNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBeerOrderNotFoundException(BeerOrderNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Beer Order Not Found");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/beer-order-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    /**
     * Handle BeerOrderShipmentNotFoundException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(BeerOrderShipmentNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBeerOrderShipmentNotFoundException(BeerOrderShipmentNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Beer Order Shipment Not Found");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/beer-order-shipment-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    /**
     * Handle CustomerNotFoundException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleCustomerNotFoundException(CustomerNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Customer Not Found");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/customer-not-found"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    /**
     * Handle InsufficientInventoryException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(InsufficientInventoryException.class)
    public ResponseEntity<ProblemDetail> handleInsufficientInventoryException(InsufficientInventoryException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Insufficient Inventory");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/insufficient-inventory"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle InvalidOrderStatusException
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(InvalidOrderStatusException.class)
    public ResponseEntity<ProblemDetail> handleInvalidOrderStatusException(InvalidOrderStatusException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Invalid Order Status");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/invalid-order-status"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle validation errors using ProblemDetail format
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail containing validation errors
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidationExceptions(MethodArgumentNotValidException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, 
                "Validation failed for one or more fields"
        );
        problemDetail.setTitle("Validation Error");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/validation-error"));
        problemDetail.setProperty("timestamp", Instant.now());

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        problemDetail.setProperty("validationErrors", errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle HttpMessageNotReadableException (JSON parsing errors)
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, 
                "Invalid JSON format or malformed request body"
        );
        problemDetail.setTitle("Malformed Request");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/malformed-request"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle IllegalArgumentException (business logic validation errors)
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgumentException(IllegalArgumentException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Business Logic Validation Error");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/business-validation-error"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    /**
     * Handle general exceptions
     * @param ex the exception
     * @return ResponseEntity with ProblemDetail
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneralException(Exception ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR, 
                "An unexpected error occurred"
        );
        problemDetail.setTitle("Internal Server Error");
        problemDetail.setType(URI.create("https://api.juniemvc.com/problems/internal-error"));
        problemDetail.setProperty("timestamp", Instant.now());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problemDetail);
    }
}
