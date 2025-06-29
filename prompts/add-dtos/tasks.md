# Task List for Adding DTOs to Beer API

## 1. Create DTO Classes

### 1.1 Create BeerDto Class
- [ ] 1.1.1 Create a new package `guru.springframework.juniemvc.models`
- [ ] 1.1.2 Create a `BeerDto` Class with the following properties:
  - [ ] 1.1.2.1 Integer id
  - [ ] 1.1.2.2 Integer version
  - [ ] 1.1.2.3 String beerName
  - [ ] 1.1.2.4 String beerStyle
  - [ ] 1.1.2.5 String upc
  - [ ] 1.1.2.6 Integer quantityOnHand
  - [ ] 1.1.2.7 BigDecimal price
  - [ ] 1.1.2.8 LocalDateTime createdDate
  - [ ] 1.1.2.9 LocalDateTime updateDate
- [ ] 1.1.3 Add Jakarta Validation annotations:
  - [ ] 1.1.3.1 `@NotBlank` for string fields (beerName, beerStyle, upc)
  - [ ] 1.1.3.2 `@NotNull` for required numeric fields (price, quantityOnHand)
  - [ ] 1.1.3.3 `@Positive` for price
  - [ ] 1.1.3.4 `@PositiveOrZero` for quantityOnHand

## 2. Create Mappers

### 2.1 Create BeerMapper Interface
- [ ] 2.1.1 Create a new package `guru.springframework.juniemvc.mappers`
- [ ] 2.1.2 Create a `BeerMapper` interface using MapStruct
- [ ] 2.1.3 Add method to map from `Beer` entity to `BeerDto`
- [ ] 2.1.4 Add method to map from `BeerDto` to `Beer` entity
- [ ] 2.1.5 Configure to ignore id, createdDate, and updateDate when mapping from DTO to entity
- [ ] 2.1.6 Configure MapStruct component model to "spring" for dependency injection

## 3. Update Service Layer

### 3.1 Update BeerService Interface
- [ ] 3.1.1 Modify method signatures to use DTOs instead of entities:
  - [ ] 3.1.1.1 Change `List<Beer> getAllBeers()` to `List<BeerDto> getAllBeers()`
  - [ ] 3.1.1.2 Change `Optional<Beer> getBeerById(Integer id)` to `Optional<BeerDto> getBeerById(Integer id)`
  - [ ] 3.1.1.3 Change `Beer saveBeer(Beer beer)` to `BeerDto saveBeer(BeerDto beerDto)`
  - [ ] 3.1.1.4 Keep `void deleteBeerById(Integer id)` unchanged

### 3.2 Update BeerServiceImpl
- [ ] 3.2.1 Inject the `BeerMapper` using constructor injection
- [ ] 3.2.2 Update implementation to use the mapper for converting between entities and DTOs:
  - [ ] 3.2.2.1 In `getAllBeers()`: Map the list of entities to DTOs
  - [ ] 3.2.2.2 In `getBeerById()`: Map the entity to DTO if present
  - [ ] 3.2.2.3 In `saveBeer()`: Map the DTO to entity, save it, then map the result back to DTO
  - [ ] 3.2.2.4 Keep `deleteBeerById()` unchanged

## 4. Update Controller Layer

### 4.1 Update BeerController
- [ ] 4.1.1 Update method signatures to use DTOs instead of entities
- [ ] 4.1.2 Add validation for incoming requests using `@Valid` annotation
- [ ] 4.1.3 Maintain the same HTTP status codes and response structure:
  - [ ] 4.1.3.1 200 OK for successful GET and PUT requests
  - [ ] 4.1.3.2 201 CREATED for successful POST requests
  - [ ] 4.1.3.3 204 NO_CONTENT for successful DELETE requests
  - [ ] 4.1.3.4 404 NOT_FOUND when a requested resource doesn't exist

## 5. Update Tests

### 5.1 Update BeerControllerTest
- [ ] 5.1.1 Update test methods to use DTOs instead of entities
- [ ] 5.1.2 Add tests to verify validation is working correctly
- [ ] 5.1.3 Ensure all endpoints continue to function as expected

### 5.2 Update BeerServiceImplTest
- [ ] 5.2.1 Update test methods to use DTOs instead of entities
- [ ] 5.2.2 Verify that the service correctly maps between entities and DTOs

## 6. Implementation Guidelines

### 6.1 Follow Best Practices
- [ ] 6.1.1 Use constructor injection for all dependencies
- [ ] 6.1.2 Apply package-private visibility where appropriate
- [ ] 6.1.3 Maintain clear transaction boundaries
- [ ] 6.1.4 Follow REST API design principles
- [ ] 6.1.5 Use appropriate HTTP status codes

### 6.2 Validation
- [ ] 6.2.1 Ensure proper validation is applied to incoming requests
- [ ] 6.2.2 Return appropriate error responses for validation failures

## 7. Testing Strategy

### 7.1 Unit Tests
- [ ] 7.1.1 Test each component in isolation with mocked dependencies
- [ ] 7.1.2 Verify that validation works as expected
- [ ] 7.1.3 Ensure proper error handling

### 7.2 Integration Tests
- [ ] 7.2.1 Test the complete request-response cycle
- [ ] 7.2.2 Verify that the API behaves correctly with valid and invalid inputs

## 8. Implementation Order
- [ ] 8.1 Create the DTO classes with validation annotations
- [ ] 8.2 Create the mapper interface
- [ ] 8.3 Update the service layer
- [ ] 8.4 Update the controller layer
- [ ] 8.5 Update the tests
- [ ] 8.6 Verify that all functionality works as expected