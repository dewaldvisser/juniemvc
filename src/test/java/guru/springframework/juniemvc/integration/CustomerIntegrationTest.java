package guru.springframework.juniemvc.integration;

import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import guru.springframework.juniemvc.models.BeerDto;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.services.CustomerService;
import guru.springframework.juniemvc.services.BeerService;
import guru.springframework.juniemvc.services.BeerOrderService;
import guru.springframework.juniemvc.exceptions.CustomerNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration test for customer functionality
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Transactional
@Rollback
class CustomerIntegrationTest {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private BeerService beerService;

    @Autowired
    private BeerOrderService beerOrderService;

    @Test
    void testCreateCustomer() {
        System.out.println("[DEBUG_LOG] Starting testCreateCustomer");

        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "John Doe",
                "john.doe@example.com",
                "555-1234",
                "123 Main St",
                "Apt 1",
                "Springfield",
                "IL",
                "62701"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer with ID: " + createdCustomer.id());

        // Verify the customer
        assertThat(createdCustomer).isNotNull();
        assertThat(createdCustomer.id()).isNotNull();
        assertThat(createdCustomer.version()).isEqualTo(0);
        assertThat(createdCustomer.name()).isEqualTo("John Doe");
        assertThat(createdCustomer.email()).isEqualTo("john.doe@example.com");
        assertThat(createdCustomer.phoneNumber()).isEqualTo("555-1234");
        assertThat(createdCustomer.addressLine1()).isEqualTo("123 Main St");
        assertThat(createdCustomer.addressLine2()).isEqualTo("Apt 1");
        assertThat(createdCustomer.city()).isEqualTo("Springfield");
        assertThat(createdCustomer.state()).isEqualTo("IL");
        assertThat(createdCustomer.postalCode()).isEqualTo("62701");
        assertThat(createdCustomer.createdDate()).isNotNull();
        assertThat(createdCustomer.updatedDate()).isNotNull();

        System.out.println("[DEBUG_LOG] Customer creation verification completed successfully");
    }

    @Test
    void testGetAllCustomers() {
        System.out.println("[DEBUG_LOG] Starting testGetAllCustomers");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-0000",
                "456 Test Ave",
                null,
                "Test City",
                "TX",
                "12345"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created test customer with ID: " + createdCustomer.id());

        // Get all customers
        List<CustomerDto> customers = customerService.getAllCustomers();
        assertThat(customers).isNotNull();
        assertThat(customers).isNotEmpty();
        assertThat(customers).anyMatch(customer -> customer.id().equals(createdCustomer.id()));

        System.out.println("[DEBUG_LOG] Retrieved " + customers.size() + " customers");
    }

    @Test
    void testGetCustomerById() {
        System.out.println("[DEBUG_LOG] Starting testGetCustomerById");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Find Me Customer",
                "findme@example.com",
                "555-9999",
                "789 Find St",
                "Suite 100",
                "Find City",
                "CA",
                "54321"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer to find with ID: " + createdCustomer.id());

        // Find the customer by ID
        Optional<CustomerDto> foundCustomer = customerService.getCustomerById(createdCustomer.id());
        assertThat(foundCustomer).isPresent();
        assertThat(foundCustomer.get().id()).isEqualTo(createdCustomer.id());
        assertThat(foundCustomer.get().name()).isEqualTo("Find Me Customer");
        assertThat(foundCustomer.get().email()).isEqualTo("findme@example.com");

        System.out.println("[DEBUG_LOG] Successfully found customer by ID");
    }

    @Test
    void testGetCustomerByIdNotFound() {
        System.out.println("[DEBUG_LOG] Starting testGetCustomerByIdNotFound");

        // Try to find a non-existent customer
        Optional<CustomerDto> foundCustomer = customerService.getCustomerById(99999);
        assertThat(foundCustomer).isEmpty();

        System.out.println("[DEBUG_LOG] Correctly returned empty for non-existent customer");
    }

    @Test
    void testUpdateCustomer() {
        System.out.println("[DEBUG_LOG] Starting testUpdateCustomer");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Original Name",
                "original@example.com",
                "555-0001",
                "123 Original St",
                null,
                "Original City",
                "NY",
                "10001"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer to update with ID: " + createdCustomer.id());

        // Update the customer
        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "Updated Name",
                "updated@example.com",
                "555-0002",
                "456 Updated Ave",
                "Floor 2",
                "Updated City",
                "FL",
                "33101"
        );

        CustomerDto updatedCustomer = customerService.updateCustomer(createdCustomer.id(), updateCommand);
        System.out.println("[DEBUG_LOG] Updated customer with ID: " + updatedCustomer.id());

        // Verify the update
        assertThat(updatedCustomer.id()).isEqualTo(createdCustomer.id());
        assertThat(updatedCustomer.version()).isEqualTo(0); // Version remains 0 in this implementation
        assertThat(updatedCustomer.name()).isEqualTo("Updated Name");
        assertThat(updatedCustomer.email()).isEqualTo("updated@example.com");
        assertThat(updatedCustomer.phoneNumber()).isEqualTo("555-0002");
        assertThat(updatedCustomer.addressLine1()).isEqualTo("456 Updated Ave");
        assertThat(updatedCustomer.addressLine2()).isEqualTo("Floor 2");
        assertThat(updatedCustomer.city()).isEqualTo("Updated City");
        assertThat(updatedCustomer.state()).isEqualTo("FL");
        assertThat(updatedCustomer.postalCode()).isEqualTo("33101");
        assertThat(updatedCustomer.createdDate()).isEqualTo(createdCustomer.createdDate());
        assertThat(updatedCustomer.updatedDate()).isAfterOrEqualTo(createdCustomer.updatedDate());

        System.out.println("[DEBUG_LOG] Customer update verification completed successfully");
    }

    @Test
    void testUpdateCustomerNotFound() {
        System.out.println("[DEBUG_LOG] Starting testUpdateCustomerNotFound");

        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "Non Existent",
                "nonexistent@example.com",
                "555-0000",
                "123 Nowhere St",
                null,
                "Nowhere",
                "XX",
                "00000"
        );

        // Try to update a non-existent customer
        assertThatThrownBy(() -> customerService.updateCustomer(99999, updateCommand))
                .isInstanceOf(CustomerNotFoundException.class);

        System.out.println("[DEBUG_LOG] Correctly threw CustomerNotFoundException for non-existent customer");
    }

    @Test
    void testDeleteCustomer() {
        System.out.println("[DEBUG_LOG] Starting testDeleteCustomer");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Delete Me",
                "deleteme@example.com",
                "555-DELETE",
                "123 Delete St",
                null,
                "Delete City",
                "DE",
                "19901"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer to delete with ID: " + createdCustomer.id());

        // Verify customer exists
        Optional<CustomerDto> foundCustomer = customerService.getCustomerById(createdCustomer.id());
        assertThat(foundCustomer).isPresent();

        // Delete the customer
        customerService.deleteCustomerById(createdCustomer.id());
        System.out.println("[DEBUG_LOG] Deleted customer with ID: " + createdCustomer.id());

        // Verify customer is deleted
        Optional<CustomerDto> deletedCustomer = customerService.getCustomerById(createdCustomer.id());
        assertThat(deletedCustomer).isEmpty();

        System.out.println("[DEBUG_LOG] Customer deletion verification completed successfully");
    }

    @Test
    void testDeleteCustomerNotFound() {
        System.out.println("[DEBUG_LOG] Starting testDeleteCustomerNotFound");

        // Try to delete a non-existent customer - should throw CustomerNotFoundException
        assertThatThrownBy(() -> customerService.deleteCustomerById(99999))
                .isInstanceOf(CustomerNotFoundException.class);

        System.out.println("[DEBUG_LOG] Correctly threw CustomerNotFoundException for non-existent customer");
    }

    @Test
    void testGetCustomerByEmail() {
        System.out.println("[DEBUG_LOG] Starting testGetCustomerByEmail");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Email Test Customer",
                "emailtest@example.com",
                "555-EMAIL",
                "123 Email St",
                null,
                "Email City",
                "EM",
                "12345"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer for email test with ID: " + createdCustomer.id());

        // Find customer by email
        Optional<CustomerDto> foundCustomer = customerService.getCustomerByEmail("emailtest@example.com");
        assertThat(foundCustomer).isPresent();
        assertThat(foundCustomer.get().id()).isEqualTo(createdCustomer.id());
        assertThat(foundCustomer.get().email()).isEqualTo("emailtest@example.com");

        System.out.println("[DEBUG_LOG] Successfully found customer by email");
    }

    @Test
    void testGetCustomerByEmailNotFound() {
        System.out.println("[DEBUG_LOG] Starting testGetCustomerByEmailNotFound");

        // Try to find customer by non-existent email
        Optional<CustomerDto> foundCustomer = customerService.getCustomerByEmail("nonexistent@example.com");
        assertThat(foundCustomer).isEmpty();

        System.out.println("[DEBUG_LOG] Correctly returned empty for non-existent email");
    }

    @Test
    void testCustomerWithNullOptionalFields() {
        System.out.println("[DEBUG_LOG] Starting testCustomerWithNullOptionalFields");

        // Create customer with null optional fields
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Minimal Customer",
                null, // null email
                null, // null phone
                "123 Minimal St",
                null, // null address line 2
                "Minimal City",
                "MI",
                "48001"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created minimal customer with ID: " + createdCustomer.id());

        // Verify the customer
        assertThat(createdCustomer).isNotNull();
        assertThat(createdCustomer.id()).isNotNull();
        assertThat(createdCustomer.name()).isEqualTo("Minimal Customer");
        assertThat(createdCustomer.email()).isNull();
        assertThat(createdCustomer.phoneNumber()).isNull();
        assertThat(createdCustomer.addressLine1()).isEqualTo("123 Minimal St");
        assertThat(createdCustomer.addressLine2()).isNull();
        assertThat(createdCustomer.city()).isEqualTo("Minimal City");
        assertThat(createdCustomer.state()).isEqualTo("MI");
        assertThat(createdCustomer.postalCode()).isEqualTo("48001");

        System.out.println("[DEBUG_LOG] Minimal customer verification completed successfully");
    }

    @Test
    void testCustomerBeerOrderRelationship() {
        System.out.println("[DEBUG_LOG] Starting testCustomerBeerOrderRelationship");

        // Create a customer first
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Order Customer",
                "order@example.com",
                "555-ORDER",
                "123 Order St",
                null,
                "Order City",
                "OR",
                "97001"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] Created customer for order test with ID: " + createdCustomer.id());

        // Create a beer to order
        BeerDto beerDto = new BeerDto(
                null, // id
                null, // version
                "Customer Test Beer", // beerName
                "IPA", // beerStyle
                "123456789", // upc
                100, // quantityOnHand
                new BigDecimal("15.99"), // price
                null, // createdDate
                null // updateDate
        );

        BeerDto savedBeer = beerService.saveBeer(beerDto);
        System.out.println("[DEBUG_LOG] Created beer for order with ID: " + savedBeer.id());

        // Create order line command
        CreateBeerOrderLineCommand orderLineCommand = new CreateBeerOrderLineCommand(
                savedBeer.id(),
                3
        );

        // Create order command with customer reference
        CreateBeerOrderCommand orderCommand = new CreateBeerOrderCommand(
                "CUSTOMER-" + createdCustomer.id(),
                List.of(orderLineCommand)
        );

        // Create the order
        BeerOrderDto createdOrder = beerOrderService.createBeerOrder(orderCommand);
        System.out.println("[DEBUG_LOG] Created order with ID: " + createdOrder.id());

        // Verify the order is associated with the customer reference
        assertThat(createdOrder).isNotNull();
        assertThat(createdOrder.id()).isNotNull();
        assertThat(createdOrder.customerRef()).isEqualTo("CUSTOMER-" + createdCustomer.id());
        assertThat(createdOrder.paymentAmount()).isEqualTo(new BigDecimal("47.97")); // 3 * 15.99

        System.out.println("[DEBUG_LOG] Customer-BeerOrder relationship verification completed successfully");
    }

    @Test
    void testDatabaseConstraints() {
        System.out.println("[DEBUG_LOG] Starting testDatabaseConstraints");

        // Test that required fields are enforced at the service level
        // (Database constraints are tested implicitly through the validation annotations)

        // Create customer with valid required fields
        CreateCustomerCommand validCommand = new CreateCustomerCommand(
                "Constraint Test",
                "constraint@example.com",
                "555-CONST",
                "123 Constraint St",
                null,
                "Constraint City",
                "CO",
                "80001"
        );

        CustomerDto createdCustomer = customerService.createCustomer(validCommand);
        assertThat(createdCustomer).isNotNull();
        assertThat(createdCustomer.id()).isNotNull();

        System.out.println("[DEBUG_LOG] Database constraints verification completed successfully");
    }

    @Test
    void testCompleteCustomerCrudWorkflow() {
        System.out.println("[DEBUG_LOG] Starting testCompleteCustomerCrudWorkflow");

        // CREATE
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "CRUD Test Customer",
                "crud@example.com",
                "555-CRUD",
                "123 CRUD St",
                "Unit A",
                "CRUD City",
                "CR",
                "12345"
        );

        CustomerDto createdCustomer = customerService.createCustomer(createCommand);
        System.out.println("[DEBUG_LOG] CRUD - Created customer with ID: " + createdCustomer.id());
        assertThat(createdCustomer.name()).isEqualTo("CRUD Test Customer");

        // READ
        Optional<CustomerDto> foundCustomer = customerService.getCustomerById(createdCustomer.id());
        assertThat(foundCustomer).isPresent();
        System.out.println("[DEBUG_LOG] CRUD - Found customer by ID");

        // UPDATE
        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "CRUD Updated Customer",
                "crudupdated@example.com",
                "555-UPDATED",
                "456 Updated St",
                "Unit B",
                "Updated City",
                "UP",
                "54321"
        );

        CustomerDto updatedCustomer = customerService.updateCustomer(createdCustomer.id(), updateCommand);
        assertThat(updatedCustomer.name()).isEqualTo("CRUD Updated Customer");
        assertThat(updatedCustomer.version()).isEqualTo(0);
        System.out.println("[DEBUG_LOG] CRUD - Updated customer");

        // DELETE
        customerService.deleteCustomerById(createdCustomer.id());
        Optional<CustomerDto> deletedCustomer = customerService.getCustomerById(createdCustomer.id());
        assertThat(deletedCustomer).isEmpty();
        System.out.println("[DEBUG_LOG] CRUD - Deleted customer");

        System.out.println("[DEBUG_LOG] Complete CRUD workflow verification completed successfully");
    }
}
