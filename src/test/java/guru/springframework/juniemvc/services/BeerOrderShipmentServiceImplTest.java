package guru.springframework.juniemvc.services;

import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderShipment;
import guru.springframework.juniemvc.exceptions.BeerOrderNotFoundException;
import guru.springframework.juniemvc.exceptions.BeerOrderShipmentNotFoundException;
import guru.springframework.juniemvc.mappers.BeerOrderShipmentMapper;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.repositories.BeerOrderRepository;
import guru.springframework.juniemvc.repositories.BeerOrderShipmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BeerOrderShipmentServiceImpl
 */
@ExtendWith(MockitoExtension.class)
class BeerOrderShipmentServiceImplTest {

    @Mock
    private BeerOrderShipmentRepository beerOrderShipmentRepository;

    @Mock
    private BeerOrderRepository beerOrderRepository;

    @Mock
    private BeerOrderShipmentMapper beerOrderShipmentMapper;

    @InjectMocks
    private BeerOrderShipmentServiceImpl beerOrderShipmentService;

    private BeerOrder testBeerOrder;
    private BeerOrderShipment testBeerOrderShipment;
    private BeerOrderShipmentDto testBeerOrderShipmentDto;
    private CreateBeerOrderShipmentCommand testCreateCommand;
    private UpdateBeerOrderShipmentCommand testUpdateCommand;

    @BeforeEach
    void setUp() {
        // Setup test beer order
        testBeerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        // Setup test beer order shipment
        testBeerOrderShipment = BeerOrderShipment.builder()
                .id(1)
                .version(1)
                .shipmentDate(LocalDateTime.of(2023, 12, 1, 10, 0))
                .carrier("FedEx")
                .trackingNumber("123456789")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrder(testBeerOrder)
                .build();

        // Setup test DTO
        testBeerOrderShipmentDto = new BeerOrderShipmentDto(
                1,
                1,
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                1,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // Setup test commands
        testCreateCommand = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                1
        );

        testUpdateCommand = new UpdateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 2, 11, 0),
                "UPS",
                "987654321"
        );
    }

    @Test
    void getAllBeerOrderShipments_ShouldReturnAllShipments() {
        // Given
        List<BeerOrderShipment> shipments = List.of(testBeerOrderShipment);
        List<BeerOrderShipmentDto> shipmentDtos = List.of(testBeerOrderShipmentDto);

        when(beerOrderShipmentRepository.findAll()).thenReturn(shipments);
        when(beerOrderShipmentMapper.entityToDto(testBeerOrderShipment)).thenReturn(testBeerOrderShipmentDto);

        // When
        List<BeerOrderShipmentDto> result = beerOrderShipmentService.getAllBeerOrderShipments();

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isEqualTo(testBeerOrderShipmentDto);
        verify(beerOrderShipmentRepository).findAll();
        verify(beerOrderShipmentMapper).entityToDto(testBeerOrderShipment);
    }

    @Test
    void getBeerOrderShipmentById_WhenShipmentExists_ShouldReturnShipment() {
        // Given
        when(beerOrderShipmentRepository.findById(1)).thenReturn(Optional.of(testBeerOrderShipment));
        when(beerOrderShipmentMapper.entityToDto(testBeerOrderShipment)).thenReturn(testBeerOrderShipmentDto);

        // When
        Optional<BeerOrderShipmentDto> result = beerOrderShipmentService.getBeerOrderShipmentById(1);

        // Then
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(testBeerOrderShipmentDto);
        verify(beerOrderShipmentRepository).findById(1);
        verify(beerOrderShipmentMapper).entityToDto(testBeerOrderShipment);
    }

    @Test
    void getBeerOrderShipmentById_WhenShipmentNotExists_ShouldReturnEmpty() {
        // Given
        when(beerOrderShipmentRepository.findById(999)).thenReturn(Optional.empty());

        // When
        Optional<BeerOrderShipmentDto> result = beerOrderShipmentService.getBeerOrderShipmentById(999);

        // Then
        assertThat(result).isEmpty();
        verify(beerOrderShipmentRepository).findById(999);
        verify(beerOrderShipmentMapper, never()).entityToDto(any());
    }

    @Test
    void getBeerOrderShipmentsByBeerOrderId_ShouldReturnFilteredShipments() {
        // Given
        List<BeerOrderShipment> shipments = List.of(testBeerOrderShipment);

        when(beerOrderShipmentRepository.findByBeerOrderId(1)).thenReturn(shipments);
        when(beerOrderShipmentMapper.entityToDto(testBeerOrderShipment)).thenReturn(testBeerOrderShipmentDto);

        // When
        List<BeerOrderShipmentDto> result = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(1);

        // Then
        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isEqualTo(testBeerOrderShipmentDto);
        verify(beerOrderShipmentRepository).findByBeerOrderId(1);
        verify(beerOrderShipmentMapper).entityToDto(testBeerOrderShipment);
    }

    @Test
    void createBeerOrderShipment_WithValidCommand_ShouldCreateShipment() {
        // Given
        when(beerOrderRepository.findById(1)).thenReturn(Optional.of(testBeerOrder));
        when(beerOrderShipmentMapper.commandToEntity(testCreateCommand)).thenReturn(testBeerOrderShipment);
        when(beerOrderShipmentRepository.save(testBeerOrderShipment)).thenReturn(testBeerOrderShipment);
        when(beerOrderShipmentMapper.entityToDto(testBeerOrderShipment)).thenReturn(testBeerOrderShipmentDto);

        // When
        BeerOrderShipmentDto result = beerOrderShipmentService.createBeerOrderShipment(testCreateCommand);

        // Then
        assertThat(result).isEqualTo(testBeerOrderShipmentDto);
        verify(beerOrderRepository).findById(1);
        verify(beerOrderShipmentMapper).commandToEntity(testCreateCommand);
        verify(beerOrderShipmentRepository).save(testBeerOrderShipment);
        verify(beerOrderShipmentMapper).entityToDto(testBeerOrderShipment);
    }

    @Test
    void createBeerOrderShipment_WithNonExistentBeerOrder_ShouldThrowException() {
        // Given
        when(beerOrderRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> beerOrderShipmentService.createBeerOrderShipment(
                new CreateBeerOrderShipmentCommand(
                        LocalDateTime.now(),
                        "FedEx",
                        "123456789",
                        999
                )
        ))
                .isInstanceOf(BeerOrderNotFoundException.class)
                .hasMessageContaining("Beer order not found with id: 999");

        verify(beerOrderRepository).findById(999);
        verify(beerOrderShipmentRepository, never()).save(any());
    }

    @Test
    void updateBeerOrderShipment_WithValidData_ShouldUpdateShipment() {
        // Given
        when(beerOrderShipmentRepository.findById(1)).thenReturn(Optional.of(testBeerOrderShipment));
        when(beerOrderShipmentRepository.save(testBeerOrderShipment)).thenReturn(testBeerOrderShipment);
        when(beerOrderShipmentMapper.entityToDto(testBeerOrderShipment)).thenReturn(testBeerOrderShipmentDto);

        // When
        BeerOrderShipmentDto result = beerOrderShipmentService.updateBeerOrderShipment(1, testUpdateCommand);

        // Then
        assertThat(result).isEqualTo(testBeerOrderShipmentDto);
        verify(beerOrderShipmentRepository).findById(1);
        verify(beerOrderShipmentMapper).updateEntityFromCommand(testUpdateCommand, testBeerOrderShipment);
        verify(beerOrderShipmentRepository).save(testBeerOrderShipment);
        verify(beerOrderShipmentMapper).entityToDto(testBeerOrderShipment);
    }

    @Test
    void updateBeerOrderShipment_WithNonExistentShipment_ShouldThrowException() {
        // Given
        when(beerOrderShipmentRepository.findById(999)).thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> beerOrderShipmentService.updateBeerOrderShipment(999, testUpdateCommand))
                .isInstanceOf(BeerOrderShipmentNotFoundException.class)
                .hasMessageContaining("Beer order shipment with id 999 not found");

        verify(beerOrderShipmentRepository).findById(999);
        verify(beerOrderShipmentRepository, never()).save(any());
    }

    @Test
    void deleteBeerOrderShipmentById_WhenShipmentExists_ShouldDeleteShipment() {
        // Given
        when(beerOrderShipmentRepository.existsById(1)).thenReturn(true);

        // When
        beerOrderShipmentService.deleteBeerOrderShipmentById(1);

        // Then
        verify(beerOrderShipmentRepository).existsById(1);
        verify(beerOrderShipmentRepository).deleteById(1);
    }

    @Test
    void deleteBeerOrderShipmentById_WhenShipmentNotExists_ShouldThrowException() {
        // Given
        when(beerOrderShipmentRepository.existsById(999)).thenReturn(false);

        // When & Then
        assertThatThrownBy(() -> beerOrderShipmentService.deleteBeerOrderShipmentById(999))
                .isInstanceOf(BeerOrderShipmentNotFoundException.class)
                .hasMessageContaining("Beer order shipment with id 999 not found");

        verify(beerOrderShipmentRepository).existsById(999);
        verify(beerOrderShipmentRepository, never()).deleteById(anyInt());
    }

    @Test
    void createBeerOrderShipment_WithNullCommand_ShouldThrowNullPointerException() {
        // When & Then
        assertThatThrownBy(() -> beerOrderShipmentService.createBeerOrderShipment(null))
                .isInstanceOf(NullPointerException.class);

        verify(beerOrderRepository, never()).findById(anyInt());
        verify(beerOrderShipmentRepository, never()).save(any());
    }


    @Test
    void getAllBeerOrderShipments_WithEmptyRepository_ShouldReturnEmptyList() {
        // Given
        when(beerOrderShipmentRepository.findAll()).thenReturn(List.of());

        // When
        List<BeerOrderShipmentDto> result = beerOrderShipmentService.getAllBeerOrderShipments();

        // Then
        assertThat(result).isEmpty();
        verify(beerOrderShipmentRepository).findAll();
        verify(beerOrderShipmentMapper, never()).entityToDto(any());
    }

    @Test
    void getBeerOrderShipmentsByBeerOrderId_WithEmptyResult_ShouldReturnEmptyList() {
        // Given
        when(beerOrderShipmentRepository.findByBeerOrderId(999)).thenReturn(List.of());

        // When
        List<BeerOrderShipmentDto> result = beerOrderShipmentService.getBeerOrderShipmentsByBeerOrderId(999);

        // Then
        assertThat(result).isEmpty();
        verify(beerOrderShipmentRepository).findByBeerOrderId(999);
        verify(beerOrderShipmentMapper, never()).entityToDto(any());
    }
}