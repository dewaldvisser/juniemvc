# Task List for Adding DTOs to Beer API

## 1. Create DTO Classes

### 1.1 Create BeerDto Class
- [x] 1.1.1 Create a new package `guru.springframework.juniemvc.models`
- [x] 1.1.2 Create a `BeerDto` Class with the following properties:
  - [x] 1.1.2.1 Integer id
  - [x] 1.1.2.2 Integer version
  - [x] 1.1.2.3 String beerName
  - [x] 1.1.2.4 String beerStyle
  - [x] 1.1.2.5 String upc
  - [x] 1.1.2.6 Integer quantityOnHand
  - [x] 1.1.2.7 BigDecimal price
  - [x] 1.1.2.8 LocalDateTime createdDate
  - [x] 1.1.2.9 LocalDateTime updateDate
- [x] 1.1.3 Add Jakarta Validation annotations:
  - [x] 1.1.3.1 `@NotBlank` for string fields (beerName, beerStyle, upc)
  - [x] 1.1.3.2 `@NotNull` for required numeric fields (price, quantityOnHand)
  - [x] 1.1.3.3 `@Positive` for price
  - [x] 1.1.3.4 `@PositiveOrZero` for quantityOnHand

## 2. Create Mappers

### 2.1 Create BeerMapper Interface
- [x] 2.1.1 Create a new package `guru.springframework.juniemvc.mappers`
- [x] 2.1.2 Create a `BeerMapper` interface using MapStruct
- [x] 2.1.3 Add method to map from `Beer` entity to `BeerDto`
- [x] 2.1.4 Add method to map from `BeerDto` to `Beer` entity
- [x] 2.1.5 Configure to ignore id, createdDate, and updateDate when mapping from DTO to entity
- [x] 2.1.6 Configure MapStruct component model to "spring" for dependency injection

## 3. Update Service Layer

### 3.1 Update BeerService Interface
- [x] 3.1.1 Modify method signatures to use DTOs instead of entities:
  - [x] 3.1.1.1 Change `List<Beer> getAllBeers()` to `List<BeerDto> getAllBeers()`
  - [x] 3.1.1.2 Change `Optional<Beer> getBeerById(Integer id)` to `Optional<BeerDto> getBeerById(Integer id)`
  - [x] 3.1.1.3 Change `Beer saveBeer(Beer beer)` to `BeerDto saveBeer(BeerDto beerDto)`
  - [x] 3.1.1.4 Keep `void deleteBeerById(Integer id)` unchanged

### 3.2 Update BeerServiceImpl
- [x] 3.2.1 Inject the `BeerMapper` using constructor injection
- [x] 3.2.2 Update implementation to use the mapper for converting between entities and DTOs:
  - [x] 3.2.2.1 In `getAllBeers()`: Map the list of entities to DTOs
  - [x] 3.2.2.2 In `getBeerById()`: Map the entity to DTO if present
  - [x] 3.2.2.3 In `saveBeer()`: Map the DTO to entity, save it, then map the result back to DTO
  - [x] 3.2.2.4 Keep `deleteBeerById()` unchanged

## 4. Update Controller Layer

### 4.1 Update BeerController
- [x] 4.1.1 Update method signatures to use DTOs instead of entities
- [x] 4.1.2 Add validation for incoming requests using `@Valid` annotation
- [x] 4.1.3 Maintain the same HTTP status codes and response structure:
  - [x] 4.1.3.1 200 OK for successful GET and PUT requests
  - [x] 4.1.3.2 201 CREATED for successful POST requests
  - [x] 4.1.3.3 204 NO_CONTENT for successful DELETE requests
  - [x] 4.1.3.4 404 NOT_FOUND when a requested resource doesn't exist

## 5. Update Tests

### 5.1 Update BeerControllerTest
- [x] 5.1.1 Update test methods to use DTOs instead of entities
- [x] 5.1.2 Add tests to verify validation is working correctly
- [x] 5.1.3 Ensure all endpoints continue to function as expected

### 5.2 Update BeerServiceImplTest
- [x] 5.2.1 Update test methods to use DTOs instead of entities
- [x] 5.2.2 Verify that the service correctly maps between entities and DTOs

## 6. Implementation Guidelines

### 6.1 Follow Best Practices
- [x] 6.1.1 Use constructor injection for all dependencies
- [x] 6.1.2 Apply package-private visibility where appropriate
- [x] 6.1.3 Maintain clear transaction boundaries
- [x] 6.1.4 Follow REST API design principles
- [x] 6.1.5 Use appropriate HTTP status codes

### 6.2 Validation
- [x] 6.2.1 Ensure proper validation is applied to incoming requests
- [x] 6.2.2 Return appropriate error responses for validation failures

## 7. Testing Strategy

### 7.1 Unit Tests
- [x] 7.1.1 Test each component in isolation with mocked dependencies
- [x] 7.1.2 Verify that validation works as expected
- [x] 7.1.3 Ensure proper error handling

### 7.2 Integration Tests
- [x] 7.2.1 Test the complete request-response cycle
- [x] 7.2.2 Verify that the API behaves correctly with valid and invalid inputs

## 8. Implementation Order
- [x] 8.1 Create the DTO classes with validation annotations
- [x] 8.2 Create the mapper interface
- [x] 8.3 Update the service layer
- [x] 8.4 Update the controller layer
- [x] 8.5 Update the tests
- [x] 8.6 Verify that all functionality works as expected
