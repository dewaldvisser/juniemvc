package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderLine;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for BeerOrderMapper
 */
@SpringBootTest
class BeerOrderMapperTest {

    @Autowired
    private BeerOrderMapper beerOrderMapper;

    @Test
    void toDto_ShouldMapEntityToDto() {
        // Given
        BeerOrder entity = BeerOrder.builder()
                .id(1)
                .version(1)
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .beerOrderLines(new HashSet<>())
                .build();

        // When
        BeerOrderDto dto = beerOrderMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.version()).isEqualTo(entity.getVersion());
        assertThat(dto.customerRef()).isEqualTo(entity.getCustomerRef());
        assertThat(dto.paymentAmount()).isEqualTo(entity.getPaymentAmount());
        assertThat(dto.status()).isEqualTo(entity.getStatus());
        assertThat(dto.createdDate()).isEqualTo(entity.getCreatedDate());
        assertThat(dto.updatedDate()).isEqualTo(entity.getUpdatedDate());
        assertThat(dto.beerOrderLines()).isNotNull();
    }

    @Test
    void toDto_WithOrderLines_ShouldMapOrderLines() {
        // Given
        Beer beer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .price(new BigDecimal("12.99"))
                .build();

        BeerOrderLine orderLine = BeerOrderLine.builder()
                .id(1)
                .beer(beer)
                .orderQuantity(2)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        BeerOrder entity = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .beerOrderLines(Set.of(orderLine))
                .build();

        // Set bidirectional relationship
        orderLine.setBeerOrder(entity);

        // When
        BeerOrderDto dto = beerOrderMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.beerOrderLines()).hasSize(1);

        var orderLineDto = dto.beerOrderLines().iterator().next();
        assertThat(orderLineDto.id()).isEqualTo(orderLine.getId());
        assertThat(orderLineDto.beerId()).isEqualTo(beer.getId());
        assertThat(orderLineDto.orderQuantity()).isEqualTo(orderLine.getOrderQuantity());
        assertThat(orderLineDto.quantityAllocated()).isEqualTo(orderLine.getQuantityAllocated());
        assertThat(orderLineDto.status()).isEqualTo(orderLine.getStatus());
    }

    @Test
    void toEntity_ShouldMapDtoToEntity() {
        // Given
        BeerOrderDto dto = new BeerOrderDto(
                1,
                1,
                "CUSTOMER-123",
                null,
                new BigDecimal("25.98"),
                "PENDING",
                LocalDateTime.now(),
                LocalDateTime.now(),
                Set.of(),
                Set.of()
        );

        // When
        BeerOrder entity = beerOrderMapper.toEntity(dto);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getCustomerRef()).isEqualTo(dto.customerRef());
        assertThat(entity.getPaymentAmount()).isEqualTo(dto.paymentAmount());
        assertThat(entity.getStatus()).isEqualTo(dto.status());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrderLines()).isNotNull();
    }

    @Test
    void toEntity_FromCommand_ShouldMapCommandToEntity() {
        // Given
        CreateBeerOrderLineCommand lineCommand = new CreateBeerOrderLineCommand(1, 2);
        CreateBeerOrderCommand command = new CreateBeerOrderCommand(
                "CUSTOMER-123",
                List.of(lineCommand)
        );

        // When
        BeerOrder entity = beerOrderMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getCustomerRef()).isEqualTo(command.customerRef());
        assertThat(entity.getPaymentAmount()).isNull(); // Should be ignored
        assertThat(entity.getStatus()).isEqualTo("PENDING"); // Should be set to constant
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrderLines()).isNotNull();
        assertThat(entity.getBeerOrderLines()).hasSize(1);

        var orderLine = entity.getBeerOrderLines().iterator().next();
        assertThat(orderLine.getOrderQuantity()).isEqualTo(lineCommand.orderQuantity());
        assertThat(orderLine.getQuantityAllocated()).isEqualTo(0); // Should be set to constant
        assertThat(orderLine.getStatus()).isEqualTo("PENDING"); // Should be set to constant
    }

    @Test
    void toDtoList_ShouldMapEntityListToDtoList() {
        // Given
        BeerOrder entity1 = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .paymentAmount(new BigDecimal("25.98"))
                .status("PENDING")
                .beerOrderLines(new HashSet<>())
                .build();

        BeerOrder entity2 = BeerOrder.builder()
                .id(2)
                .customerRef("CUSTOMER-456")
                .paymentAmount(new BigDecimal("15.99"))
                .status("CONFIRMED")
                .beerOrderLines(new HashSet<>())
                .build();

        List<BeerOrder> entities = List.of(entity1, entity2);

        // When
        List<BeerOrderDto> dtos = beerOrderMapper.toDtoList(entities);

        // Then
        assertThat(dtos).hasSize(2);

        BeerOrderDto dto1 = dtos.getFirst();
        assertThat(dto1.id()).isEqualTo(entity1.getId());
        assertThat(dto1.customerRef()).isEqualTo(entity1.getCustomerRef());
        assertThat(dto1.status()).isEqualTo(entity1.getStatus());

        BeerOrderDto dto2 = dtos.get(1);
        assertThat(dto2.id()).isEqualTo(entity2.getId());
        assertThat(dto2.customerRef()).isEqualTo(entity2.getCustomerRef());
        assertThat(dto2.status()).isEqualTo(entity2.getStatus());
    }

    @Test
    void updateEntityFromDto_ShouldUpdateExistingEntity() {
        // Given
        BeerOrder existingEntity = BeerOrder.builder()
                .id(1)
                .version(1)
                .customerRef("OLD-CUSTOMER")
                .paymentAmount(new BigDecimal("10.00"))
                .status("PENDING")
                .createdDate(LocalDateTime.now().minusDays(1))
                .updatedDate(LocalDateTime.now().minusDays(1))
                .beerOrderLines(new HashSet<>())
                .build();

        BeerOrderDto dto = new BeerOrderDto(
                999, // Should be ignored
                999, // Should be ignored
                "NEW-CUSTOMER",
                null,
                new BigDecimal("50.00"),
                "CONFIRMED",
                LocalDateTime.now(), // Should be ignored
                LocalDateTime.now(), // Should be ignored
                Set.of(),
                Set.of()
        );

        LocalDateTime originalCreatedDate = existingEntity.getCreatedDate();
        LocalDateTime originalUpdatedDate = existingEntity.getUpdatedDate();

        // When
        beerOrderMapper.updateEntityFromDto(dto, existingEntity);

        // Then
        assertThat(existingEntity.getId()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getVersion()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getCustomerRef()).isEqualTo("NEW-CUSTOMER"); // Should be updated
        assertThat(existingEntity.getPaymentAmount()).isEqualTo(new BigDecimal("50.00")); // Should be updated
        assertThat(existingEntity.getStatus()).isEqualTo("CONFIRMED"); // Should be updated
        assertThat(existingEntity.getCreatedDate()).isEqualTo(originalCreatedDate); // Should not change
        assertThat(existingEntity.getUpdatedDate()).isEqualTo(originalUpdatedDate); // Should not change
    }

    @Test
    void toDto_WithNullEntity_ShouldReturnNull() {
        // When
        BeerOrderDto dto = beerOrderMapper.toDto(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void toEntity_WithNullDto_ShouldReturnNull() {
        // When
        BeerOrder entity = beerOrderMapper.toEntity((BeerOrderDto) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toEntity_WithNullCommand_ShouldReturnNull() {
        // When
        BeerOrder entity = beerOrderMapper.toEntity((CreateBeerOrderCommand) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toDtoList_WithNullList_ShouldReturnNull() {
        // When
        List<BeerOrderDto> dtos = beerOrderMapper.toDtoList(null);

        // Then
        assertThat(dtos).isNull();
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        // When
        List<BeerOrderDto> dtos = beerOrderMapper.toDtoList(List.of());

        // Then
        assertThat(dtos).isNotNull();
        assertThat(dtos).isEmpty();
    }
}
