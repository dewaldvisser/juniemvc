package guru.springframework.juniemvc.repositories;

import guru.springframework.juniemvc.entities.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class CustomerRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    CustomerRepository customerRepository;

    private Customer testCustomer1;
    private Customer testCustomer2;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        customerRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();

        // Create test data
        testCustomer1 = Customer.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .phoneNumber("555-1234")
                .addressLine1("123 Main St")
                .addressLine2("Apt 1")
                .city("Springfield")
                .state("IL")
                .postalCode("62701")
                .build();

        testCustomer2 = Customer.builder()
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .phoneNumber("555-5678")
                .addressLine1("456 Oak Ave")
                .city("Chicago")
                .state("IL")
                .postalCode("60601")
                .build();
    }

    @Test
    void testSaveCustomer() {
        // Given
        Customer customer = Customer.builder()
                .name("Test Customer")
                .email("test@example.com")
                .phoneNumber("555-0000")
                .addressLine1("789 Test St")
                .city("Test City")
                .state("TX")
                .postalCode("12345")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer).isNotNull();
        assertThat(savedCustomer.getId()).isNotNull();
        assertThat(savedCustomer.getName()).isEqualTo("Test Customer");
        assertThat(savedCustomer.getEmail()).isEqualTo("test@example.com");
        assertThat(savedCustomer.getCreatedDate()).isNotNull();
        assertThat(savedCustomer.getUpdatedDate()).isNotNull();
    }

    @Test
    void testGetCustomerById() {
        // Given
        Customer customer = Customer.builder()
                .name("Find Me")
                .email("findme@example.com")
                .addressLine1("123 Find St")
                .city("Find City")
                .state("CA")
                .postalCode("90210")
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // When
        Optional<Customer> fetchedCustomerOptional = customerRepository.findById(savedCustomer.getId());

        // Then
        assertThat(fetchedCustomerOptional).isPresent();
        Customer fetchedCustomer = fetchedCustomerOptional.get();
        assertThat(fetchedCustomer.getName()).isEqualTo("Find Me");
        assertThat(fetchedCustomer.getEmail()).isEqualTo("findme@example.com");
    }

    @Test
    void testUpdateCustomer() throws InterruptedException {
        // Given
        Customer customer = Customer.builder()
                .name("Original Name")
                .email("original@example.com")
                .addressLine1("123 Original St")
                .city("Original City")
                .state("NY")
                .postalCode("10001")
                .build();
        Customer savedCustomer = customerRepository.save(customer);
        entityManager.flush();
        LocalDateTime originalUpdateDate = savedCustomer.getUpdatedDate();

        // Small delay to ensure timestamp difference
        Thread.sleep(10);

        // When
        savedCustomer.setName("Updated Name");
        savedCustomer.setEmail("updated@example.com");
        Customer updatedCustomer = customerRepository.save(savedCustomer);
        entityManager.flush();

        // Then
        assertThat(updatedCustomer.getName()).isEqualTo("Updated Name");
        assertThat(updatedCustomer.getEmail()).isEqualTo("updated@example.com");
        assertThat(updatedCustomer.getUpdatedDate()).isAfter(originalUpdateDate);
    }

    @Test
    void testDeleteCustomer() {
        // Given
        Customer customer = Customer.builder()
                .name("Delete Me")
                .email("deleteme@example.com")
                .addressLine1("123 Delete St")
                .city("Delete City")
                .state("FL")
                .postalCode("33101")
                .build();
        Customer savedCustomer = customerRepository.save(customer);

        // When
        customerRepository.deleteById(savedCustomer.getId());

        // Then
        Optional<Customer> deletedCustomer = customerRepository.findById(savedCustomer.getId());
        assertThat(deletedCustomer).isEmpty();
    }

    @Test
    void testListCustomers() {
        // Given
        customerRepository.save(testCustomer1);
        customerRepository.save(testCustomer2);

        // When
        List<Customer> customers = customerRepository.findAll();

        // Then
        assertThat(customers).hasSize(2);
        assertThat(customers).extracting(Customer::getName)
                .containsExactlyInAnyOrder("John Doe", "Jane Smith");
    }

    @Test
    void testFindByEmail() {
        // Given
        customerRepository.save(testCustomer1);
        customerRepository.save(testCustomer2);

        // When
        Optional<Customer> foundCustomer = customerRepository.findByEmail("john.doe@example.com");

        // Then
        assertThat(foundCustomer).isPresent();
        assertThat(foundCustomer.get().getName()).isEqualTo("John Doe");
        assertThat(foundCustomer.get().getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void testFindByEmail_NotFound() {
        // Given
        customerRepository.save(testCustomer1);

        // When
        Optional<Customer> foundCustomer = customerRepository.findByEmail("nonexistent@example.com");

        // Then
        assertThat(foundCustomer).isEmpty();
    }

    @Test
    void testFindByName() {
        // Given
        customerRepository.save(testCustomer1);
        customerRepository.save(testCustomer2);

        // When
        Optional<Customer> foundCustomer = customerRepository.findByName("Jane Smith");

        // Then
        assertThat(foundCustomer).isPresent();
        assertThat(foundCustomer.get().getName()).isEqualTo("Jane Smith");
        assertThat(foundCustomer.get().getEmail()).isEqualTo("jane.smith@example.com");
    }

    @Test
    void testFindByName_NotFound() {
        // Given
        customerRepository.save(testCustomer1);

        // When
        Optional<Customer> foundCustomer = customerRepository.findByName("Nonexistent Person");

        // Then
        assertThat(foundCustomer).isEmpty();
    }

    @Test
    void testSaveCustomer_WithTimestamps_ShouldAutoGenerateTimestamps() {
        // Given
        Customer customer = Customer.builder()
                .name("Timestamp Test")
                .email("timestamp@example.com")
                .addressLine1("123 Time St")
                .city("Time City")
                .state("WA")
                .postalCode("98101")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer.getCreatedDate()).isNotNull();
        assertThat(savedCustomer.getUpdatedDate()).isNotNull();
        assertThat(savedCustomer.getCreatedDate()).isBeforeOrEqualTo(LocalDateTime.now());
        assertThat(savedCustomer.getUpdatedDate()).isBeforeOrEqualTo(LocalDateTime.now());
    }

    @Test
    void testUpdateCustomer_ShouldUpdateTimestampAndVersion() throws InterruptedException {
        // Given
        Customer customer = Customer.builder()
                .name("Version Test")
                .email("version@example.com")
                .addressLine1("123 Version St")
                .city("Version City")
                .state("OR")
                .postalCode("97201")
                .build();
        Customer savedCustomer = customerRepository.save(customer);
        entityManager.flush();
        Integer originalVersion = savedCustomer.getVersion();
        LocalDateTime originalUpdateDate = savedCustomer.getUpdatedDate();

        // Small delay to ensure timestamp difference
        Thread.sleep(10);

        // When
        savedCustomer.setName("Updated Version Test");
        Customer updatedCustomer = customerRepository.save(savedCustomer);
        entityManager.flush();

        // Then
        assertThat(updatedCustomer.getVersion()).isGreaterThan(originalVersion);
        assertThat(updatedCustomer.getUpdatedDate()).isAfter(originalUpdateDate);
    }

    @Test
    void testSaveCustomer_WithoutOptionalFields_ShouldSaveSuccessfully() {
        // Given
        Customer customer = Customer.builder()
                .name("Minimal Customer")
                .addressLine1("123 Minimal St")
                .city("Minimal City")
                .state("NV")
                .postalCode("89101")
                // email, phoneNumber, addressLine2 are null
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer).isNotNull();
        assertThat(savedCustomer.getId()).isNotNull();
        assertThat(savedCustomer.getName()).isEqualTo("Minimal Customer");
        assertThat(savedCustomer.getEmail()).isNull();
        assertThat(savedCustomer.getPhoneNumber()).isNull();
        assertThat(savedCustomer.getAddressLine2()).isNull();
    }

    @Test
    void testFindById_WithNonExistentId_ShouldReturnEmpty() {
        // When
        Optional<Customer> customer = customerRepository.findById(999);

        // Then
        assertThat(customer).isEmpty();
    }

    @Test
    void testExistsById_ShouldReturnCorrectResult() {
        // Given
        Customer savedCustomer = customerRepository.save(testCustomer1);

        // When & Then
        assertThat(customerRepository.existsById(savedCustomer.getId())).isTrue();
        assertThat(customerRepository.existsById(999)).isFalse();
    }

    @Test
    void testCount_ShouldReturnCorrectCount() {
        // Given
        customerRepository.save(testCustomer1);
        customerRepository.save(testCustomer2);

        // When
        long count = customerRepository.count();

        // Then
        assertThat(count).isEqualTo(2);
    }

    @Test
    void testDeleteAll_ShouldRemoveAllCustomers() {
        // Given
        customerRepository.save(testCustomer1);
        customerRepository.save(testCustomer2);

        // When
        customerRepository.deleteAll();

        // Then
        assertThat(customerRepository.count()).isEqualTo(0);
    }

    @Test
    void testSaveCustomer_WithLongStrings_ShouldHandleCorrectly() {
        // Given
        String longString = "A".repeat(255); // Maximum length for VARCHAR(255)
        Customer customer = Customer.builder()
                .name(longString)
                .email("long@example.com")
                .phoneNumber(longString)
                .addressLine1(longString)
                .addressLine2(longString)
                .city(longString)
                .state(longString)
                .postalCode(longString)
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer).isNotNull();
        assertThat(savedCustomer.getName()).hasSize(255);
        assertThat(savedCustomer.getPhoneNumber()).hasSize(255);
    }

    @Test
    void testSaveCustomer_WithSpecialCharacters_ShouldHandleCorrectly() {
        // Given
        Customer customer = Customer.builder()
                .name("José María O'Connor-Smith")
                .email("josé.maría@example.com")
                .phoneNumber("+1 (555) 123-4567")
                .addressLine1("123 Main St. #456")
                .addressLine2("Suite A & B")
                .city("São Paulo")
                .state("SP")
                .postalCode("01234-567")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);

        // Then
        assertThat(savedCustomer).isNotNull();
        assertThat(savedCustomer.getName()).isEqualTo("José María O'Connor-Smith");
        assertThat(savedCustomer.getEmail()).isEqualTo("josé.maría@example.com");
    }

    @Test
    void testDeleteById_WithNonExistentId_ShouldNotThrowException() {
        // When & Then - should not throw any exception
        customerRepository.deleteById(999);
        assertThat(customerRepository.count()).isEqualTo(0);
    }

    @Test
    void testOptimisticLocking_ShouldManageVersionCorrectly() {
        // Given
        Customer customer = Customer.builder()
                .name("Version Test")
                .email("version@example.com")
                .addressLine1("123 Version St")
                .city("Version City")
                .state("CO")
                .postalCode("80201")
                .build();
        Customer savedCustomer = customerRepository.save(customer);
        entityManager.flush();
        Integer originalVersion = savedCustomer.getVersion();

        // When
        savedCustomer.setName("Updated Name");
        Customer updatedCustomer = customerRepository.save(savedCustomer);
        entityManager.flush();

        // Then
        assertThat(updatedCustomer.getVersion()).isNotNull();
        assertThat(updatedCustomer.getVersion()).isGreaterThan(originalVersion);
    }

    @Test
    void testCustomerPersistence_ShouldMaintainDataIntegrity() {
        // Given
        Customer customer = Customer.builder()
                .name("Integrity Test")
                .email("integrity@example.com")
                .phoneNumber("555-9999")
                .addressLine1("123 Integrity St")
                .addressLine2("Unit 42")
                .city("Integrity City")
                .state("UT")
                .postalCode("84101")
                .build();

        // When
        Customer savedCustomer = customerRepository.save(customer);
        entityManager.flush();
        entityManager.clear();

        // Fetch from database again
        Optional<Customer> fetchedCustomer = customerRepository.findById(savedCustomer.getId());

        // Then
        assertThat(fetchedCustomer).isPresent();
        Customer customer1 = fetchedCustomer.get();
        assertThat(customer1.getName()).isEqualTo("Integrity Test");
        assertThat(customer1.getEmail()).isEqualTo("integrity@example.com");
        assertThat(customer1.getPhoneNumber()).isEqualTo("555-9999");
        assertThat(customer1.getAddressLine1()).isEqualTo("123 Integrity St");
        assertThat(customer1.getAddressLine2()).isEqualTo("Unit 42");
        assertThat(customer1.getCity()).isEqualTo("Integrity City");
        assertThat(customer1.getState()).isEqualTo("UT");
        assertThat(customer1.getPostalCode()).isEqualTo("84101");
        assertThat(customer1.getCreatedDate()).isNotNull();
        assertThat(customer1.getUpdatedDate()).isNotNull();
    }
}
