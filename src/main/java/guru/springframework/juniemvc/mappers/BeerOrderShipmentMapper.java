package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.BeerOrderShipment;
import guru.springframework.juniemvc.models.BeerOrderShipmentDto;
import guru.springframework.juniemvc.models.CreateBeerOrderShipmentCommand;
import guru.springframework.juniemvc.models.UpdateBeerOrderShipmentCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper for BeerOrderShipment entity
 */
@Mapper(componentModel = "spring")
public interface BeerOrderShipmentMapper {

    @Mapping(source = "beerOrder.id", target = "beerOrderId")
    BeerOrderShipmentDto entityToDto(BeerOrderShipment entity);

    @Mapping(source = "beerOrderId", target = "beerOrder.id")
    BeerOrderShipment dtoToEntity(BeerOrderShipmentDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrder", ignore = true)
    BeerOrderShipment commandToEntity(CreateBeerOrderShipmentCommand command);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrder", ignore = true)
    void updateEntityFromCommand(UpdateBeerOrderShipmentCommand command, @MappingTarget BeerOrderShipment entity);
}