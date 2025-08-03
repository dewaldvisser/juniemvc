package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for Customer entity providing CRUD operations
 */
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    // Spring Data JPA will automatically implement basic CRUD operations
    
    /**
     * Find customer by email address
     * @param email the email address to search for
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByEmail(String email);
    
    /**
     * Find customer by name
     * @param name the name to search for
     * @return Optional containing the customer if found
     */
    Optional<Customer> findByName(String name);
}