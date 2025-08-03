package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderShipment;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for BeerOrderShipmentMapper
 */
@SpringBootTest
class BeerOrderShipmentMapperTest {

    @Autowired
    private BeerOrderShipmentMapper beerOrderShipmentMapper;

    @Test
    void entityToDto_ShouldMapEntityToDto() {
        // Given
        BeerOrder beerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        BeerOrderShipment entity = BeerOrderShipment.builder()
                .id(1)
                .version(1)
                .shipmentDate(LocalDateTime.of(2023, 12, 1, 10, 0))
                .carrier("FedEx")
                .trackingNumber("123456789")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrder(beerOrder)
                .build();

        // When
        BeerOrderShipmentDto dto = beerOrderShipmentMapper.entityToDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.version()).isEqualTo(entity.getVersion());
        assertThat(dto.shipmentDate()).isEqualTo(entity.getShipmentDate());
        assertThat(dto.carrier()).isEqualTo(entity.getCarrier());
        assertThat(dto.trackingNumber()).isEqualTo(entity.getTrackingNumber());
        assertThat(dto.createdDate()).isEqualTo(entity.getCreatedDate());
        assertThat(dto.updatedDate()).isEqualTo(entity.getUpdatedDate());
        assertThat(dto.beerOrderId()).isEqualTo(entity.getBeerOrder().getId());
    }

    @Test
    void entityToDto_WithNullBeerOrder_ShouldMapWithNullBeerOrderId() {
        // Given
        BeerOrderShipment entity = BeerOrderShipment.builder()
                .id(1)
                .shipmentDate(LocalDateTime.of(2023, 12, 1, 10, 0))
                .carrier("FedEx")
                .trackingNumber("123456789")
                .beerOrder(null)
                .build();

        // When
        BeerOrderShipmentDto dto = beerOrderShipmentMapper.entityToDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.beerOrderId()).isNull();
    }

    @Test
    void dtoToEntity_ShouldMapDtoToEntity() {
        // Given
        BeerOrderShipmentDto dto = new BeerOrderShipmentDto(
                1,
                1,
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                1,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // When
        BeerOrderShipment entity = beerOrderShipmentMapper.dtoToEntity(dto);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(dto.id());
        assertThat(entity.getVersion()).isEqualTo(dto.version());
        assertThat(entity.getShipmentDate()).isEqualTo(dto.shipmentDate());
        assertThat(entity.getCarrier()).isEqualTo(dto.carrier());
        assertThat(entity.getTrackingNumber()).isEqualTo(dto.trackingNumber());
        assertThat(entity.getCreatedDate()).isEqualTo(dto.createdDate());
        assertThat(entity.getUpdatedDate()).isEqualTo(dto.updatedDate());
        assertThat(entity.getBeerOrder()).isNotNull();
        assertThat(entity.getBeerOrder().getId()).isEqualTo(dto.beerOrderId());
    }

    @Test
    void commandToEntity_ShouldMapCommandToEntity() {
        // Given
        BeerOrder beerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        CreateBeerOrderShipmentCommand command = new CreateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789",
                beerOrder.getId()
        );

        // When
        BeerOrderShipment entity = beerOrderShipmentMapper.commandToEntity(command);
        entity.setBeerOrder(beerOrder);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getShipmentDate()).isEqualTo(command.shipmentDate());
        assertThat(entity.getCarrier()).isEqualTo(command.carrier());
        assertThat(entity.getTrackingNumber()).isEqualTo(command.trackingNumber());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrder()).isNotNull();
        assertThat(entity.getBeerOrder().getId()).isEqualTo(command.beerOrderId());
    }

    @Test
    void updateEntityFromCommand_ShouldUpdateExistingEntity() {
        // Given
        BeerOrder beerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        BeerOrderShipment existingEntity = BeerOrderShipment.builder()
                .id(1)
                .version(1)
                .shipmentDate(LocalDateTime.of(2023, 11, 1, 10, 0))
                .carrier("Old Carrier")
                .trackingNumber("OLD123")
                .createdDate(LocalDateTime.now().minusDays(1))
                .updatedDate(LocalDateTime.now().minusDays(1))
                .beerOrder(beerOrder)
                .build();

        UpdateBeerOrderShipmentCommand command = new UpdateBeerOrderShipmentCommand(
                LocalDateTime.of(2023, 12, 1, 10, 0),
                "FedEx",
                "123456789"
        );

        LocalDateTime originalCreatedDate = existingEntity.getCreatedDate();
        LocalDateTime originalUpdatedDate = existingEntity.getUpdatedDate();

        // When
        beerOrderShipmentMapper.updateEntityFromCommand(command, existingEntity);

        // Then
        assertThat(existingEntity.getId()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getVersion()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getShipmentDate()).isEqualTo(command.shipmentDate()); // Should be updated
        assertThat(existingEntity.getCarrier()).isEqualTo(command.carrier()); // Should be updated
        assertThat(existingEntity.getTrackingNumber()).isEqualTo(command.trackingNumber()); // Should be updated
        assertThat(existingEntity.getCreatedDate()).isEqualTo(originalCreatedDate); // Should not change
        assertThat(existingEntity.getUpdatedDate()).isEqualTo(originalUpdatedDate); // Should not change
        assertThat(existingEntity.getBeerOrder()).isEqualTo(beerOrder); // Should not change
    }

    @Test
    void entityToDto_WithNullEntity_ShouldReturnNull() {
        // When
        BeerOrderShipmentDto dto = beerOrderShipmentMapper.entityToDto(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void dtoToEntity_WithNullDto_ShouldReturnNull() {
        // When
        BeerOrderShipment entity = beerOrderShipmentMapper.dtoToEntity(null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void commandToEntity_WithNullCommand_ShouldReturnNull() {
        // When
        BeerOrderShipment entity = beerOrderShipmentMapper.commandToEntity(null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void updateEntityFromCommand_WithNullCommand_ShouldNotThrow() {
        // Given
        BeerOrderShipment entity = BeerOrderShipment.builder()
                .id(1)
                .carrier("Original Carrier")
                .build();

        // When/Then - should not throw exception
        beerOrderShipmentMapper.updateEntityFromCommand(null, entity);

        // Entity should remain unchanged
        assertThat(entity.getCarrier()).isEqualTo("Original Carrier");
    }

    @Test
    void updateEntityFromCommand_WithBothNulls_ShouldNotThrow() {
        // When/Then - should not throw exception
        beerOrderShipmentMapper.updateEntityFromCommand(null, null);
    }
}