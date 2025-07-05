package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.BeerOrder;
import guru.springframework.juniemvc.models.BeerOrderDto;
import guru.springframework.juniemvc.models.CreateBeerOrderCommand;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for BeerOrder entity and DTOs
 */
@Mapper(componentModel = "spring", uses = {BeerOrderLineMapper.class, BeerOrderShipmentMapper.class})
public interface BeerOrderMapper {

    /**
     * Convert BeerOrder entity to BeerOrderDto
     * @param entity the BeerOrder entity
     * @return BeerOrderDto
     */
    @Mapping(target = "customerId", source = "customer.id")
    BeerOrderDto toDto(BeerOrder entity);

    /**
     * Convert BeerOrderDto to BeerOrder entity
     * @param dto the BeerOrderDto
     * @return BeerOrder entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "customer", ignore = true)
    BeerOrder toEntity(BeerOrderDto dto);

    /**
     * Convert CreateBeerOrderCommand to BeerOrder entity
     * @param command the CreateBeerOrderCommand
     * @return BeerOrder entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "paymentAmount", ignore = true)
    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "beerOrderShipments", ignore = true)
    @Mapping(target = "beerOrderLines", source = "orderLines")
    BeerOrder toEntity(CreateBeerOrderCommand command);

    /**
     * Convert list of BeerOrder entities to list of BeerOrderDto
     * @param entities list of BeerOrder entities
     * @return list of BeerOrderDto
     */
    List<BeerOrderDto> toDtoList(List<BeerOrder> entities);

    /**
     * Update existing BeerOrder entity from BeerOrderDto
     * @param dto the BeerOrderDto
     * @param entity the existing BeerOrder entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "customer", ignore = true)
    void updateEntityFromDto(BeerOrderDto dto, @MappingTarget BeerOrder entity);
}
