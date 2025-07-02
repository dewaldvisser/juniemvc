package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Customer;
import guru.springframework.juniemvc.exceptions.CustomerNotFoundException;
import guru.springframework.juniemvc.mappers.CustomerMapper;
import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import guru.springframework.juniemvc.repositories.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

/**
 * Implementation of CustomerService interface
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    public CustomerServiceImpl(CustomerRepository customerRepository, CustomerMapper customerMapper) {
        this.customerRepository = customerRepository;
        this.customerMapper = customerMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        return customerMapper.toDtoList(customerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerDto> getCustomerById(Integer id) {
        return customerRepository.findById(id)
                .map(customerMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerDto> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(customerMapper::toDto);
    }

    @Override
    @Transactional
    public CustomerDto createCustomer(CreateCustomerCommand command) {
        // Business logic validation
        validateCustomerCommand(command);

        Customer customer = customerMapper.toEntity(command);
        Customer savedCustomer = customerRepository.save(customer);
        return customerMapper.toDto(savedCustomer);
    }

    @Override
    @Transactional
    public CustomerDto updateCustomer(Integer id, UpdateCustomerCommand command) {
        // Business logic validation
        validateUpdateCustomerCommand(command);

        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));

        customerMapper.updateEntityFromCommand(command, existingCustomer);
        Customer savedCustomer = customerRepository.save(existingCustomer);
        return customerMapper.toDto(savedCustomer);
    }

    @Override
    @Transactional
    public void deleteCustomerById(Integer id) {
        if (!customerRepository.existsById(id)) {
            throw new CustomerNotFoundException(id);
        }
        customerRepository.deleteById(id);
    }

    /**
     * Validates create customer command for business rules
     * @param command the create customer command to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateCustomerCommand(CreateCustomerCommand command) {
        if (!StringUtils.hasText(command.name())) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }

        if (!StringUtils.hasText(command.addressLine1())) {
            throw new IllegalArgumentException("Address line 1 cannot be empty");
        }

        if (!StringUtils.hasText(command.city())) {
            throw new IllegalArgumentException("City cannot be empty");
        }

        if (!StringUtils.hasText(command.state())) {
            throw new IllegalArgumentException("State cannot be empty");
        }

        if (!StringUtils.hasText(command.postalCode())) {
            throw new IllegalArgumentException("Postal code cannot be empty");
        }

        // Check for duplicate email if provided
        if (StringUtils.hasText(command.email())) {
            Optional<Customer> existingCustomer = customerRepository.findByEmail(command.email());
            if (existingCustomer.isPresent()) {
                throw new IllegalArgumentException("Customer with email " + command.email() + " already exists");
            }
        }
    }

    /**
     * Validates update customer command for business rules
     * @param command the update customer command to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateUpdateCustomerCommand(UpdateCustomerCommand command) {
        if (!StringUtils.hasText(command.name())) {
            throw new IllegalArgumentException("Customer name cannot be empty");
        }

        if (!StringUtils.hasText(command.addressLine1())) {
            throw new IllegalArgumentException("Address line 1 cannot be empty");
        }

        if (!StringUtils.hasText(command.city())) {
            throw new IllegalArgumentException("City cannot be empty");
        }

        if (!StringUtils.hasText(command.state())) {
            throw new IllegalArgumentException("State cannot be empty");
        }

        if (!StringUtils.hasText(command.postalCode())) {
            throw new IllegalArgumentException("Postal code cannot be empty");
        }
    }
}