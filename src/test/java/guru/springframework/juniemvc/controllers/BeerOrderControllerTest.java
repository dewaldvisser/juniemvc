package guru.springframework.juniemvc.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.InsufficientInventoryException;
import guru.springframework.juniemvc.exceptions.InvalidOrderStatusException;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.services.BeerOrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for BeerOrderController
 */
@WebMvcTest(BeerOrderController.class)
class BeerOrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BeerOrderService beerOrderService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllBeerOrders_ShouldReturnAllOrders() throws Exception {
        // Given
        BeerOrderDto orderDto = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "PENDING",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );
        List<BeerOrderDto> orders = List.of(orderDto);

        when(beerOrderService.getAllBeerOrders()).thenReturn(orders);

        // When & Then
        mockMvc.perform(get("/api/v1/beer-orders"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id", is(1)))
                .andExpect(jsonPath("$[0].customerRef", is("CUSTOMER-123")))
                .andExpect(jsonPath("$[0].status", is("PENDING")))
                .andExpect(jsonPath("$[0].paymentAmount", is(25.98)));

        verify(beerOrderService).getAllBeerOrders();
    }

    @Test
    void getAllBeerOrders_WithCustomerRefFilter_ShouldReturnFilteredOrders() throws Exception {
        // Given
        BeerOrderDto orderDto = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "PENDING",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );
        List<BeerOrderDto> orders = List.of(orderDto);

        when(beerOrderService.getBeerOrdersByCustomerRef("CUSTOMER-123")).thenReturn(orders);

        // When & Then
        mockMvc.perform(get("/api/v1/beer-orders")
                        .param("customerRef", "CUSTOMER-123"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].customerRef", is("CUSTOMER-123")));

        verify(beerOrderService).getBeerOrdersByCustomerRef("CUSTOMER-123");
        verify(beerOrderService, never()).getAllBeerOrders();
    }

    @Test
    void getBeerOrderById_WhenOrderExists_ShouldReturnOrder() throws Exception {
        // Given
        BeerOrderDto orderDto = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "PENDING",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );

        when(beerOrderService.getBeerOrderById(1)).thenReturn(Optional.of(orderDto));

        // When & Then
        mockMvc.perform(get("/api/v1/beer-orders/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.customerRef", is("CUSTOMER-123")))
                .andExpect(jsonPath("$.status", is("PENDING")));

        verify(beerOrderService).getBeerOrderById(1);
    }

    @Test
    void getBeerOrderById_WhenOrderNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        when(beerOrderService.getBeerOrderById(999)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/beer-orders/999"))
                .andExpect(status().isNotFound());

        verify(beerOrderService).getBeerOrderById(999);
    }

    @Test
    void createBeerOrder_WithValidCommand_ShouldCreateOrder() throws Exception {
        // Given
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 2);
        CreateBeerOrderCommand command = new CreateBeerOrderCommand("CUSTOMER-123", List.of(lineCommand));

        BeerOrderDto createdOrder = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "PENDING",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );

        when(beerOrderService.createBeerOrder(any(CreateBeerOrderCommand.class))).thenReturn(createdOrder);

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.customerRef", is("CUSTOMER-123")))
                .andExpect(jsonPath("$.status", is("PENDING")));

        verify(beerOrderService).createBeerOrder(any(CreateBeerOrderCommand.class));
    }

    @Test
    void createBeerOrder_WithInvalidCommand_ShouldReturnBadRequest() throws Exception {
        // Given - Invalid command with empty customer ref
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 2);
        CreateBeerOrderCommand invalidCommand = new CreateBeerOrderCommand("", List.of(lineCommand));

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors.customerRef", containsString("required")));

        verify(beerOrderService, never()).createBeerOrder(any());
    }

    @Test
    void createBeerOrder_WithEmptyOrderLines_ShouldReturnBadRequest() throws Exception {
        // Given - Invalid command with empty order lines
        CreateBeerOrderCommand invalidCommand = new CreateBeerOrderCommand("CUSTOMER-123", List.of());

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors.orderLines", containsString("at least one")));

        verify(beerOrderService, never()).createBeerOrder(any());
    }

    @Test
    void createBeerOrder_WithInvalidOrderLineQuantity_ShouldReturnBadRequest() throws Exception {
        // Given - Invalid command with negative quantity
        CreateBeerOrderLineCommand invalidLineCommand = new CreateBeerOrderLineCommand(1, -1);
        CreateBeerOrderCommand invalidCommand = new CreateBeerOrderCommand("CUSTOMER-123", List.of(invalidLineCommand));

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCommand)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")));

        verify(beerOrderService, never()).createBeerOrder(any());
    }

    @Test
    void createBeerOrder_WithNonExistentBeer_ShouldReturnNotFound() throws Exception {
        // Given
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(999, 2);
        CreateBeerOrderCommand command = new CreateBeerOrderCommand("CUSTOMER-123", List.of(lineCommand));

        when(beerOrderService.createBeerOrder(any(CreateBeerOrderCommand.class)))
                .thenThrow(new BeerNotFoundException(999));

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer not found with id: 999")));

        verify(beerOrderService).createBeerOrder(any(CreateBeerOrderCommand.class));
    }

    @Test
    void createBeerOrder_WithInsufficientInventory_ShouldReturnBadRequest() throws Exception {
        // Given
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 100);
        CreateBeerOrderCommand command = new CreateBeerOrderCommand("CUSTOMER-123", List.of(lineCommand));

        when(beerOrderService.createBeerOrder(any(CreateBeerOrderCommand.class)))
                .thenThrow(new InsufficientInventoryException(1, 100, 10));

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(command)))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Insufficient Inventory")))
                .andExpect(jsonPath("$.detail", containsString("Insufficient inventory")));

        verify(beerOrderService).createBeerOrder(any(CreateBeerOrderCommand.class));
    }

    @Test
    void updateBeerOrderStatus_WithValidStatus_ShouldUpdateOrder() throws Exception {
        // Given
        BeerOrderDto updatedOrder = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "CONFIRMED",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );

        when(beerOrderService.updateBeerOrderStatus(1, "CONFIRMED")).thenReturn(updatedOrder);

        String statusRequest = """
                {
                    "status": "CONFIRMED"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/v1/beer-orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.status", is("CONFIRMED")));

        verify(beerOrderService).updateBeerOrderStatus(1, "CONFIRMED");
    }

    @Test
    void updateBeerOrderStatus_WithInvalidStatus_ShouldReturnBadRequest() throws Exception {
        // Given
        String invalidStatusRequest = """
                {
                    "status": ""
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/v1/beer-orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidStatusRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Validation Error")))
                .andExpect(jsonPath("$.validationErrors.status", containsString("required")));

        verify(beerOrderService, never()).updateBeerOrderStatus(anyInt(), any());
    }

    @Test
    void updateBeerOrderStatus_WithNonExistentOrder_ShouldReturnNotFound() throws Exception {
        // Given
        when(beerOrderService.updateBeerOrderStatus(999, "CONFIRMED"))
                .thenThrow(new BeerOrderNotFoundException(999));

        String statusRequest = """
                {
                    "status": "CONFIRMED"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/v1/beer-orders/999/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Order Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer order not found with id: 999")));

        verify(beerOrderService).updateBeerOrderStatus(999, "CONFIRMED");
    }

    @Test
    void updateBeerOrderStatus_WithInvalidTransition_ShouldReturnBadRequest() throws Exception {
        // Given
        when(beerOrderService.updateBeerOrderStatus(1, "PENDING"))
                .thenThrow(new InvalidOrderStatusException("SHIPPED", "PENDING"));

        String statusRequest = """
                {
                    "status": "PENDING"
                }
                """;

        // When & Then
        mockMvc.perform(put("/api/v1/beer-orders/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(statusRequest))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Invalid Order Status")))
                .andExpect(jsonPath("$.detail", containsString("Invalid status transition")));

        verify(beerOrderService).updateBeerOrderStatus(1, "PENDING");
    }

    @Test
    void deleteBeerOrder_WhenOrderExists_ShouldDeleteOrder() throws Exception {
        // Given
        doNothing().when(beerOrderService).deleteBeerOrderById(1);

        // When & Then
        mockMvc.perform(delete("/api/v1/beer-orders/1"))
                .andExpect(status().isNoContent());

        verify(beerOrderService).deleteBeerOrderById(1);
    }

    @Test
    void deleteBeerOrder_WhenOrderNotExists_ShouldReturnNotFound() throws Exception {
        // Given
        doThrow(new BeerOrderNotFoundException(999)).when(beerOrderService).deleteBeerOrderById(999);

        // When & Then
        mockMvc.perform(delete("/api/v1/beer-orders/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title", is("Beer Order Not Found")))
                .andExpect(jsonPath("$.detail", containsString("Beer order not found with id: 999")));

        verify(beerOrderService).deleteBeerOrderById(999);
    }

    @Test
    void createBeerOrder_WithMalformedJson_ShouldReturnBadRequest() throws Exception {
        // Given - Malformed JSON
        String malformedJson = """
                {
                    "customerRef": "CUSTOMER-123",
                    "orderLines": [
                        {
                            "beerId": 1,
                            "orderQuantity": 2
                        }
                    // Missing closing bracket
                """;

        // When & Then
        mockMvc.perform(post("/api/v1/beer-orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedJson))
                .andExpect(status().isBadRequest());

        verify(beerOrderService, never()).createBeerOrder(any());
    }

    @Test
    void getAllBeerOrders_WithEmptyCustomerRef_ShouldReturnAllOrders() throws Exception {
        // Given
        BeerOrderDto orderDto = new BeerOrderDto(
                1, 1, "CUSTOMER-123", null, new BigDecimal("25.98"), "PENDING",
                LocalDateTime.now(), LocalDateTime.now(), Set.of(), Set.of()
        );
        List<BeerOrderDto> orders = List.of(orderDto);

        when(beerOrderService.getAllBeerOrders()).thenReturn(orders);

        // When & Then
        mockMvc.perform(get("/api/v1/beer-orders")
                        .param("customerRef", "   ")) // Empty/whitespace customer ref
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$", hasSize(1)));

        verify(beerOrderService).getAllBeerOrders();
        verify(beerOrderService, never()).getBeerOrdersByCustomerRef(any());
    }
}
