package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderLine;
import guru.springframework.juniemvc.exceptions.BeerNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.InsufficientInventoryException;
import guru.springframework.juniemvc.exceptions.InvalidOrderStatusException;
import guru.springframework.juniemvc.mappers.BeerOrderMapper;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import guru.springframework.juniemvc.repositories.BeerOrderRepository;
import guru.springframework.juniemvc.repositories.BeerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BeerOrderServiceImpl
 */
@ExtendWith(MockitoExtension.class)
class BeerOrderServiceImplTest {

    @Mock
    private BeerOrderRepository beerOrderRepository;

    @Mock
    private BeerRepository beerRepository;

    @Mock
    private BeerOrderMapper beerOrderMapper;

    @InjectMocks
    private BeerOrderServiceImpl beerOrderService;

    private Beer testBeer;
    private BeerOrder testBeerOrder;
    private BeerOrderDto testBeerOrderDto;
    private CreateBeerOrderCommand testCreateCommand;

    @BeforeEach
    void setUp() {
        // Setup test beer
        testBeer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456789")
                .quantityOnHand(100)
                .price(new BigDecimal("12.99"))
                .build();

        // Setup test beer order
        testBeerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .beerOrderLines(new HashSet<>())
                .build();

        // Setup test beer order DTO
        testBeerOrderDto = new BeerOrderDto(
                1,
                1,
                "CUSTOMER-123",
                new BigDecimal("25.98"),
                "PENDING",
                LocalDateTime.now(),
                LocalDateTime.now(),
                Set.of()
        );

        // Setup test create command
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 2);
        testCreateCommand = new CreateBeerOrderCommand("CUSTOMER-123", List.of(lineCommand));
    }

    @Test
    void getAllBeerOrders_ShouldReturnAllOrders() {
        // Given
        List<BeerOrder> orders = List.of(testBeerOrder);
        List<BeerOrderDto> orderDtos = List.of(testBeerOrderDto);

        when(beerOrderRepository.findAllWithOrderLines()).thenReturn(orders);
        when(beerOrderMapper.toDtoList(orders)).thenReturn(orderDtos);

        // When
        List<BeerOrderDto> result = beerOrderService.getAllBeerOrders();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(testBeerOrderDto);
        verify(beerOrderRepository).findAllWithOrderLines();
        verify(beerOrderMapper).toDtoList(orders);
    }

    @Test
    void getBeerOrderById_WhenOrderExists_ShouldReturnOrder() {
        // Given
        when(beerOrderRepository.findByIdWithOrderLines(1)).thenReturn(testBeerOrder);
        when(beerOrderMapper.toDto(testBeerOrder)).thenReturn(testBeerOrderDto);

        // When
        Optional<BeerOrderDto> result = beerOrderService.getBeerOrderById(1);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testBeerOrderDto);
        verify(beerOrderRepository).findByIdWithOrderLines(1);
        verify(beerOrderMapper).toDto(testBeerOrder);
    }

    @Test
    void getBeerOrderById_WhenOrderNotExists_ShouldReturnEmpty() {
        // Given
        when(beerOrderRepository.findByIdWithOrderLines(999)).thenReturn(null);

        // When
        Optional<BeerOrderDto> result = beerOrderService.getBeerOrderById(999);

        // Then
        assertThat(result).isEmpty();
        verify(beerOrderRepository).findByIdWithOrderLines(999);
        verify(beerOrderMapper, never()).toDto(any());
    }

    @Test
    void getBeerOrdersByCustomerRef_ShouldReturnCustomerOrders() {
        // Given
        List<BeerOrder> orders = List.of(testBeerOrder);
        List<BeerOrderDto> orderDtos = List.of(testBeerOrderDto);

        when(beerOrderRepository.findByCustomerRef("CUSTOMER-123")).thenReturn(orders);
        when(beerOrderMapper.toDtoList(orders)).thenReturn(orderDtos);

        // When
        List<BeerOrderDto> result = beerOrderService.getBeerOrdersByCustomerRef("CUSTOMER-123");

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.get(0)).isEqualTo(testBeerOrderDto);
        verify(beerOrderRepository).findByCustomerRef("CUSTOMER-123");
        verify(beerOrderMapper).toDtoList(orders);
    }

    @Test
    void createBeerOrder_WithValidCommand_ShouldCreateOrder() {
        // Given
        when(beerRepository.findById(1)).thenReturn(Optional.of(testBeer));
        when(beerOrderRepository.save(any(BeerOrder.class))).thenReturn(testBeerOrder);
        when(beerOrderMapper.toDto(testBeerOrder)).thenReturn(testBeerOrderDto);

        // When
        BeerOrderDto result = beerOrderService.createBeerOrder(testCreateCommand);

        // Then
        assertThat(result).isEqualTo(testBeerOrderDto);
        verify(beerRepository).findById(1);
        verify(beerOrderRepository).save(any(BeerOrder.class));
        verify(beerOrderMapper).toDto(testBeerOrder);
    }

    @Test
    void createBeerOrder_WithNonExistentBeer_ShouldThrowException() {
        // Given
        when(beerRepository.findById(1)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> beerOrderService.createBeerOrder(testCreateCommand))
                .isInstanceOf(BeerNotFoundException.class)
                .hasMessageContaining("Beer not found with id: 1");

        verify(beerRepository).findById(1);
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void createBeerOrder_WithInsufficientInventory_ShouldThrowException() {
        // Given
        Beer lowInventoryBeer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .quantityOnHand(1) // Less than requested quantity of 2
                .price(new BigDecimal("12.99"))
                .build();

        when(beerRepository.findById(1)).thenReturn(Optional.of(lowInventoryBeer));

        // When & Then
        assertThatThrownBy(() -> beerOrderService.createBeerOrder(testCreateCommand))
                .isInstanceOf(InsufficientInventoryException.class)
                .hasMessageContaining("Insufficient inventory for beer ID 1");

        verify(beerRepository).findById(1);
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void createBeerOrder_WithEmptyCustomerRef_ShouldThrowException() {
        // Given
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 2);
        CreateBeerOrderCommand invalidCommand = new CreateBeerOrderCommand("", List.of(lineCommand));

        // When & Then
        assertThatThrownBy(() -> beerOrderService.createBeerOrder(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Customer reference cannot be empty");

        verify(beerRepository, never()).findById(anyInt());
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void createBeerOrder_WithEmptyOrderLines_ShouldThrowException() {
        // Given
        CreateBeerOrderCommand invalidCommand = new CreateBeerOrderCommand("CUSTOMER-123", List.of());

        // When & Then
        assertThatThrownBy(() -> beerOrderService.createBeerOrder(invalidCommand))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Order must contain at least one line item");

        verify(beerRepository, never()).findById(anyInt());
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void updateBeerOrderStatus_WithValidTransition_ShouldUpdateStatus() {
        // Given
        when(beerOrderRepository.findById(1)).thenReturn(Optional.of(testBeerOrder));
        when(beerOrderRepository.save(any(BeerOrder.class))).thenReturn(testBeerOrder);
        when(beerOrderMapper.toDto(testBeerOrder)).thenReturn(testBeerOrderDto);

        // When
        BeerOrderDto result = beerOrderService.updateBeerOrderStatus(1, "CONFIRMED");

        // Then
        assertThat(result).isEqualTo(testBeerOrderDto);
        verify(beerOrderRepository).findById(1);
        verify(beerOrderRepository).save(any(BeerOrder.class));
        verify(beerOrderMapper).toDto(testBeerOrder);
    }

    @Test
    void updateBeerOrderStatus_WithInvalidStatus_ShouldThrowException() {
        // When & Then
        assertThatThrownBy(() -> beerOrderService.updateBeerOrderStatus(1, "INVALID_STATUS"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid order status: INVALID_STATUS");

        verify(beerOrderRepository, never()).findById(anyInt());
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void updateBeerOrderStatus_WithNonExistentOrder_ShouldThrowException() {
        // Given
        when(beerOrderRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> beerOrderService.updateBeerOrderStatus(999, "CONFIRMED"))
                .isInstanceOf(BeerOrderNotFoundException.class)
                .hasMessageContaining("Beer order not found with id: 999");

        verify(beerOrderRepository).findById(999);
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void updateBeerOrderStatus_WithInvalidTransition_ShouldThrowException() {
        // Given
        BeerOrder shippedOrder = BeerOrder.builder()
                .id(1)
                .status("SHIPPED")
                .build();

        when(beerOrderRepository.findById(1)).thenReturn(Optional.of(shippedOrder));

        // When & Then
        assertThatThrownBy(() -> beerOrderService.updateBeerOrderStatus(1, "PENDING"))
                .isInstanceOf(InvalidOrderStatusException.class)
                .hasMessageContaining("Invalid status transition from 'SHIPPED' to 'PENDING'");

        verify(beerOrderRepository).findById(1);
        verify(beerOrderRepository, never()).save(any());
    }

    @Test
    void deleteBeerOrderById_WhenOrderExists_ShouldDeleteOrder() {
        // Given
        when(beerOrderRepository.existsById(1)).thenReturn(true);

        // When
        beerOrderService.deleteBeerOrderById(1);

        // Then
        verify(beerOrderRepository).existsById(1);
        verify(beerOrderRepository).deleteById(1);
    }

    @Test
    void deleteBeerOrderById_WhenOrderNotExists_ShouldThrowException() {
        // Given
        when(beerOrderRepository.existsById(999)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> beerOrderService.deleteBeerOrderById(999))
                .isInstanceOf(BeerOrderNotFoundException.class)
                .hasMessageContaining("Beer order not found with id: 999");

        verify(beerOrderRepository).existsById(999);
        verify(beerOrderRepository, never()).deleteById(anyInt());
    }

    @Test
    void createBeerOrder_ShouldCalculateCorrectPaymentAmount() {
        // Given
        CreateBeerOrderLineCommand line1 = new CreateBeerOrderLineCommand(1, 2); // 2 * 12.99 = 25.98
        CreateBeerOrderLineCommand line2 = new CreateBeerOrderLineCommand(1, 1); // 1 * 12.99 = 12.99
        CreateBeerOrderCommand command = new CreateBeerOrderCommand("CUSTOMER-123", List.of(line1, line2));

        when(beerRepository.findById(1)).thenReturn(Optional.of(testBeer));
        when(beerOrderRepository.save(any(BeerOrder.class))).thenAnswer(invocation -> {
            BeerOrder order = invocation.getArgument(0);
            // Verify the payment amount was calculated correctly
            assertThat(order.getPaymentAmount()).isEqualTo(new BigDecimal("38.97")); // 25.98 + 12.99
            return order;
        });
        when(beerOrderMapper.toDto(any(BeerOrder.class))).thenReturn(testBeerOrderDto);

        // When
        beerOrderService.createBeerOrder(command);

        // Then
        verify(beerOrderRepository).save(any(BeerOrder.class));
    }
}