package guru.springframework.juniemvc.mappers;

import guru.springframework.juniemvc.entities.Customer;
import guru.springframework.juniemvc.models.CustomerDto;
import guru.springframework.juniemvc.models.CreateCustomerCommand;
import guru.springframework.juniemvc.models.UpdateCustomerCommand;
import org.mapstruct.*;

import java.util.List;

/**
 * MapStruct mapper for Customer entity and DTOs
 */
@Mapper(componentModel = "spring")
public interface CustomerMapper {

    /**
     * Convert Customer entity to CustomerDto
     * @param entity the Customer entity
     * @return CustomerDto
     */
    CustomerDto toDto(Customer entity);

    /**
     * Convert CustomerDto to Customer entity
     * @param dto the CustomerDto
     * @return Customer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrders", ignore = true)
    Customer toEntity(CustomerDto dto);

    /**
     * Convert CreateCustomerCommand to Customer entity
     * @param command the CreateCustomerCommand
     * @return Customer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrders", ignore = true)
    Customer toEntity(CreateCustomerCommand command);

    /**
     * Convert UpdateCustomerCommand to Customer entity
     * @param command the UpdateCustomerCommand
     * @return Customer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrders", ignore = true)
    Customer toEntity(UpdateCustomerCommand command);

    /**
     * Convert list of Customer entities to list of CustomerDto
     * @param entities list of Customer entities
     * @return list of CustomerDto
     */
    List<CustomerDto> toDtoList(List<Customer> entities);

    /**
     * Update existing Customer entity from UpdateCustomerCommand
     * @param command the UpdateCustomerCommand
     * @param entity the existing Customer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrders", ignore = true)
    void updateEntityFromCommand(UpdateCustomerCommand command, @MappingTarget Customer entity);

    /**
     * Update existing Customer entity from CustomerDto
     * @param dto the CustomerDto
     * @param entity the existing Customer entity
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdDate", ignore = true)
    @Mapping(target = "updatedDate", ignore = true)
    @Mapping(target = "beerOrders", ignore = true)
    void updateEntityFromDto(CustomerDto dto, @MappingTarget Customer entity);
}
