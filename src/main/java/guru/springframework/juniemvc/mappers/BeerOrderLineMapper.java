package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.BeerOrderLine;
import guru.springframework.juniemvc.models.BeerOrderLineDto;
import guru.springframework.juniemvc.models.CreateBeerOrderLineCommand;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for BeerOrderLine entity and DTOs
 */
@Mapper(componentModel = "spring", uses = {BeerMapper.class})
public interface BeerOrderLineMapper {

    /**
     * Convert BeerOrderLine entity to BeerOrderLineDto
     * @param entity the BeerOrderLine entity
     * @return BeerOrderLineDto
     */
    @Mapping(target = "beerId", source = "beer.id")
    BeerOrderLineDto toDto(BeerOrderLine entity);

    /**
     * Convert BeerOrderLineDto to BeerOrderLine entity
     * @param dto the BeerOrderLineDto
     * @return BeerOrderLine entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "beerOrder", ignore = true)
    @Mapping(target = "beer", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    BeerOrderLine toEntity(BeerOrderLineDto dto);

    /**
     * Convert CreateBeerOrderLineCommand to BeerOrderLine entity
     * @param command the CreateBeerOrderLineCommand
     * @return BeerOrderLine entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "beerOrder", ignore = true)
    @Mapping(target = "beer", ignore = true)
    @Mapping(target = "quantityAllocated", constant = "0")
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    BeerOrderLine toEntity(CreateBeerOrderLineCommand command);

    /**
     * Convert list of BeerOrderLine entities to list of BeerOrderLineDto
     * @param entities list of BeerOrderLine entities
     * @return list of BeerOrderLineDto
     */
    List<BeerOrderLineDto> toDtoList(List<BeerOrderLine> entities);

    /**
     * Update existing BeerOrderLine entity from BeerOrderLineDto
     * @param dto the BeerOrderLineDto
     * @param entity the existing BeerOrderLine entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "beerOrder", ignore = true)
    @Mapping(target = "beer", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    void updateEntityFromDto(BeerOrderLineDto dto, @MappingTarget BeerOrderLine entity);
}
