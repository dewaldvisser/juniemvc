package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.Customer;
import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for CustomerMapper
 */
@SpringBootTest
class CustomerMapperTest {

    @Autowired
    private CustomerMapper customerMapper;

    @Test
    void toDto_ShouldMapEntityToDto() {
        // Given
        Customer entity = Customer.builder()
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
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrders(new HashSet<>())
                .build();

        // When
        CustomerDto dto = customerMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.version()).isEqualTo(entity.getVersion());
        assertThat(dto.name()).isEqualTo(entity.getName());
        assertThat(dto.email()).isEqualTo(entity.getEmail());
        assertThat(dto.phoneNumber()).isEqualTo(entity.getPhoneNumber());
        assertThat(dto.addressLine1()).isEqualTo(entity.getAddressLine1());
        assertThat(dto.addressLine2()).isEqualTo(entity.getAddressLine2());
        assertThat(dto.city()).isEqualTo(entity.getCity());
        assertThat(dto.state()).isEqualTo(entity.getState());
        assertThat(dto.postalCode()).isEqualTo(entity.getPostalCode());
        assertThat(dto.createdDate()).isEqualTo(entity.getCreatedDate());
        assertThat(dto.updatedDate()).isEqualTo(entity.getUpdatedDate());
    }

    @Test
    void toEntity_ShouldMapDtoToEntity() {
        // Given
        CustomerDto dto = new CustomerDto(
                1,
                1,
                "Jane Smith",
                "jane.smith@example.com",
                "555-5678",
                "456 Oak Ave",
                "Suite 2",
                "Chicago",
                "IL",
                "60601",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // When
        Customer entity = customerMapper.toEntity(dto);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getName()).isEqualTo(dto.name());
        assertThat(entity.getEmail()).isEqualTo(dto.email());
        assertThat(entity.getPhoneNumber()).isEqualTo(dto.phoneNumber());
        assertThat(entity.getAddressLine1()).isEqualTo(dto.addressLine1());
        assertThat(entity.getAddressLine2()).isEqualTo(dto.addressLine2());
        assertThat(entity.getCity()).isEqualTo(dto.city());
        assertThat(entity.getState()).isEqualTo(dto.state());
        assertThat(entity.getPostalCode()).isEqualTo(dto.postalCode());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrders()).isNotNull(); // Should be initialized as empty collection
    }

    @Test
    void toEntity_FromCreateCommand_ShouldMapCommandToEntity() {
        // Given
        CreateCustomerCommand command = new CreateCustomerCommand(
                "Bob Johnson",
                "bob.johnson@example.com",
                "555-9999",
                "789 Pine St",
                "Unit 3",
                "Denver",
                "CO",
                "80201"
        );

        // When
        Customer entity = customerMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getName()).isEqualTo(command.name());
        assertThat(entity.getEmail()).isEqualTo(command.email());
        assertThat(entity.getPhoneNumber()).isEqualTo(command.phoneNumber());
        assertThat(entity.getAddressLine1()).isEqualTo(command.addressLine1());
        assertThat(entity.getAddressLine2()).isEqualTo(command.addressLine2());
        assertThat(entity.getCity()).isEqualTo(command.city());
        assertThat(entity.getState()).isEqualTo(command.state());
        assertThat(entity.getPostalCode()).isEqualTo(command.postalCode());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrders()).isNotNull(); // Should be initialized as empty collection
    }

    @Test
    void toEntity_FromUpdateCommand_ShouldMapCommandToEntity() {
        // Given
        UpdateCustomerCommand command = new UpdateCustomerCommand(
                "Alice Brown",
                "alice.brown@example.com",
                "555-7777",
                "321 Elm St",
                "Floor 2",
                "Seattle",
                "WA",
                "98101"
        );

        // When
        Customer entity = customerMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getName()).isEqualTo(command.name());
        assertThat(entity.getEmail()).isEqualTo(command.email());
        assertThat(entity.getPhoneNumber()).isEqualTo(command.phoneNumber());
        assertThat(entity.getAddressLine1()).isEqualTo(command.addressLine1());
        assertThat(entity.getAddressLine2()).isEqualTo(command.addressLine2());
        assertThat(entity.getCity()).isEqualTo(command.city());
        assertThat(entity.getState()).isEqualTo(command.state());
        assertThat(entity.getPostalCode()).isEqualTo(command.postalCode());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrders()).isNotNull(); // Should be initialized as empty collection
    }

    @Test
    void toDtoList_ShouldMapEntityListToDtoList() {
        // Given
        Customer entity1 = Customer.builder()
                .id(1)
                .name("Customer One")
                .email("one@example.com")
                .addressLine1("123 First St")
                .city("First City")
                .state("CA")
                .postalCode("90210")
                .beerOrders(new HashSet<>())
                .build();

        Customer entity2 = Customer.builder()
                .id(2)
                .name("Customer Two")
                .email("two@example.com")
                .addressLine1("456 Second St")
                .city("Second City")
                .state("NY")
                .postalCode("10001")
                .beerOrders(new HashSet<>())
                .build();

        List<Customer> entities = List.of(entity1, entity2);

        // When
        List<CustomerDto> dtos = customerMapper.toDtoList(entities);

        // Then
        assertThat(dtos).hasSize(2);

        CustomerDto dto1 = dtos.getFirst();
        assertThat(dto1.id()).isEqualTo(entity1.getId());
        assertThat(dto1.name()).isEqualTo(entity1.getName());
        assertThat(dto1.email()).isEqualTo(entity1.getEmail());

        CustomerDto dto2 = dtos.get(1);
        assertThat(dto2.id()).isEqualTo(entity2.getId());
        assertThat(dto2.name()).isEqualTo(entity2.getName());
        assertThat(dto2.email()).isEqualTo(entity2.getEmail());
    }

    @Test
    void updateEntityFromCommand_ShouldUpdateExistingEntity() {
        // Given
        Customer existingEntity = Customer.builder()
                .id(1)
                .version(1)
                .name("Original Name")
                .email("original@example.com")
                .phoneNumber("555-0000")
                .addressLine1("123 Original St")
                .addressLine2("Apt 1")
                .city("Original City")
                .state("TX")
                .postalCode("12345")
                .createdDate(LocalDateTime.now().minusDays(1))
                .updatedDate(LocalDateTime.now().minusDays(1))
                .beerOrders(new HashSet<>())
                .build();

        UpdateCustomerCommand command = new UpdateCustomerCommand(
                "Updated Name",
                "updated@example.com",
                "555-1111",
                "456 Updated St",
                "Suite 2",
                "Updated City",
                "FL",
                "54321"
        );

        LocalDateTime originalCreatedDate = existingEntity.getCreatedDate();
        LocalDateTime originalUpdateDate = existingEntity.getUpdatedDate();

        // When
        customerMapper.updateEntityFromCommand(command, existingEntity);

        // Then
        assertThat(existingEntity.getId()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getVersion()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getName()).isEqualTo("Updated Name"); // Should be updated
        assertThat(existingEntity.getEmail()).isEqualTo("updated@example.com"); // Should be updated
        assertThat(existingEntity.getPhoneNumber()).isEqualTo("555-1111"); // Should be updated
        assertThat(existingEntity.getAddressLine1()).isEqualTo("456 Updated St"); // Should be updated
        assertThat(existingEntity.getAddressLine2()).isEqualTo("Suite 2"); // Should be updated
        assertThat(existingEntity.getCity()).isEqualTo("Updated City"); // Should be updated
        assertThat(existingEntity.getState()).isEqualTo("FL"); // Should be updated
        assertThat(existingEntity.getPostalCode()).isEqualTo("54321"); // Should be updated
        assertThat(existingEntity.getCreatedDate()).isEqualTo(originalCreatedDate); // Should not change
        assertThat(existingEntity.getUpdatedDate()).isEqualTo(originalUpdateDate); // Should not change
        assertThat(existingEntity.getBeerOrders()).isNotNull(); // Should not change
    }

    @Test
    void updateEntityFromDto_ShouldUpdateExistingEntity() {
        // Given
        Customer existingEntity = Customer.builder()
                .id(1)
                .version(1)
                .name("Original Name")
                .email("original@example.com")
                .phoneNumber("555-0000")
                .addressLine1("123 Original St")
                .addressLine2("Apt 1")
                .city("Original City")
                .state("TX")
                .postalCode("12345")
                .createdDate(LocalDateTime.now().minusDays(1))
                .updatedDate(LocalDateTime.now().minusDays(1))
                .beerOrders(new HashSet<>())
                .build();

        CustomerDto dto = new CustomerDto(
                999, // Should be ignored
                999, // Should be ignored
                "DTO Updated Name",
                "dto.updated@example.com",
                "555-2222",
                "789 DTO St",
                "Unit 3",
                "DTO City",
                "CA",
                "67890",
                LocalDateTime.now(), // Should be ignored
                LocalDateTime.now() // Should be ignored
        );

        LocalDateTime originalCreatedDate = existingEntity.getCreatedDate();
        LocalDateTime originalUpdateDate = existingEntity.getUpdatedDate();

        // When
        customerMapper.updateEntityFromDto(dto, existingEntity);

        // Then
        assertThat(existingEntity.getId()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getVersion()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getName()).isEqualTo("DTO Updated Name"); // Should be updated
        assertThat(existingEntity.getEmail()).isEqualTo("dto.updated@example.com"); // Should be updated
        assertThat(existingEntity.getPhoneNumber()).isEqualTo("555-2222"); // Should be updated
        assertThat(existingEntity.getAddressLine1()).isEqualTo("789 DTO St"); // Should be updated
        assertThat(existingEntity.getAddressLine2()).isEqualTo("Unit 3"); // Should be updated
        assertThat(existingEntity.getCity()).isEqualTo("DTO City"); // Should be updated
        assertThat(existingEntity.getState()).isEqualTo("CA"); // Should be updated
        assertThat(existingEntity.getPostalCode()).isEqualTo("67890"); // Should be updated
        assertThat(existingEntity.getCreatedDate()).isEqualTo(originalCreatedDate); // Should not change
        assertThat(existingEntity.getUpdatedDate()).isEqualTo(originalUpdateDate); // Should not change
        assertThat(existingEntity.getBeerOrders()).isNotNull(); // Should not change
    }

    @Test
    void toDto_WithNullEntity_ShouldReturnNull() {
        // When
        CustomerDto dto = customerMapper.toDto(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void toEntity_WithNullDto_ShouldReturnNull() {
        // When
        Customer entity = customerMapper.toEntity((CustomerDto) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toEntity_WithNullCreateCommand_ShouldReturnNull() {
        // When
        Customer entity = customerMapper.toEntity((CreateCustomerCommand) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toEntity_WithNullUpdateCommand_ShouldReturnNull() {
        // When
        Customer entity = customerMapper.toEntity((UpdateCustomerCommand) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toDtoList_WithNullList_ShouldReturnNull() {
        // When
        List<CustomerDto> dtos = customerMapper.toDtoList(null);

        // Then
        assertThat(dtos).isNull();
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        // When
        List<CustomerDto> dtos = customerMapper.toDtoList(List.of());

        // Then
        assertThat(dtos).isNotNull();
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDto_WithMinimalEntity_ShouldMapCorrectly() {
        // Given - Entity with only required fields
        Customer entity = Customer.builder()
                .id(1)
                .name("Minimal Customer")
                .addressLine1("123 Minimal St")
                .city("Minimal City")
                .state("NV")
                .postalCode("89101")
                // email, phoneNumber, addressLine2 are null
                .beerOrders(new HashSet<>())
                .build();

        // When
        CustomerDto dto = customerMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.name()).isEqualTo(entity.getName());
        assertThat(dto.email()).isNull();
        assertThat(dto.phoneNumber()).isNull();
        assertThat(dto.addressLine1()).isEqualTo(entity.getAddressLine1());
        assertThat(dto.addressLine2()).isNull();
        assertThat(dto.city()).isEqualTo(entity.getCity());
        assertThat(dto.state()).isEqualTo(entity.getState());
        assertThat(dto.postalCode()).isEqualTo(entity.getPostalCode());
    }

    @Test
    void toEntity_FromCreateCommand_WithMinimalData_ShouldMapCorrectly() {
        // Given - Command with only required fields
        CreateCustomerCommand command = new CreateCustomerCommand(
                "Minimal Customer",
                null, // email is optional
                null, // phoneNumber is optional
                "123 Minimal St",
                null, // addressLine2 is optional
                "Minimal City",
                "NV",
                "89101"
        );

        // When
        Customer entity = customerMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getName()).isEqualTo(command.name());
        assertThat(entity.getEmail()).isNull();
        assertThat(entity.getPhoneNumber()).isNull();
        assertThat(entity.getAddressLine1()).isEqualTo(command.addressLine1());
        assertThat(entity.getAddressLine2()).isNull();
        assertThat(entity.getCity()).isEqualTo(command.city());
        assertThat(entity.getState()).isEqualTo(command.state());
        assertThat(entity.getPostalCode()).isEqualTo(command.postalCode());
    }
}
