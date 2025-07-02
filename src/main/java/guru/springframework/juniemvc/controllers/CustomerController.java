package guru.springframework.juniemvc.controllers;

import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import guru.springframework.juniemvc.services.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Customer operations
 */
@RestController
@RequestMapping("/api/v1/customers")
class CustomerController {

    private final CustomerService customerService;

    CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    /**
     * Get all customers
     * @return List of all customers
     */
    @GetMapping
    ResponseEntity<List<CustomerDto>> getAllCustomers() {
        return new ResponseEntity<>(customerService.getAllCustomers(), HttpStatus.OK);
    }

    /**
     * Get a customer by its ID
     * @param id the customer ID
     * @return ResponseEntity with the customer if found, or NOT_FOUND status
     */
    @GetMapping("/{id}")
    ResponseEntity<CustomerDto> getCustomerById(@PathVariable Integer id) {
        return customerService.getCustomerById(id)
                .map(customerDto -> new ResponseEntity<>(customerDto, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Create a new customer
     * @param command the create customer command
     * @return ResponseEntity with the created customer and CREATED status
     */
    @PostMapping
    ResponseEntity<CustomerDto> createCustomer(@Valid @RequestBody CreateCustomerCommand command) {
        CustomerDto savedCustomerDto = customerService.createCustomer(command);
        return new ResponseEntity<>(savedCustomerDto, HttpStatus.CREATED);
    }

    /**
     * Update an existing customer
     * @param id the customer ID to update
     * @param command the update customer command
     * @return ResponseEntity with the updated customer if found, or NOT_FOUND status
     */
    @PutMapping("/{id}")
    ResponseEntity<CustomerDto> updateCustomer(@PathVariable Integer id, @Valid @RequestBody UpdateCustomerCommand command) {
        return customerService.getCustomerById(id)
                .map(existingCustomerDto -> {
                    CustomerDto updatedCustomerDto = customerService.updateCustomer(id, command);
                    return new ResponseEntity<>(updatedCustomerDto, HttpStatus.OK);
                })
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Delete a customer by its ID
     * @param id the customer ID to delete
     * @return ResponseEntity with NO_CONTENT status
     */
    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteCustomer(@PathVariable Integer id) {
        customerService.deleteCustomerById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}