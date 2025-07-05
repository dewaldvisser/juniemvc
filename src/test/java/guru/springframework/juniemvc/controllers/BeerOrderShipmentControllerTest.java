package guru.springframework.juniemvc.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderShipmentNotFoundException;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.services.BeerOrderShipmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for BeerOrderShipmentController
 */
@WebMvcTest(BeerOrderShipmentController.class)
class BeerOrderShipmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BeerOrderShipmentService beerOrderShipmentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllBeerOrderShipments_ShouldReturnAllShipments() throws Exception {
        // Given
        BeerOrderShipmentDto shipmentDto = new BeerOrderShipmentDto(
                1, 1, LocalDateTime.of(2023, 12, 1, 10, 0), "FedEx", "123456789", 1,
                LocalDateTime.now(), LocalDateTime.now()
        );
        List<BeerOrderShipmentDto> shipments = List.of(shipmentDto);

        when(beerOrderShipmentService.getAllBeerOrderShipments()).thenReturn(shipments);

        // When & Then
        mockMvc.perform(get("/api/v1/beer-order-shipments"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].carrier", is("FedEx")))
                .andExpect(jsonPath("$[0].trackingNumber", is("123456789")))
                .andExpect(jsonPath("$[0].beerOrderId", is(1)));

        verify(beerOrderShipmentService).getAllBeerOrderShipments();
    }

    @Test
    void getAllBeerOrderShipments_WithBeerOrderIdFilter_ShouldReturnFilteredShipments() throws Exception {
        // Given
        BeerOrderShipmentDto shipmentDto = new BeerOrderShipmentDto(
                1, 1, LocalDateTime.of(2023, 12, 1, 10, 0), "FedEx", "123456789", 1,
                LocalDateTime.now(), LocalDateTime.now()
        );
        List<BeerOrderShipmentDto> shipments = List.of(shipmentDto);

        when(beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(1)).thenReturn(shipments);

        // When & Then
        mockMvc.perform(get("/api/v1/beer-order-shipments")
                        .param("beerOrderId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].beerOrderId", is(1)));

        verify(beerOrderShipmentService).getBeerOrderShipmentsByBeerOrderId(1);
        verify(beerOrderShipmentService, never()).getAllBeerOrderShipments();
    }

    @Test
    void getBeerOrderShipmentById_WhenShipmentExists_ShouldReturnShipment() throws Exception {
        // Given
        BeerOrderShipmentDto shipmentDto = new BeerOrderShipmentDto(
                1, 1, LocalDateTime.of(2023, 12, 1, 10, 0), "FedEx", "123456789", 1,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(beerOrderShipmentService.getBeerOrderShipmentById(1)).thenReturn(Optional.of(shipmentDto));

        // When & Then
        mockMvc.perform(get("/api/v1/beer-order-shipments/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.carrier", is("FedEx")))
                .andExpect(jsonPath("$.trackingNumber", is("123456789")));

        verify(beerOrderShipmentService).getBeerOrderShipmentById(1);
    }

    @Test
    void getBeerOrderShipmentById_WhenShipmentNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        when(beerOrderShipmentService.getBeerOrderShipmentById(999)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/beer-order-shipments/999"))
                .andExpect(status().isNotFound());

        verify(beerOrderShipmentService).getBeerOrderShipmentById(999);
    }

    @Test
    void createBeerOrderShipment_WithValidCommand_ShouldCreateShipment() throws Exception {
        // Given
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                1
        );

        BeerOrderShipmentDto createdShipment = new BeerOrderShipmentDto(
                1, 1, LocalDateTime.of(2023, 12, 1, 10, 0), "FedEx", "123456789", 1,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(beerOrderShipmentService.createBeerOrderShipment(any(CreateBeerOrderShipmentCommand.class)))
                .thenReturn(createdShipment);

        // When & Then
        mockMvc.perform(post("/api/v1/beer-order-shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.carrier", is("FedEx")))
                .andExpect(jsonPath("$.trackingNumber", is("123456789")));

        verify(beerOrderShipmentService).createBeerOrderShipment(any(CreateBeerOrderShipmentCommand.class));
    }

    @Test
    void createBeerOrderShipment_WithInvalidCommand_ShouldReturnBadRequest() throws Exception {
        // Given - Invalid command with empty carrier
        CreateBeerOrderShipmentCommand invalidCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "", // Invalid empty carrier
                "123456789",
                1
        );

        // When & Then
        mockMvc.perform(post("/api/v1/beer-order-shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors.carrier", containsString("required")));

        verify(beerOrderShipmentService, never()).createBeerOrderShipment(any());
    }

    @Test
    void createBeerOrderShipment_WithNullShipmentDate_ShouldReturnBadRequest() throws Exception {
        // Given - Invalid command with null shipment date
        String invalidJson = """
                {
                    "carrier": "FedEx",
                    "trackingNumber": "123456789",
                    "beerOrderId": 1
                }
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/beer-order-shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors.shipmentDate", containsString("required")));

        verify(beerOrderShipmentService, never()).createBeerOrderShipment(any());
    }

    @Test
    void createBeerOrderShipment_WithNonExistentBeerOrder_ShouldReturnNotFound() throws Exception {
        // Given
        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                999
        );

        when(beerOrderShipmentService.createBeerOrderShipment(any(CreateBeerOrderShipmentCommand.class)))
                .thenThrow(new BeerOrderNotFoundException(999));

        // When & Then
        mockMvc.perform(post("/api/v1/beer-order-shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Order Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer order not found with id: 999")));

        verify(beerOrderShipmentService).createBeerOrderShipment(any(CreateBeerOrderShipmentCommand.class));
    }

    @Test
    void updateBeerOrderShipment_WithValidData_ShouldUpdateShipment() throws Exception {
        // Given
        UpdateBeerOrderShipmentCommand command = new UpdateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 2, 11, 0),
                "UPS",
                "987654321"
        );

        BeerOrderShipmentDto updatedShipment = new BeerOrderShipmentDto(
                1, 1, LocalDateTime.of(2023, 12, 2, 11, 0), "UPS", "987654321", 1,
                LocalDateTime.now(), LocalDateTime.now()
        );

        when(beerOrderShipmentService.updateBeerOrderShipment(eq(1), any(UpdateBeerOrderShipmentCommand.class)))
                .thenReturn(updatedShipment);

        // When & Then
        mockMvc.perform(put("/api/v1/beer-order-shipments/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.carrier", is("UPS")))
                .andExpect(jsonPath("$.trackingNumber", is("987654321")));

        verify(beerOrderShipmentService).updateBeerOrderShipment(eq(1), any(UpdateBeerOrderShipmentCommand.class));
    }

    @Test
    void updateBeerOrderShipment_WithNonExistentShipment_ShouldReturnNotFound() throws Exception {
        // Given
        UpdateBeerOrderShipmentCommand command = new UpdateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 2, 11, 0),
                "UPS",
                "987654321"
        );

        when(beerOrderShipmentService.updateBeerOrderShipment(eq(999), any(UpdateBeerOrderShipmentCommand.class)))
                .thenThrow(BeerOrderShipmentNotFoundException.byId(999));

        // When & Then
        mockMvc.perform(put("/api/v1/beer-order-shipments/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Order Shipment Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer order shipment with id 999 not found")));

        verify(beerOrderShipmentService).updateBeerOrderShipment(eq(999), any(UpdateBeerOrderShipmentCommand.class));
    }

    @Test
    void deleteBeerOrderShipment_WhenShipmentExists_ShouldDeleteShipment() throws Exception {
        // Given
        doNothing().when(beerOrderShipmentService).deleteBeerOrderShipmentById(1);

        // When & Then
        mockMvc.perform(delete("/api/v1/beer-order-shipments/1"))
                .andExpect(status().isNoContent());

        verify(beerOrderShipmentService).deleteBeerOrderShipmentById(1);
    }

    @Test
    void deleteBeerOrderShipment_WhenShipmentNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        doThrow(BeerOrderShipmentNotFoundException.byId(999))
                .when(beerOrderShipmentService).deleteBeerOrderShipmentById(999);

        // When & Then
        mockMvc.perform(delete("/api/v1/beer-order-shipments/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Order Shipment Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer order shipment with id 999 not found")));

        verify(beerOrderShipmentService).deleteBeerOrderShipmentById(999);
    }

    @Test
    void createBeerOrderShipment_WithMalformedJson_ShouldReturnBadRequest() throws Exception {
        // Given - Malformed JSON
        String malformedJson = """
                {
                    "shipmentDate": "2023-12-01T10:00:00",
                    "carrier": "FedEx",
                    "trackingNumber": "123456789",
                    "beerOrderId": 1
                // Missing closing bracket
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/beer-order-shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest());

        verify(beerOrderShipmentService, never()).createBeerOrderShipment(any());
    }

    @Test
    void getAllBeerOrderShipments_WithEmptyResult_ShouldReturnEmptyList() throws Exception {
        // Given
        when(beerOrderShipmentService.getAllBeerOrderShipments()).thenReturn(List.of());

        // When & Then
        mockMvc.perform(get("/api/v1/beer-order-shipments"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(0)));

        verify(beerOrderShipmentService).getAllBeerOrderShipments();
    }
}