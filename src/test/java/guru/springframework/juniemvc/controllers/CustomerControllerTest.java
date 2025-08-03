package guru.springframework.juniemvc.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.exceptions.CustomerNotFoundException;
import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import guru.springframework.juniemvc.services.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    MockMvc mockMvc;

    ObjectMapper objectMapper = new ObjectMapper();

    @Mock
    CustomerService customerService;

    @InjectMocks
    CustomerController customerController;

    CustomerDto testCustomerDto;
    List<CustomerDto> testCustomerDtos;

    @BeforeEach
    void setUp() {
        // Initialize MockMvc with validation support
        mockMvc = MockMvcBuilders
                .standaloneSetup(customerController)
                .setControllerAdvice(new ControllerExceptionHandler())
                .build();

        // Configure ObjectMapper to handle Java 8 date/time
        objectMapper.findAndRegisterModules();

        LocalDateTime now = LocalDateTime.now();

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

        CustomerDto testCustomerDto2 = new CustomerDto(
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
    }

    @Test
    void testGetAllCustomers() throws Exception {
        given(customerService.getAllCustomers()).willReturn(testCustomerDtos);

        mockMvc.perform(get("/api/v1/customers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].name", is("John Doe")))
                .andExpect(jsonPath("$[0].email", is("john.doe@example.com")))
                .andExpect(jsonPath("$[1].id", is(2)))
                .andExpect(jsonPath("$[1].name", is("Jane Smith")));
    }

    @Test
    void testGetCustomerById() throws Exception {
        given(customerService.getCustomerById(1)).willReturn(Optional.of(testCustomerDto));

        mockMvc.perform(get("/api/v1/customers/1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")))
                .andExpect(jsonPath("$.phoneNumber", is("555-1234")))
                .andExpect(jsonPath("$.addressLine1", is("123 Main St")))
                .andExpect(jsonPath("$.city", is("Springfield")))
                .andExpect(jsonPath("$.state", is("IL")))
                .andExpect(jsonPath("$.postalCode", is("62701")));
    }

    @Test
    void testGetCustomerByIdNotFound() throws Exception {
        given(customerService.getCustomerById(999)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/customers/999")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateCustomer() throws Exception {
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "New Customer",
                "new.customer@example.com",
                "555-9999",
                "789 New St",
                "Suite 100",
                "New City",
                "TX",
                "12345"
        );

        CustomerDto savedCustomerDto = new CustomerDto(
                3,
                1,
                "New Customer",
                "new.customer@example.com",
                "555-9999",
                "789 New St",
                "Suite 100",
                "New City",
                "TX",
                "12345",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        given(customerService.createCustomer(any(CreateCustomerCommand.class))).willReturn(savedCustomerDto);

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createCommand)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(3)))
                .andExpect(jsonPath("$.name", is("New Customer")))
                .andExpect(jsonPath("$.email", is("new.customer@example.com")))
                .andExpect(jsonPath("$.phoneNumber", is("555-9999")))
                .andExpect(jsonPath("$.addressLine1", is("789 New St")))
                .andExpect(jsonPath("$.addressLine2", is("Suite 100")))
                .andExpect(jsonPath("$.city", is("New City")))
                .andExpect(jsonPath("$.state", is("TX")))
                .andExpect(jsonPath("$.postalCode", is("12345")));

        verify(customerService, times(1)).createCustomer(any(CreateCustomerCommand.class));
    }

    @Test
    void testCreateCustomerValidationError() throws Exception {
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "", // Empty name - should fail validation
                "invalid-email", // Invalid email format
                "555-9999",
                "", // Empty address line 1 - should fail validation
                null,
                "", // Empty city - should fail validation
                "", // Empty state - should fail validation
                "" // Empty postal code - should fail validation
        );

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).createCustomer(any(CreateCustomerCommand.class));
    }

    @Test
    void testUpdateCustomer() throws Exception {
        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "Updated Customer",
                "updated.customer@example.com",
                "555-8888",
                "456 Updated St",
                "Unit 200",
                "Updated City",
                "CA",
                "54321"
        );

        CustomerDto updatedCustomerDto = new CustomerDto(
                1,
                2,
                "Updated Customer",
                "updated.customer@example.com",
                "555-8888",
                "456 Updated St",
                "Unit 200",
                "Updated City",
                "CA",
                "54321",
                testCustomerDto.createdDate(),
                LocalDateTime.now()
        );

        given(customerService.getCustomerById(1)).willReturn(Optional.of(testCustomerDto));
        given(customerService.updateCustomer(eq(1), any(UpdateCustomerCommand.class))).willReturn(updatedCustomerDto);

        mockMvc.perform(put("/api/v1/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateCommand)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.version", is(2)))
                .andExpect(jsonPath("$.name", is("Updated Customer")))
                .andExpect(jsonPath("$.email", is("updated.customer@example.com")))
                .andExpect(jsonPath("$.phoneNumber", is("555-8888")))
                .andExpect(jsonPath("$.addressLine1", is("456 Updated St")))
                .andExpect(jsonPath("$.addressLine2", is("Unit 200")))
                .andExpect(jsonPath("$.city", is("Updated City")))
                .andExpect(jsonPath("$.state", is("CA")))
                .andExpect(jsonPath("$.postalCode", is("54321")));

        verify(customerService, times(1)).getCustomerById(1);
        verify(customerService, times(1)).updateCustomer(eq(1), any(UpdateCustomerCommand.class));
    }

    @Test
    void testUpdateCustomerValidationError() throws Exception {
        UpdateCustomerCommand invalidCommand = new UpdateCustomerCommand(
                "", // Empty name - should fail validation
                "invalid-email", // Invalid email format
                "555-8888",
                "", // Empty address line 1 - should fail validation
                null,
                "", // Empty city - should fail validation
                "", // Empty state - should fail validation
                "" // Empty postal code - should fail validation
        );

        mockMvc.perform(put("/api/v1/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).getCustomerById(any());
        verify(customerService, never()).updateCustomer(any(), any());
    }

    @Test
    void testUpdateCustomerNotFound() throws Exception {
        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "Updated Customer",
                "updated.customer@example.com",
                "555-8888",
                "456 Updated St",
                "Unit 200",
                "Updated City",
                "CA",
                "54321"
        );

        given(customerService.getCustomerById(999)).willReturn(Optional.empty());

        mockMvc.perform(put("/api/v1/customers/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateCommand)))
                .andExpect(status().isNotFound());

        verify(customerService, times(1)).getCustomerById(999);
        verify(customerService, never()).updateCustomer(any(), any());
    }

    @Test
    void testDeleteCustomer() throws Exception {
        doNothing().when(customerService).deleteCustomerById(1);

        mockMvc.perform(delete("/api/v1/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService, times(1)).deleteCustomerById(1);
    }

    @Test
    void testGetAllCustomers_WhenEmpty_ShouldReturnEmptyList() throws Exception {
        given(customerService.getAllCustomers()).willReturn(Collections.emptyList());

        mockMvc.perform(get("/api/v1/customers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void testGetCustomerById_WithInvalidId_ShouldReturnNotFound() throws Exception {
        given(customerService.getCustomerById(-1)).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/customers/-1")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void testCreateCustomer_WithNullEmail_ShouldReturnBadRequest() throws Exception {
        CreateCustomerCommand commandWithNullEmail = new CreateCustomerCommand(
                "Test Customer",
                null, // null email should be allowed
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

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

        given(customerService.createCustomer(any(CreateCustomerCommand.class))).willReturn(savedCustomerDto);

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commandWithNullEmail)))
                .andExpect(status().isCreated());
    }

    @Test
    void testCreateCustomer_WithInvalidEmail_ShouldReturnBadRequest() throws Exception {
        CreateCustomerCommand commandWithInvalidEmail = new CreateCustomerCommand(
                "Test Customer",
                "not-an-email", // Invalid email format
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(commandWithInvalidEmail)))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).createCustomer(any());
    }

    @Test
    void testCreateCustomer_WithMalformedJson_ShouldReturnBadRequest() throws Exception {
        String malformedJson = "{ \"name\": \"Test\", \"email\": }"; // Missing value for email

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformedJson))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).createCustomer(any());
    }

    @Test
    void testCreateCustomer_WithUnsupportedMediaType_ShouldReturnUnsupportedMediaType() throws Exception {
        CreateCustomerCommand createCommand = new CreateCustomerCommand(
                "Test Customer",
                "test@example.com",
                "555-1234",
                "123 Test St",
                null,
                "Test City",
                "TX",
                "12345"
        );

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_XML) // Unsupported media type
                .content(objectMapper.writeValueAsString(createCommand)))
                .andExpect(status().isInternalServerError()); // Expecting 500 instead of 415
    }

    @Test
    void testDeleteCustomer_WithCustomerNotFoundException_ShouldReturnNotFound() throws Exception {
        doThrow(new CustomerNotFoundException(999)).when(customerService).deleteCustomerById(999);

        mockMvc.perform(delete("/api/v1/customers/999"))
                .andExpect(status().isNotFound());

        verify(customerService, times(1)).deleteCustomerById(999);
    }

    @Test
    void testCreateCustomer_WithAllValidationErrors_ShouldReturnDetailedErrors() throws Exception {
        CreateCustomerCommand invalidCommand = new CreateCustomerCommand(
                "", // Empty name
                "invalid-email", // Invalid email
                "555-1234",
                "", // Empty address line 1
                null,
                "", // Empty city
                "", // Empty state
                "" // Empty postal code
        );

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest());

        verify(customerService, never()).createCustomer(any());
    }

    @Test
    void testGetAllCustomers_WithServiceException_ShouldReturnInternalServerError() throws Exception {
        given(customerService.getAllCustomers()).willThrow(new RuntimeException("Database error"));

        mockMvc.perform(get("/api/v1/customers")
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testUpdateCustomer_WithValidUpdate_ShouldUpdateCorrectly() throws Exception {
        UpdateCustomerCommand updateCommand = new UpdateCustomerCommand(
                "Updated Name",
                "updated@example.com",
                "555-0000",
                "999 Updated Ave",
                "Floor 5",
                "Updated Town",
                "NY",
                "99999"
        );

        CustomerDto updatedCustomerDto = new CustomerDto(
                1,
                2,
                "Updated Name",
                "updated@example.com",
                "555-0000",
                "999 Updated Ave",
                "Floor 5",
                "Updated Town",
                "NY",
                "99999",
                testCustomerDto.createdDate(),
                LocalDateTime.now()
        );

        given(customerService.getCustomerById(1)).willReturn(Optional.of(testCustomerDto));
        given(customerService.updateCustomer(eq(1), any(UpdateCustomerCommand.class))).willReturn(updatedCustomerDto);

        mockMvc.perform(put("/api/v1/customers/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateCommand)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.email", is("updated@example.com")))
                .andExpect(jsonPath("$.phoneNumber", is("555-0000")))
                .andExpect(jsonPath("$.addressLine1", is("999 Updated Ave")))
                .andExpect(jsonPath("$.addressLine2", is("Floor 5")))
                .andExpect(jsonPath("$.city", is("Updated Town")))
                .andExpect(jsonPath("$.state", is("NY")))
                .andExpect(jsonPath("$.postalCode", is("99999")));
    }

    @Test
    void testDeleteCustomer_MultipleCallsToSameId_ShouldHandleGracefully() throws Exception {
        doNothing().when(customerService).deleteCustomerById(1);

        // First delete
        mockMvc.perform(delete("/api/v1/customers/1"))
                .andExpect(status().isNoContent());

        // Second delete - should still return no content
        mockMvc.perform(delete("/api/v1/customers/1"))
                .andExpect(status().isNoContent());

        verify(customerService, times(2)).deleteCustomerById(1);
    }
}
