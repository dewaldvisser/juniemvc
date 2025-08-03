package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.entities.BeerOrderLine;
import guru.springframework.juniemvc.models.BeerOrderLineDto;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Test for BeerOrderLineMapper
 */
@SpringBootTest
class BeerOrderLineMapperTest {

    @Autowired
    private BeerOrderLineMapper beerOrderLineMapper;

    @Test
    void toDto_ShouldMapEntityToDto() {
        // Given
        Beer beer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .beerStyle("IPA")
                .upc("123456789")
                .quantityOnHand(100)
                .price(new BigDecimal("12.99"))
                .build();

        BeerOrder beerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        BeerOrderLine entity = BeerOrderLine.builder()
                .id(1)
                .version(1)
                .beerOrder(beerOrder)
                .beer(beer)
                .orderQuantity(5)
                .quantityAllocated(2)
                .status("PENDING")
                .createdDate(LocalDateTime.now())
                .updatedDate(LocalDateTime.now())
                .build();

        // When
        BeerOrderLineDto dto = beerOrderLineMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.id()).isEqualTo(entity.getId());
        assertThat(dto.version()).isEqualTo(entity.getVersion());
        assertThat(dto.beerId()).isEqualTo(beer.getId());
        assertThat(dto.beer()).isNotNull();
        assertThat(dto.beer().id()).isEqualTo(beer.getId());
        assertThat(dto.beer().beerName()).isEqualTo(beer.getBeerName());
        assertThat(dto.orderQuantity()).isEqualTo(entity.getOrderQuantity());
        assertThat(dto.quantityAllocated()).isEqualTo(entity.getQuantityAllocated());
        assertThat(dto.status()).isEqualTo(entity.getStatus());
        assertThat(dto.createdDate()).isEqualTo(entity.getCreatedDate());
        assertThat(dto.updatedDate()).isEqualTo(entity.getUpdatedDate());
    }

    @Test
    void toEntity_ShouldMapDtoToEntity() {
        // Given
        BeerOrderLineDto dto = new BeerOrderLineDto(
                1,
                1,
                1, // beerId
                null, // beer (will be ignored)
                5,
                2,
                "PENDING",
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        // When
        BeerOrderLine entity = beerOrderLineMapper.toEntity(dto);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrder()).isNull(); // Should be ignored
        assertThat(entity.getBeer()).isNull(); // Should be ignored
        assertThat(entity.getOrderQuantity()).isEqualTo(dto.orderQuantity());
        assertThat(entity.getQuantityAllocated()).isEqualTo(dto.quantityAllocated());
        assertThat(entity.getStatus()).isEqualTo(dto.status());
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
    }

    @Test
    void toEntity_FromCommand_ShouldMapCommandToEntity() {
        // Given
        CreateBeerOrderLineCommand command = new CreateBeerOrderLineCommand(1, 5);

        // When
        BeerOrderLine entity = beerOrderLineMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isNull(); // Should be ignored
        assertThat(entity.getVersion()).isNull(); // Should be ignored
        assertThat(entity.getBeerOrder()).isNull(); // Should be ignored
        assertThat(entity.getBeer()).isNull(); // Should be ignored
        assertThat(entity.getOrderQuantity()).isEqualTo(command.orderQuantity());
        assertThat(entity.getQuantityAllocated()).isEqualTo(0); // Should be set to constant
        assertThat(entity.getStatus()).isEqualTo("PENDING"); // Should be set to constant
        assertThat(entity.getCreatedDate()).isNull(); // Should be ignored
        assertThat(entity.getUpdatedDate()).isNull(); // Should be ignored
    }

    @Test
    void toDtoList_ShouldMapEntityListToDtoList() {
        // Given
        Beer beer1 = Beer.builder()
                .id(1)
                .beerName("Beer 1")
                .price(new BigDecimal("10.99"))
                .build();

        Beer beer2 = Beer.builder()
                .id(2)
                .beerName("Beer 2")
                .price(new BigDecimal("12.99"))
                .build();

        BeerOrderLine entity1 = BeerOrderLine.builder()
                .id(1)
                .beer(beer1)
                .orderQuantity(3)
                .quantityAllocated(1)
                .status("PENDING")
                .build();

        BeerOrderLine entity2 = BeerOrderLine.builder()
                .id(2)
                .beer(beer2)
                .orderQuantity(2)
                .quantityAllocated(2)
                .status("ALLOCATED")
                .build();

        List<BeerOrderLine> entities = List.of(entity1, entity2);

        // When
        List<BeerOrderLineDto> dtos = beerOrderLineMapper.toDtoList(entities);

        // Then
        assertThat(dtos).hasSize(2);
        
        BeerOrderLineDto dto1 = dtos.getFirst();
        assertThat(dto1.id()).isEqualTo(entity1.getId());
        assertThat(dto1.beerId()).isEqualTo(beer1.getId());
        assertThat(dto1.orderQuantity()).isEqualTo(entity1.getOrderQuantity());
        assertThat(dto1.status()).isEqualTo(entity1.getStatus());

        BeerOrderLineDto dto2 = dtos.get(1);
        assertThat(dto2.id()).isEqualTo(entity2.getId());
        assertThat(dto2.beerId()).isEqualTo(beer2.getId());
        assertThat(dto2.orderQuantity()).isEqualTo(entity2.getOrderQuantity());
        assertThat(dto2.status()).isEqualTo(entity2.getStatus());
    }

    @Test
    void updateEntityFromDto_ShouldUpdateExistingEntity() {
        // Given
        Beer beer = Beer.builder()
                .id(1)
                .beerName("Test Beer")
                .build();

        BeerOrder beerOrder = BeerOrder.builder()
                .id(1)
                .customerRef("CUSTOMER-123")
                .build();

        BeerOrderLine existingEntity = BeerOrderLine.builder()
                .id(1)
                .version(1)
                .beerOrder(beerOrder)
                .beer(beer)
                .orderQuantity(3)
                .quantityAllocated(1)
                .status("PENDING")
                .createdDate(LocalDateTime.now().minusDays(1))
                .updatedDate(LocalDateTime.now().minusDays(1))
                .build();

        BeerOrderLineDto dto = new BeerOrderLineDto(
                999, // Should be ignored
                999, // Should be ignored
                999, // beerId - should be ignored
                null, // beer - should be ignored
                10, // orderQuantity - should be updated
                5, // quantityAllocated - should be updated
                "ALLOCATED", // status - should be updated
                LocalDateTime.now(), // Should be ignored
                LocalDateTime.now() // Should be ignored
        );

        LocalDateTime originalCreatedDate = existingEntity.getCreatedDate();
        LocalDateTime originalUpdatedDate = existingEntity.getUpdatedDate();

        // When
        beerOrderLineMapper.updateEntityFromDto(dto, existingEntity);

        // Then
        assertThat(existingEntity.getId()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getVersion()).isEqualTo(1); // Should not change
        assertThat(existingEntity.getBeerOrder()).isEqualTo(beerOrder); // Should not change
        assertThat(existingEntity.getBeer()).isEqualTo(beer); // Should not change
        assertThat(existingEntity.getOrderQuantity()).isEqualTo(10); // Should be updated
        assertThat(existingEntity.getQuantityAllocated()).isEqualTo(5); // Should be updated
        assertThat(existingEntity.getStatus()).isEqualTo("ALLOCATED"); // Should be updated
        assertThat(existingEntity.getCreatedDate()).isEqualTo(originalCreatedDate); // Should not change
        assertThat(existingEntity.getUpdatedDate()).isEqualTo(originalUpdatedDate); // Should not change
    }

    @Test
    void toDto_WithNullEntity_ShouldReturnNull() {
        // When
        BeerOrderLineDto dto = beerOrderLineMapper.toDto(null);

        // Then
        assertThat(dto).isNull();
    }

    @Test
    void toEntity_WithNullDto_ShouldReturnNull() {
        // When
        BeerOrderLine entity = beerOrderLineMapper.toEntity((BeerOrderLineDto) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toEntity_WithNullCommand_ShouldReturnNull() {
        // When
        BeerOrderLine entity = beerOrderLineMapper.toEntity((CreateBeerOrderLineCommand) null);

        // Then
        assertThat(entity).isNull();
    }

    @Test
    void toDtoList_WithNullList_ShouldReturnNull() {
        // When
        List<BeerOrderLineDto> dtos = beerOrderLineMapper.toDtoList(null);

        // Then
        assertThat(dtos).isNull();
    }

    @Test
    void toDtoList_WithEmptyList_ShouldReturnEmptyList() {
        // When
        List<BeerOrderLineDto> dtos = beerOrderLineMapper.toDtoList(List.of());

        // Then
        assertThat(dtos).isNotNull();
        assertThat(dtos).isEmpty();
    }

    @Test
    void toDto_WithNullBeer_ShouldHandleGracefully() {
        // Given
        BeerOrderLine entity = BeerOrderLine.builder()
                .id(1)
                .beer(null) // Null beer
                .orderQuantity(5)
                .quantityAllocated(0)
                .status("PENDING")
                .build();

        // When
        BeerOrderLineDto dto = beerOrderLineMapper.toDto(entity);

        // Then
        assertThat(dto).isNotNull();
        assertThat(dto.beerId()).isNull();
        assertThat(dto.beer()).isNull();
        assertThat(dto.orderQuantity()).isEqualTo(5);
        assertThat(dto.status()).isEqualTo("PENDING");
    }

    @Test
    void toEntity_FromCommand_WithNullValues_ShouldHandleGracefully() {
        // Given
        CreateBeerOrderLineCommand command = new CreateBeerOrderLineCommand(null, null);

        // When
        BeerOrderLine entity = beerOrderLineMapper.toEntity(command);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getOrderQuantity()).isNull();
        assertThat(entity.getQuantityAllocated()).isEqualTo(0); // Should still be set to constant
        assertThat(entity.getStatus()).isEqualTo("PENDING"); // Should still be set to constant
    }
}