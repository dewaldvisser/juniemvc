package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.Beer;
import guru.springframework.juniemvc.models.BeerDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for Beer entity and BeerDto
 */
@Mapper(componentModel = "spring")
public interface BeerMapper {
    
    /**
     * Maps from Beer entity to BeerDto
     * @param beer the Beer entity
     * @return the BeerDto
     */
    BeerDto beerToBeerDto(Beer beer);
    
    /**
     * Maps from BeerDto to Beer entity
     * Ignores id, createdDate, and updateDate when mapping from DTO to entity
     * @param beerDto the BeerDto
     * @return the Beer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updateDate", ignore = true)
    Beer beerDtoToBeer(BeerDto beerDto);
}