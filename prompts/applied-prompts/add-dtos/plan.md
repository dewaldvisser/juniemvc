# Implementation Plan for Adding DTOs to Beer API

## Overview
This plan outlines the steps to implement Data Transfer Objects (DTOs) for the Beer API, separating the web layer from the persistence layer. The implementation will follow Spring Boot best practices and clean architecture principles.

## 1. Create DTO Classes

### 1.1 Create BeerDto Class
- Create a new package `guru.springframework.juniemvc.models`
- Create a `BeerDto` Class with the following properties:
  - Integer id
  - Integer version
  - String beerName
  - String beerStyle
  - String upc
  - Integer quantityOnHand
  - BigDecimal price
  - LocalDateTime createdDate
  - LocalDateTime updateDate
- Add Jakarta Validation annotations:
  - `@NotBlank` for string fields (beerName, beerStyle, upc)
  - `@NotNull` for required numeric fields (price, quantityOnHand)
  - `@Positive` for price
  - `@PostiveOrZero` for quantityOnHand

## 2. Create Mappers

### 2.1 Create BeerMapper Interface
- Create a new package `guru.springframework.juniemvc.mappers`
- Create a `BeerMapper` interface using MapStruct:
  - Method to map from `Beer` entity to `BeerDto`
  - Method to map from `BeerDto` to `Beer` entity
  - Configure to ignore id, createdDate, and updateDate when mapping from DTO to entity
- Configure MapStruct component model to "spring" for dependency injection

## 3. Update Service Layer

### 3.1 Update BeerService Interface
- Modify method signatures to use DTOs instead of entities:
  - Change `List<Beer> getAllBeers()` to `List<BeerDto> getAllBeers()`
  - Change `Optional<Beer> getBeerById(Integer id)` to `Optional<BeerDto> getBeerById(Integer id)`
  - Change `Beer saveBeer(Beer beer)` to `BeerDto saveBeer(BeerDto beerDto)`
  - Keep `void deleteBeerById(Integer id)` unchanged

### 3.2 Update BeerServiceImpl
- Inject the `BeerMapper` using constructor injection
- Update implementation to use the mapper for converting between entities and DTOs:
  - In `getAllBeers()`: Map the list of entities to DTOs
  - In `getBeerById()`: Map the entity to DTO if present
  - In `saveBeer()`: Map the DTO to entity, save it, then map the result back to DTO
  - Keep `deleteBeerById()` unchanged

## 4. Update Controller Layer

### 4.1 Update BeerController
- Update method signatures to use DTOs instead of entities
- Add validation for incoming requests using `@Valid` annotation
- Maintain the same HTTP status codes and response structure:
  - 200 OK for successful GET and PUT requests
  - 201 CREATED for successful POST requests
  - 204 NO_CONTENT for successful DELETE requests
  - 404 NOT_FOUND when a requested resource doesn't exist

## 5. Update Tests

### 5.1 Update BeerControllerTest
- Update test methods to use DTOs instead of entities
- Add tests to verify validation is working correctly
- Ensure all endpoints continue to function as expected

### 5.2 Update BeerServiceImplTest
- Update test methods to use DTOs instead of entities
- Verify that the service correctly maps between entities and DTOs

## 6. Implementation Guidelines

### 6.1 Follow Best Practices
- Use constructor injection for all dependencies
- Apply package-private visibility where appropriate
- Maintain clear transaction boundaries
- Follow REST API design principles
- Use appropriate HTTP status codes

### 6.2 Validation
- Ensure proper validation is applied to incoming requests
- Return appropriate error responses for validation failures

## 7. Testing Strategy

### 7.1 Unit Tests
- Test each component in isolation with mocked dependencies
- Verify that validation works as expected
- Ensure proper error handling

### 7.2 Integration Tests
- Test the complete request-response cycle
- Verify that the API behaves correctly with valid and invalid inputs

## 8. Implementation Order
1. Create the DTO classes with validation annotations
2. Create the mapper interface
3. Update the service layer
4. Update the controller layer
5. Update the tests
6. Verify that all functionality works as expected
