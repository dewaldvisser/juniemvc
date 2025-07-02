package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;

import java.util.List;
import java.util.Optional;

/**
 * Service interface for Customer operations
 */
public interface CustomerService {

    /**
     * Get all customers
     * @return List of all customers
     */
    List<CustomerDto> getAllCustomers();

    /**
     * Get a customer by its ID
     * @param id the customer ID
     * @return Optional containing the customer if found
     */
    Optional<CustomerDto> getCustomerById(Integer id);

    /**
     * Get a customer by email address
     * @param email the email address
     * @return Optional containing the customer if found
     */
    Optional<CustomerDto> getCustomerByEmail(String email);

    /**
     * Create a new customer
     * @param command the create customer command
     * @return the created customer
     */
    CustomerDto createCustomer(CreateCustomerCommand command);

    /**
     * Update an existing customer
     * @param id the customer ID to update
     * @param command the update customer command
     * @return the updated customer
     */
    CustomerDto updateCustomer(Integer id, UpdateCustomerCommand command);

    /**
     * Delete a customer by its ID
     * @param id the customer ID to delete
     */
    void deleteCustomerById(Integer id);
}