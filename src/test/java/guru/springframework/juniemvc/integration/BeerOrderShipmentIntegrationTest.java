package guru.springframework.juniemvc.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.Customer;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.repositories.BeerOrderRepository;
import guru.springframework.juniemvc.repositories.BeerOrderShipmentRepository;
import guru.springframework.juniemvc.repositories.BeerRepository;
import guru.springframework.juniemvc.repositories.CustomerRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for BeerOrderShipment API endpoints
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class BeerOrderShipmentIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private BeerRepository beerRepository;

    @Autowired
    private BeerOrderRepository beerOrderRepository;

    @Autowired
    private BeerOrderShipmentRepository beerOrderShipmentRepository;

    private String baseUrl;
    private Customer testCustomer;
    private Beer testBeer;
    private BeerOrder testBeerOrder;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/beer-order-shipments";

        // Create test data
        testCustomer = Customer.builder()
                .name("Test Customer")
                .email("test@example.com")
                .addressLine1("123 Main St")
                .city("Test City")
                .state("Test State")
                .postalCode("12345")
                .build();
        testCustomer = customerRepository.saveAndFlush(testCustomer);

        testBeer = Beer.builder()
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456789")
                .price(new BigDecimal("12.99"))
                .quantityOnHand(100)
                .build();
        testBeer = beerRepository.saveAndFlush(testBeer);

        testBeerOrder = BeerOrder.builder()
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .customer(testCustomer)
                .build();
        testBeerOrder = beerOrderRepository.saveAndFlush(testBeerOrder);
    }

    @AfterEach
    void tearDown() {
        beerOrderShipmentRepository.deleteAll();
        beerOrderRepository.deleteAll();
        customerRepository.deleteAll();
        beerRepository.deleteAll();
    }

    @Test
    void createBeerOrderShipment_ShouldCreateAndReturnShipment() {
        // Given
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> request = new HttpEntity<>(command, headers);

        // When
        ResponseEntity<BeerOrderShipmentDto> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.POST,
                request,
                BeerOrderShipmentDto.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().carrier()).isEqualTo("FedEx");
        assertThat(response.getBody().trackingNumber()).isEqualTo("123456789");
        assertThat(response.getBody().beerOrderId()).isEqualTo(testBeerOrder.getId());
        assertThat(response.getBody().id()).isNotNull();
    }

    @Test
    void getAllBeerOrderShipments_ShouldReturnAllShipments() {
        // Given - Create a shipment first
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "UPS",
                "987654321",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> createRequest = new HttpEntity<>(command, headers);

        restTemplate.exchange(baseUrl, HttpMethod.POST, createRequest, BeerOrderShipmentDto.class);

        // When
        ResponseEntity<List<BeerOrderShipmentDto>> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<BeerOrderShipmentDto>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSizeGreaterThanOrEqualTo(1);
        assertThat(response.getBody()).anyMatch(dto -> "UPS".equals(dto.carrier()));
    }

    @Test
    void getBeerOrderShipmentById_ShouldReturnShipment() {
        // Given - Create a shipment first
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "DHL",
                "555666777",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> createRequest = new HttpEntity<>(command, headers);

        ResponseEntity<BeerOrderShipmentDto> createResponse = restTemplate.exchange(
                baseUrl, HttpMethod.POST, createRequest, BeerOrderShipmentDto.class
        );
        Integer shipmentId = createResponse.getBody().id();

        // When
        ResponseEntity<BeerOrderShipmentDto> response = restTemplate.exchange(
                baseUrl + "/" + shipmentId,
                HttpMethod.GET,
                null,
                BeerOrderShipmentDto.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(shipmentId);
        assertThat(response.getBody().carrier()).isEqualTo("DHL");
        assertThat(response.getBody().trackingNumber()).isEqualTo("555666777");
    }

    @Test
    void updateBeerOrderShipment_ShouldUpdateAndReturnUpdatedShipment() {
        // Given - Create a shipment first
        CreateBeerOrderShipmentCommand createCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "Original Carrier",
                "ORIGINAL123",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> createRequest = new HttpEntity<>(createCommand, headers);

        ResponseEntity<BeerOrderShipmentDto> createResponse = restTemplate.exchange(
                baseUrl, HttpMethod.POST, createRequest, BeerOrderShipmentDto.class
        );
        Integer shipmentId = createResponse.getBody().id();

        // Update command
        UpdateBeerOrderShipmentCommand updateCommand = new UpdateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 2, 11, 0),
                "Updated Carrier",
                "UPDATED456"
        );

        HttpEntity<UpdateBeerOrderShipmentCommand> updateRequest = new HttpEntity<>(updateCommand, headers);

        // When
        ResponseEntity<BeerOrderShipmentDto> response = restTemplate.exchange(
                baseUrl + "/" + shipmentId,
                HttpMethod.PUT,
                updateRequest,
                BeerOrderShipmentDto.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(shipmentId);
        assertThat(response.getBody().carrier()).isEqualTo("Updated Carrier");
        assertThat(response.getBody().trackingNumber()).isEqualTo("UPDATED456");
    }

    @Test
    void deleteBeerOrderShipment_ShouldDeleteShipment() {
        // Given - Create a shipment first
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "To Be Deleted",
                "DELETE123",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> createRequest = new HttpEntity<>(command, headers);

        ResponseEntity<BeerOrderShipmentDto> createResponse = restTemplate.exchange(
                baseUrl, HttpMethod.POST, createRequest, BeerOrderShipmentDto.class
        );
        Integer shipmentId = createResponse.getBody().id();

        // When
        ResponseEntity<Void> deleteResponse = restTemplate.exchange(
                baseUrl + "/" + shipmentId,
                HttpMethod.DELETE,
                null,
                Void.class
        );

        // Then
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Verify it's gone
        ResponseEntity<BeerOrderShipmentDto> getResponse = restTemplate.exchange(
                baseUrl + "/" + shipmentId,
                HttpMethod.GET,
                null,
                BeerOrderShipmentDto.class
        );
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    void getBeerOrderShipmentsByBeerOrderId_ShouldReturnFilteredShipments() {
        // Given - Create shipments for the order
        CreateBeerOrderShipmentCommand command1 = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "Carrier1",
                "TRACK001",
                testBeerOrder.getId()
        );

        CreateBeerOrderShipmentCommand command2 = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 2, 11, 0),
                "Carrier2",
                "TRACK002",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        restTemplate.exchange(baseUrl, HttpMethod.POST, new HttpEntity<>(command1, headers), BeerOrderShipmentDto.class);
        restTemplate.exchange(baseUrl, HttpMethod.POST, new HttpEntity<>(command2, headers), BeerOrderShipmentDto.class);

        // When
        ResponseEntity<List<BeerOrderShipmentDto>> response = restTemplate.exchange(
                baseUrl + "?beerOrderId=" + testBeerOrder.getId(),
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<List<BeerOrderShipmentDto>>() {}
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(response.getBody()).allMatch(dto -> dto.beerOrderId().equals(testBeerOrder.getId()));
    }

    @Test
    void createBeerOrderShipment_WithInvalidData_ShouldReturnBadRequest() {
        // Given - Invalid command with empty carrier
        CreateBeerOrderShipmentCommand invalidCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "", // Invalid empty carrier
                "123456789",
                testBeerOrder.getId()
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<CreateBeerOrderShipmentCommand> request = new HttpEntity<>(invalidCommand, headers);

        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl,
                HttpMethod.POST,
                request,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void getBeerOrderShipmentById_WithNonExistentId_ShouldReturnNotFound() {
        // When
        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/999999",
                HttpMethod.GET,
                null,
                String.class
        );

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}