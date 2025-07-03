package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Customer;
import guru.springframework.juniemvc.exceptions.CustomerNotFoundException;
import guru.springframework.juniemvc.mappers.CustomerMapper;
import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import guru.springframework.juniemvc.repositories.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    CustomerRepository customerRepository;

    @Mock
    CustomerMapper customerMapper;

    @InjectMocks
    CustomerServiceImpl customerService;

    Customer testCustomer;
    Customer testCustomer2;
    List<Customer> testCustomers;

    CustomerDto testCustomerDto;
    CustomerDto testCustomerDto2;
    List<CustomerDto> testCustomerDtos;

    CreateCustomerCommand testCreateCommand;
    UpdateCustomerCommand testUpdateCommand;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();

        // Set up test entities
        testCustomer = Customer.builder()
                .id(1)
                .version(1)
                .name("John Doe")
                .email("john.doe@example.com")
                .phoneNumber("555-1234")
                .addressLine1("123 Main St")
                .addressLine2("Apt 1")
                .city("Springfield")
                .state("IL")
                .postalCode("62701")
                .createdDate(now)
                .updatedDate(now)
                .beerOrders(new HashSet<>())
                .build();

        testCustomer2 = Customer.builder()
                .id(2)
                .version(1)
                .name("Jane Smith")
                .email("jane.smith@example.com")
                .phoneNumber("555-5678")
                .addressLine1("456 Oak Ave")
                .city("Chicago")
                .state("IL")
                .postalCode("60601")
                .createdDate(now)
                .updatedDate(now)
                .beerOrders(new HashSet<>())
                .build();

        testCustomers = Arrays.asList(testCustomer, testCustomer2);

        // Set up test DTOs
        testCustomerDto = new CustomerDto(
                1,
                1,
                "John Doe",
                "john.doe@example.com",
                "555-1234",
                "123 Main St",
                "Apt 1",
                "Springfield",
                "IL",
                "62701",
                now,
                now
        );

        testCustomerDto2 = new CustomerDto(
                2,
                1,
                "Jane Smith",
                "jane.smith@example.com",
                "555-5678",
                "456 Oak Ave",
                null,
                "Chicago",
                "IL",
                "60601",
                now,
                now
        );

        testCustomerDtos = Arrays.asList(testCustomerDto, testCustomerDto2);

        // Set up test commands
        testCreateCommand = new CreateCustomerCommand(
                "Bob Johnson",
                "bob.johnson@example.com",
                "555-9999",
                "789 Pine St",
                "Unit 3",
                "Denver",
                "CO",
                "80201"
        );

        testUpdateCommand = new UpdateCustomerCommand(
                "John Doe Updated",
                "john.updated@example.com",
                "555-1111",
                "123 Updated St",
                "Apt 2",
                "Updated City",
                "CA",
                "90210"
        );
    }

    @Test
    void testGetAllCustomers() {
        // Given
        given(customerRepository.findAll()).willReturn(testCustomers);
        given(customerMapper.toDtoList(testCustomers)).willReturn(testCustomerDtos);

        // When
        List<CustomerDto> customerDtos = customerService.getAllCustomers();

        // Then
        assertThat(customerDtos).hasSize(2);
        assertThat(customerDtos.get(0).name()).isEqualTo("John Doe");
        assertThat(customerDtos.get(1).name()).isEqualTo("Jane Smith");
        verify(customerRepository, times(1)).findAll();
        verify(customerMapper, times(1)).toDtoList(testCustomers);
    }

    @Test
    void testGetCustomerById() {
        // Given
        given(customerRepository.findById(1)).willReturn(Optional.of(testCustomer));
        given(customerMapper.toDto(testCustomer)).willReturn(testCustomerDto);

        // When
        Optional<CustomerDto> customerDtoOptional = customerService.getCustomerById(1);

        // Then
        assertThat(customerDtoOptional).isPresent();
        assertThat(customerDtoOptional.get().id()).isEqualTo(1);
        assertThat(customerDtoOptional.get().name()).isEqualTo("John Doe");
        verify(customerRepository, times(1)).findById(1);
        verify(customerMapper, times(1)).toDto(testCustomer);
    }

    @Test
    void testGetCustomerByIdNotFound() {
        // Given
        given(customerRepository.findById(999)).willReturn(Optional.empty());

        // When
        Optional<CustomerDto> customerDtoOptional = customerService.getCustomerById(999);

        // Then
        assertThat(customerDtoOptional).isEmpty();
        verify(customerRepository, times(1)).findById(999);
        verify(customerMapper, times(0)).toDto(any(Customer.class));
    }

    @Test
    void testGetCustomerByEmail() {
        // Given
        given(customerRepository.findByEmail("john.doe@example.com")).willReturn(Optional.of(testCustomer));
        given(customerMapper.toDto(testCustomer)).willReturn(testCustomerDto);

        // When
        Optional<CustomerDto> customerDtoOptional = customerService.getCustomerByEmail("john.doe@example.com");

        // Then
        assertThat(customerDtoOptional).isPresent();
        assertThat(customerDtoOptional.get().email()).isEqualTo("john.doe@example.com");
        verify(customerRepository, times(1)).findByEmail("john.doe@example.com");
        verify(customerMapper, times(1)).toDto(testCustomer);
    }

    @Test
    void testGetCustomerByEmailNotFound() {
        // Given
        given(customerRepository.findByEmail("nonexistent@example.com")).willReturn(Optional.empty());

        // When
        Optional<CustomerDto> customerDtoOptional = customerService.getCustomerByEmail("nonexistent@example.com");

        // Then
        assertThat(customerDtoOptional).isEmpty();
        verify(customerRepository, times(1)).findByEmail("nonexistent@example.com");
        verify(customerMapper, times(0)).toDto(any(Customer.class));
    }

    @Test
    void testCreateCustomer() {
        // Given
        Customer newCustomer = Customer.builder()
                .name("Bob Johnson")
                .email("bob.johnson@example.com")
                .phoneNumber("555-9999")
                .addressLine1("789 Pine St")
                .addressLine2("Unit 3")
                .city("Denver")
                .state("CO")
                .postalCode("80201")
                .beerOrders(new HashSet<>())
                .build();

        Customer savedCustomer = Customer.builder()
                .id(3)
                .version(1)
                .name("Bob Johnson")
                .email("bob.johnson@example.com")
                .phoneNumber("555-9999")
                .addressLine1("789 Pine St")
                .addressLine2("Unit 3")
                .city("Denver")
                .state("CO")
                .postalCode("80201")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrders(new HashSet<>())
                .build();

        CustomerDto savedCustomerDto = new CustomerDto(
                3,
                1,
                "Bob Johnson",
                "bob.johnson@example.com",
                "555-9999",
                "789 Pine St",
                "Unit 3",
                "Denver",
                "CO",
                "80201",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        given(customerMapper.toEntity(testCreateCommand)).willReturn(newCustomer);
        given(customerRepository.save(newCustomer)).willReturn(savedCustomer);
        given(customerMapper.toDto(savedCustomer)).willReturn(savedCustomerDto);
        given(customerRepository.findByEmail("bob.johnson@example.com")).willReturn(Optional.empty());

        // When
        CustomerDto result = customerService.createCustomer(testCreateCommand);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Bob Johnson");
        assertThat(result.email()).isEqualTo("bob.johnson@example.com");
        verify(customerMapper, times(1)).toEntity(testCreateCommand);
        verify(customerRepository, times(1)).save(newCustomer);
        verify(customerMapper, times(1)).toDto(savedCustomer);
    }

    @Test
    void testUpdateCustomer() {
        // Given
        Customer updatedCustomer = Customer.builder()
                .id(1)
                .version(2)
                .name("John Doe Updated")
                .email("john.updated@example.com")
                .phoneNumber("555-1111")
                .addressLine1("123 Updated St")
                .addressLine2("Apt 2")
                .city("Updated City")
                .state("CA")
                .postalCode("90210")
                .createdDate(testCustomer.getCreatedDate())
                .updatedDate(LocalDateTime.now())
                .beerOrders(new HashSet<>())
                .build();

        CustomerDto updatedCustomerDto = new CustomerDto(
                1,
                2,
                "John Doe Updated",
                "john.updated@example.com",
                "555-1111",
                "123 Updated St",
                "Apt 2",
                "Updated City",
                "CA",
                "90210",
                testCustomer.getCreatedDate(),
                LocalDateTime.now()
        );

        given(customerRepository.findById(1)).willReturn(Optional.of(testCustomer));
        given(customerRepository.save(testCustomer)).willReturn(updatedCustomer);
        given(customerMapper.toDto(updatedCustomer)).willReturn(updatedCustomerDto);

        // When
        CustomerDto result = customerService.updateCustomer(1, testUpdateCommand);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("John Doe Updated");
        assertThat(result.email()).isEqualTo("john.updated@example.com");
        verify(customerRepository, times(1)).findById(1);
        verify(customerMapper, times(1)).updateEntityFromCommand(testUpdateCommand, testCustomer);
        verify(customerRepository, times(1)).save(testCustomer);
        verify(customerMapper, times(1)).toDto(updatedCustomer);
    }

    @Test
    void testUpdateCustomerNotFound() {
        // Given
        given(customerRepository.findById(999)).willReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> customerService.updateCustomer(999, testUpdateCommand))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found with id: 999");

        verify(customerRepository, times(1)).findById(999);
        verify(customerMapper, times(0)).updateEntityFromCommand(any(), any());
        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testDeleteCustomerById() {
        // Given
        given(customerRepository.existsById(1)).willReturn(true);

        // When
        customerService.deleteCustomerById(1);

        // Then
        verify(customerRepository, times(1)).existsById(1);
        verify(customerRepository, times(1)).deleteById(1);
    }

    @Test
    void testDeleteCustomerByIdNotFound() {
        // Given
        given(customerRepository.existsById(999)).willReturn(false);

        // When & Then
        assertThatThrownBy(() -> customerService.deleteCustomerById(999))
                .isInstanceOf(CustomerNotFoundException.class)
                .hasMessageContaining("Customer not found with id: 999");

        verify(customerRepository, times(1)).existsById(999);
        verify(customerRepository, times(0)).deleteById(any());
    }

    @Test
    void testCreateCustomer_WithEmptyName_ShouldThrowException() {
        // Given
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "", // Empty name
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Customer name cannot be empty");

        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithEmptyAddressLine1_ShouldThrowException() {
        // Given
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-1234",
                "", // Empty address line 1
                null,
                "Test City",
                "TX",
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Address line 1 cannot be empty");

        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithEmptyCity_ShouldThrowException() {
        // Given
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "", // Empty city
                "TX",
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("City cannot be empty");

        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithEmptyState_ShouldThrowException() {
        // Given
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "", // Empty state
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("State cannot be empty");

        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithEmptyPostalCode_ShouldThrowException() {
        // Given
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "" // Empty postal code
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Postal code cannot be empty");

        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithDuplicateEmail_ShouldThrowException() {
        // Given
        given(customerRepository.findByEmail("john.doe@example.com")).willReturn(Optional.of(testCustomer));

        CreateCustomerCommand duplicateEmailCommand = new CreateCustomerCommand(
                "Another Customer",
                "john.doe@example.com", // Duplicate email
                "555-9999",
                "789 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.createCustomer(duplicateEmailCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Customer with email john.doe@example.com already exists");

        verify(customerRepository, times(1)).findByEmail("john.doe@example.com");
        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testUpdateCustomer_WithEmptyName_ShouldThrowException() {
        // Given
        UpdateCustomerCommand invalidCommand = new UpdateCustomerCommand(
                "", // Empty name
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        // When & Then
        assertThatThrownBy(() -> customerService.updateCustomer(1, invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Customer name cannot be empty");

        // Validation happens before repository call, so no interactions expected
        verify(customerRepository, times(0)).findById(any());
        verify(customerRepository, times(0)).save(any());
    }

    @Test
    void testCreateCustomer_WithNullEmail_ShouldSucceed() {
        // Given
        CreateCustomerCommand commandWithNullEmail = new CreateCustomerCommand(
                "Test Customer",
                null, // Null email is allowed
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        Customer newCustomer = Customer.builder()
                .name("Test Customer")
                .email(null)
                .phoneNumber("555-1234")
                .addressLine1("123 Test St")
                .city("Test City")
                .state("TX")
                .postalCode("12345")
                .beerOrders(new HashSet<>())
                .build();

        Customer savedCustomer = Customer.builder()
                .id(3)
                .version(1)
                .name("Test Customer")
                .email(null)
                .phoneNumber("555-1234")
                .addressLine1("123 Test St")
                .city("Test City")
                .state("TX")
                .postalCode("12345")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrders(new HashSet<>())
                .build();

        CustomerDto savedCustomerDto = new CustomerDto(
                3,
                1,
                "Test Customer",
                null,
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        given(customerMapper.toEntity(commandWithNullEmail)).willReturn(newCustomer);
        given(customerRepository.save(newCustomer)).willReturn(savedCustomer);
        given(customerMapper.toDto(savedCustomer)).willReturn(savedCustomerDto);

        // When
        CustomerDto result = customerService.createCustomer(commandWithNullEmail);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.name()).isEqualTo("Test Customer");
        assertThat(result.email()).isNull();
        verify(customerRepository, times(1)).save(newCustomer);
    }
}
