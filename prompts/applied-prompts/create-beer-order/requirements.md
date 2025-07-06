# Requirements for Implementing Beer Order Management System

## Background
The current application manages beer inventory but lacks the ability to create and manage beer orders. To provide a complete beer ordering system, we need to implement functionality that allows customers to create orders containing multiple beer items with specified quantities.

## Objectives
1. Implement a complete beer order management system with proper entity relationships
2. Create a RESTful API for managing beer orders and order lines
3. Maintain separation between web layer and persistence layer using DTOs
4. Follow Spring Boot best practices and clean architecture principles
5. Ensure proper validation, error handling, and transaction management

## Requirements

### 1. Create Entity Classes

#### 1.1 BeerOrder Entity
- Create `BeerOrder` entity in the `guru.springframework.juniemvc.entities` package
- Properties:
  - Integer id (primary key, auto-generated)
  - Integer version (for optimistic locking)
  - String customerRef (customer reference/identifier)
  - BigDecimal paymentAmount (total order amount)
  - String status (order status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED)
  - LocalDateTime createdDate (auto-generated, non-updatable)
  - LocalDateTime updateDate (auto-updated)
  - Set<BeerOrderLine> beerOrderLines (one-to-many relationship)
- Use Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder
- Configure JPA relationships with proper cascade settings
- Initialize collections to avoid NullPointerException

#### 1.2 BeerOrderLine Entity
- Create `BeerOrderLine` entity in the `guru.springframework.juniemvc.entities` package
- Properties:
  - Integer id (primary key, auto-generated)
  - Integer version (for optimistic locking)
  - BeerOrder beerOrder (many-to-one relationship)
  - Beer beer (many-to-one relationship)
  - Integer orderQuantity (quantity ordered)
  - Integer quantityAllocated (quantity allocated from inventory, default 0)
  - String status (line status: PENDING, ALLOCATED, SHIPPED, DELIVERED, CANCELLED)
  - LocalDateTime createdDate (auto-generated, non-updatable)
  - LocalDateTime updateDate (auto-updated)
- Use Lombok annotations: @Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @Builder
- Configure proper JPA relationships

### 2. Create DTO Classes

#### 2.1 BeerOrderDto
- Create `BeerOrderDto` record in the `guru.springframework.juniemvc.models` package
- Properties matching BeerOrder entity
- Add Jakarta Validation annotations:
  - @NotBlank for customerRef
  - @NotNull and @Positive for paymentAmount
  - @NotBlank for status
  - @Valid for beerOrderLines collection

#### 2.2 BeerOrderLineDto
- Create `BeerOrderLineDto` record in the `guru.springframework.juniemvc.models` package
- Properties matching BeerOrderLine entity
- Add Jakarta Validation annotations:
  - @NotNull for beerId (reference to beer)
  - @NotNull and @Positive for orderQuantity
  - @NotBlank for status

#### 2.3 CreateBeerOrderCommand
- Create command object for creating new beer orders
- Properties:
  - String customerRef
  - List<CreateBeerOrderLineCommand> orderLines
- Add appropriate validation annotations

#### 2.4 CreateBeerOrderLineCommand
- Create command object for order line creation
- Properties:
  - Integer beerId
  - Integer orderQuantity
- Add appropriate validation annotations

### 3. Create Repository Interfaces

#### 3.1 BeerOrderRepository
- Create repository interface extending JpaRepository<BeerOrder, Integer>
- Add custom query methods:
  - List<BeerOrder> findByCustomerRef(String customerRef)
  - List<BeerOrder> findByStatus(String status)
  - List<BeerOrder> findByCustomerRefAndStatus(String customerRef, String status)

#### 3.2 BeerOrderLineRepository
- Create repository interface extending JpaRepository<BeerOrderLine, Integer>
- Add custom query methods:
  - List<BeerOrderLine> findByBeerOrderId(Integer beerOrderId)
  - List<BeerOrderLine> findByBeerId(Integer beerId)

### 4. Create Mapper Interfaces

#### 4.1 BeerOrderMapper
- Create MapStruct mapper interface in the `guru.springframework.juniemvc.mappers` package
- Methods:
  - BeerOrderDto toDto(BeerOrder entity)
  - BeerOrder toEntity(BeerOrderDto dto)
  - BeerOrder toEntity(CreateBeerOrderCommand command)
  - List<BeerOrderDto> toDtoList(List<BeerOrder> entities)
- Configure to ignore id, createdDate, updateDate when mapping from DTO/Command to entity
- Handle nested relationships properly

#### 4.2 BeerOrderLineMapper
- Create MapStruct mapper interface in the `guru.springframework.juniemvc.mappers` package
- Methods:
  - BeerOrderLineDto toDto(BeerOrderLine entity)
  - BeerOrderLine toEntity(BeerOrderLineDto dto)
  - BeerOrderLine toEntity(CreateBeerOrderLineCommand command)
  - List<BeerOrderLineDto> toDtoList(List<BeerOrderLine> entities)
- Configure proper mapping for Beer entity relationship

### 5. Create Service Layer

#### 5.1 BeerOrderService Interface
- Create service interface with methods:
  - List<BeerOrderDto> getAllBeerOrders()
  - Optional<BeerOrderDto> getBeerOrderById(Integer id)
  - List<BeerOrderDto> getBeerOrdersByCustomerRef(String customerRef)
  - BeerOrderDto createBeerOrder(CreateBeerOrderCommand command)
  - BeerOrderDto updateBeerOrderStatus(Integer id, String status)
  - void deleteBeerOrderById(Integer id)

#### 5.2 BeerOrderService Implementation
- Implement the service interface
- Use constructor injection for dependencies (repository, mapper, beerService)
- Apply @Transactional annotations appropriately:
  - @Transactional(readOnly = true) for query methods
  - @Transactional for data-modifying methods
- Implement business logic:
  - Validate beer availability when creating orders
  - Calculate total payment amount
  - Set appropriate default statuses
  - Handle order line allocation logic

### 6. Create Controller Layer

#### 6.1 BeerOrderController
- Create REST controller with base mapping `/api/v1/beer-orders`
- Use constructor injection for BeerOrderService
- Implement endpoints:
  - GET `/api/v1/beer-orders` - get all orders (with optional customerRef query parameter)
  - GET `/api/v1/beer-orders/{id}` - get order by id
  - POST `/api/v1/beer-orders` - create new order
  - PUT `/api/v1/beer-orders/{id}/status` - update order status
  - DELETE `/api/v1/beer-orders/{id}` - delete order
- Use appropriate HTTP status codes:
  - 200 OK for successful GET/PUT operations
  - 201 CREATED for successful POST operations
  - 204 NO_CONTENT for successful DELETE operations
  - 404 NOT_FOUND when resource doesn't exist
  - 400 BAD_REQUEST for validation errors
- Apply @Valid annotation for request validation
- Return ResponseEntity<T> for all endpoints

### 7. Error Handling and Validation

#### 7.1 Custom Exceptions
- Create BeerOrderNotFoundException
- Create InsufficientInventoryException
- Create InvalidOrderStatusException

#### 7.2 Global Exception Handler
- Extend existing ControllerExceptionHandler to handle new exceptions
- Return consistent error responses using ProblemDetails format
- Handle validation errors appropriately

### 8. Business Logic Requirements

#### 8.1 Order Creation Logic
- Validate that all referenced beers exist
- Check inventory availability for requested quantities
- Calculate total payment amount based on beer prices and quantities
- Set initial status to "PENDING"
- Set quantityAllocated to 0 for all order lines initially

#### 8.2 Order Status Management
- Define valid status transitions
- Implement status validation logic
- Update timestamps appropriately

#### 8.3 Inventory Integration
- Consider inventory impact when creating orders
- Implement allocation logic for order fulfillment

### 9. Testing Requirements

#### 9.1 Unit Tests
- Test all service methods with various scenarios
- Test mapper functionality
- Test validation logic
- Mock dependencies appropriately

#### 9.2 Integration Tests
- Test complete API endpoints
- Test database operations
- Test transaction boundaries
- Use @SpringBootTest with RANDOM_PORT
- Consider using Testcontainers for database testing

#### 9.3 Repository Tests
- Test custom query methods
- Test relationship mappings
- Use @DataJpaTest for focused testing

## Implementation Guidelines

### Technical Standards
- Follow constructor injection pattern for all dependencies
- Use package-private visibility where appropriate
- Apply proper validation to ensure data integrity
- Maintain clear transaction boundaries with appropriate @Transactional annotations
- Use ResponseEntity<T> for all controller methods
- Follow REST API design principles with consistent URL patterns
- Implement proper error handling with meaningful HTTP status codes

### Code Quality
- Use meaningful variable and method names
- Add comprehensive JavaDoc comments
- Follow consistent code formatting
- Implement proper logging where appropriate
- Handle edge cases and null values properly

### Performance Considerations
- Use appropriate fetch strategies for JPA relationships
- Consider pagination for large result sets
- Optimize database queries to avoid N+1 problems
- Use read-only transactions for query operations

### Security Considerations
- Validate all input data
- Prevent exposure of sensitive information in error messages
- Use appropriate HTTP status codes to avoid information leakage
- Consider implementing proper authorization for order access

## Acceptance Criteria
1. All entities are properly created with correct JPA relationships
2. DTOs are implemented with appropriate validation
3. Service layer provides complete CRUD operations with proper transaction management
4. REST API follows consistent patterns and returns appropriate status codes
5. All business logic requirements are implemented correctly
6. Comprehensive test coverage is achieved
7. Error handling provides meaningful feedback without exposing sensitive information
8. Code follows Spring Boot best practices and project guidelines