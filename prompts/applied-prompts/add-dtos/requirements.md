# Requirements for Adding DTOs to Beer API

## Background
The current implementation directly exposes JPA entities in the REST API, which tightly couples the database schema to the API contract. This makes it difficult to evolve either independently and can lead to security issues by potentially exposing sensitive data or internal implementation details.

## Objectives
1. Separate the web layer from the persistence layer using Data Transfer Objects (DTOs)
2. Implement proper validation for API requests
3. Maintain clean architecture principles with clear separation of concerns
4. Follow Spring Boot best practices as outlined in the project guidelines

## Requirements

### 1. Create DTO Classes
- Create a new package `guru.springframework.juniemvc.models` for DTO classes
- Create a `BeerDto` record with the following properties:
  - Integer id
  - Integer version
  - String beerName
  - String beerStyle
  - String upc
  - Integer quantityOnHand
  - BigDecimal price
  - LocalDateTime createdDate
  - LocalDateTime updateDate
- Add appropriate Jakarta Validation annotations to the DTO:
  - `@NotBlank` for string fields (beerName, beerStyle, upc)
  - `@NotNull` for required numeric fields (price, quantityOnHand)
  - `@Positive` for price and quantityOnHand

### 2. Create Mappers
- Create a new package `guru.springframework.juniemvc.mappers` for mapper interfaces
- Create a `BeerMapper` interface using MapStruct:
  - Method to map from `Beer` entity to `BeerDto`
  - Method to map from `BeerDto` to `Beer` entity
  - When mapping from DTO to entity, ignore the id, createdDate, and updateDate properties
- Configure MapStruct to generate implementation at compile time

### 3. Update Service Layer
- Update the `BeerService` interface to use DTOs instead of entities:
  - Change `List<Beer> getAllBeers()` to `List<BeerDto> getAllBeers()`
  - Change `Optional<Beer> getBeerById(Integer id)` to `Optional<BeerDto> getBeerById(Integer id)`
  - Change `Beer saveBeer(Beer beer)` to `BeerDto saveBeer(BeerDto beerDto)`
  - Keep `void deleteBeerById(Integer id)` unchanged
- Update `BeerServiceImpl` to implement the updated interface:
  - Inject the `BeerMapper` using constructor injection
  - Use the mapper to convert between entities and DTOs
  - Ensure all CRUD operations continue to work correctly

### 4. Update Controller Layer
- Update `BeerController` to use DTOs instead of entities:
  - Change all method signatures to use `BeerDto` instead of `Beer`
  - Update request and response handling to work with DTOs
  - Add validation for incoming requests using `@Valid` annotation
  - Maintain the same HTTP status codes and response structure

### 5. Testing
- Update existing tests to work with DTOs
- Add tests to verify validation is working correctly
- Ensure all endpoints continue to function as expected

## Implementation Guidelines
- Follow the constructor injection pattern for all dependencies
- Use package-private visibility where appropriate
- Apply proper validation to ensure data integrity
- Maintain clear transaction boundaries
- Follow REST API design principles as outlined in the project guidelines
- Use appropriate HTTP status codes for different scenarios