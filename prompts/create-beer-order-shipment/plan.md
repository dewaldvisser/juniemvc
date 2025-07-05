# Beer Order Shipment Feature Implementation Plan

## Overview
This plan outlines the implementation of a new BeerOrderShipment entity and its associated components to track shipment information for beer orders. The implementation follows Spring Boot best practices and the Junie guidelines.

## 1. Database Layer

### 1.1 Entity Design
- [] 1.1.1 Create BeerOrderShipment entity extending BaseEntity
- [] 1.1.2 Add shipmentDate (LocalDateTime) property
- [] 1.1.3 Add carrier (String) property
- [] 1.1.4 Add trackingNumber (String) property
- [] 1.1.5 Use Lombok annotations (@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @SuperBuilder)
- [] 1.1.6 Add JPA annotations (@Entity, @Table if needed)

### 1.2 Entity Relationships
- [] 1.2.1 Add @ManyToOne relationship to BeerOrder
- [] 1.2.2 Add @JoinColumn(name = "beer_order_id") annotation
- [] 1.2.3 Update BeerOrder entity to add @OneToMany relationship to BeerOrderShipment
- [] 1.2.4 Configure cascade operations and fetch strategy
- [] 1.2.5 Add convenience methods to BeerOrder for managing shipments

### 1.3 Database Migration
- [] 1.3.1 Create V4__Create_beer_order_shipment_table.sql
- [] 1.3.2 Define beer_order_shipment table structure
  - [] 1.3.2.1 Add id (PRIMARY KEY, AUTO_INCREMENT)
  - [] 1.3.2.2 Add version (INTEGER)
  - [] 1.3.2.3 Add created_date (TIMESTAMP)
  - [] 1.3.2.4 Add updated_date (TIMESTAMP)
  - [] 1.3.2.5 Add shipment_date (TIMESTAMP)
  - [] 1.3.2.6 Add carrier (VARCHAR(255))
  - [] 1.3.2.7 Add tracking_number (VARCHAR(255))
  - [] 1.3.2.8 Add beer_order_id (INTEGER, FOREIGN KEY)
- [] 1.3.3 Add foreign key constraint to beer_order table
- [] 1.3.4 Use H2 compliant SQL syntax

## 2. Data Transfer Layer

### 2.1 DTO Design
- [] 2.1.1 Create BeerOrderShipmentDto record
- [] 2.1.2 Add validation annotations following existing patterns
  - [] 2.1.2.1 Add @NotNull for required fields
  - [] 2.1.2.2 Add @NotBlank for string fields
  - [] 2.1.2.3 Add @Size constraints where appropriate
- [] 2.1.3 Include all entity properties (id, version, createdDate, updatedDate, shipmentDate, carrier, trackingNumber, beerOrderId)

### 2.2 Command Objects
- [] 2.2.1 Create CreateBeerOrderShipmentCommand record
- [] 2.2.2 Include shipmentDate, carrier, trackingNumber, beerOrderId
- [] 2.2.3 Add validation annotations for business rules
- [] 2.2.4 Create UpdateBeerOrderShipmentCommand record
- [] 2.2.5 Include fields that can be updated (shipmentDate, carrier, trackingNumber)

### 2.3 Update Existing DTOs
- [] 2.3.1 Update BeerOrderDto to include Set<BeerOrderShipmentDto> shipments
- [] 2.3.2 Add @Valid annotation for shipments collection
- [] 2.3.3 Ensure proper validation cascading

## 3. Mapping Layer

### 3.1 MapStruct Mapper
- [] 3.1.1 Create BeerOrderShipmentMapper interface
- [] 3.1.2 Add @Mapper annotation with componentModel = "spring"
- [] 3.1.3 Implement entity to DTO mapping methods
- [] 3.1.4 Implement DTO to entity mapping methods
- [] 3.1.5 Implement command to entity mapping methods
- [] 3.1.6 Configure custom mappings if needed
- [] 3.1.7 Handle bidirectional relationship mapping carefully

### 3.2 Update Existing Mappers
- [] 3.2.1 Update BeerOrderMapper to handle shipments collection
- [] 3.2.2 Add mapping for shipments in both directions
- [] 3.2.3 Ensure proper handling of circular references

## 4. Repository Layer

### 4.1 Repository Interface
- [] 4.1.1 Create BeerOrderShipmentRepository interface
- [] 4.1.2 Extend JpaRepository<BeerOrderShipment, Integer>
- [] 4.1.3 Add custom query methods as needed
  - [] 4.1.3.1 findByBeerOrderId(Integer beerOrderId)
  - [] 4.1.3.2 findByTrackingNumber(String trackingNumber)
  - [] 4.1.3.3 findByCarrier(String carrier)
- [] 4.1.4 Use package-private visibility following guidelines

## 5. Service Layer

### 5.1 Service Interface
- [] 5.1.1 Create BeerOrderShipmentService interface
- [] 5.1.2 Define CRUD operations
  - [] 5.1.2.1 List<BeerOrderShipmentDto> getAllBeerOrderShipments()
  - [] 5.1.2.2 Optional<BeerOrderShipmentDto> getBeerOrderShipmentById(Integer id)
  - [] 5.1.2.3 List<BeerOrderShipmentDto> getBeerOrderShipmentsByBeerOrderId(Integer beerOrderId)
  - [] 5.1.2.4 BeerOrderShipmentDto createBeerOrderShipment(CreateBeerOrderShipmentCommand command)
  - [] 5.1.2.5 BeerOrderShipmentDto updateBeerOrderShipment(Integer id, UpdateBeerOrderShipmentCommand command)
  - [] 5.1.2.6 void deleteBeerOrderShipmentById(Integer id)

### 5.2 Service Implementation
- [] 5.2.1 Create BeerOrderShipmentServiceImpl class
- [] 5.2.2 Use constructor injection with final fields
- [] 5.2.3 Inject BeerOrderShipmentRepository and BeerOrderShipmentMapper
- [] 5.2.4 Implement all interface methods
- [] 5.2.5 Add @Transactional annotations
  - [] 5.2.5.1 Use @Transactional(readOnly = true) for query methods
  - [] 5.2.5.2 Use @Transactional for data-modifying methods
- [] 5.2.6 Add proper exception handling
- [] 5.2.7 Validate business rules (e.g., beer order exists)

## 6. Controller Layer

### 6.1 REST Controller
- [] 6.1.1 Create BeerOrderShipmentController class
- [] 6.1.2 Use @RestController and @RequestMapping("/api/v1/beer-order-shipments")
- [] 6.1.3 Use package-private visibility for controller methods
- [] 6.1.4 Use constructor injection for service dependency
- [] 6.1.5 Implement CRUD endpoints
  - [] 6.1.5.1 GET /api/v1/beer-order-shipments - getAllBeerOrderShipments()
  - [] 6.1.5.2 GET /api/v1/beer-order-shipments/{id} - getBeerOrderShipmentById()
  - [] 6.1.5.3 GET /api/v1/beer-order-shipments?beerOrderId={id} - filter by beer order
  - [] 6.1.5.4 POST /api/v1/beer-order-shipments - createBeerOrderShipment()
  - [] 6.1.5.5 PUT /api/v1/beer-order-shipments/{id} - updateBeerOrderShipment()
  - [] 6.1.5.6 DELETE /api/v1/beer-order-shipments/{id} - deleteBeerOrderShipment()

### 6.2 Response Handling
- [] 6.2.1 Use ResponseEntity<T> for all endpoints
- [] 6.2.2 Return appropriate HTTP status codes
  - [] 6.2.2.1 200 OK for successful GET/PUT
  - [] 6.2.2.2 201 Created for successful POST
  - [] 6.2.2.3 204 No Content for successful DELETE
  - [] 6.2.2.4 404 Not Found when resource doesn't exist
- [] 6.2.3 Use @Valid for request body validation
- [] 6.2.4 Handle query parameters properly

### 6.3 Exception Handling
- [] 6.3.1 Create BeerOrderShipmentNotFoundException
- [] 6.3.2 Update ControllerExceptionHandler to handle new exceptions
- [] 6.3.3 Return consistent error responses

## 7. Testing Layer

### 7.1 Unit Tests
- [] 7.1.1 Create BeerOrderShipmentMapperTest
  - [] 7.1.1.1 Test entity to DTO mapping
  - [] 7.1.1.2 Test DTO to entity mapping
  - [] 7.1.1.3 Test command to entity mapping
  - [] 7.1.1.4 Test null handling
- [] 7.1.2 Create BeerOrderShipmentServiceImplTest
  - [] 7.1.2.1 Test all service methods
  - [] 7.1.2.2 Test exception scenarios
  - [] 7.1.2.3 Test transaction boundaries
  - [] 7.1.2.4 Mock repository and mapper dependencies
- [] 7.1.3 Create BeerOrderShipmentControllerTest
  - [] 7.1.3.1 Test all REST endpoints
  - [] 7.1.3.2 Test request validation
  - [] 7.1.3.3 Test response status codes
  - [] 7.1.3.4 Test query parameter handling

### 7.2 Repository Tests
- [] 7.2.1 Create BeerOrderShipmentRepositoryTest
- [] 7.2.2 Test custom query methods
- [] 7.2.3 Test entity relationships
- [] 7.2.4 Test cascade operations
- [] 7.2.5 Use @DataJpaTest annotation

### 7.3 Integration Tests
- [] 7.3.1 Create BeerOrderShipmentIntegrationTest
- [] 7.3.2 Use @SpringBootTest(webEnvironment = RANDOM_PORT)
- [] 7.3.3 Test complete API workflows
- [] 7.3.4 Test with TestRestTemplate
- [] 7.3.5 Test database transactions end-to-end

### 7.4 Update Existing Tests
- [] 7.4.1 Update BeerOrderMapperTest to handle shipments
- [] 7.4.2 Update BeerOrderServiceImplTest if needed
- [] 7.4.3 Update BeerOrderControllerTest if endpoints are affected
- [] 7.4.4 Update BeerOrderIntegrationTest to include shipments

## 8. OpenAPI Documentation

### 8.1 OpenAPI Specification
- [] 8.1.1 Create components/schemas/BeerOrderShipmentDto.yaml
- [] 8.1.2 Create components/schemas/CreateBeerOrderShipmentCommand.yaml
- [] 8.1.3 Create components/schemas/UpdateBeerOrderShipmentCommand.yaml
- [] 8.1.4 Create paths/beer-order-shipments.yaml (collection endpoints)
- [] 8.1.5 Create paths/beer-order-shipments_{id}.yaml (individual resource endpoints)

### 8.2 Schema Definitions
- [] 8.2.1 Define all properties with correct types
- [] 8.2.2 Add validation rules (required, format, etc.)
- [] 8.2.3 Include examples for better documentation
- [] 8.2.4 Add descriptions for all fields

### 8.3 Path Operations
- [] 8.3.1 Document all HTTP methods
- [] 8.3.2 Define request/response schemas
- [] 8.3.3 Add proper status codes
- [] 8.3.4 Include query parameters documentation
- [] 8.3.5 Add error response definitions

### 8.4 Integration and Testing
- [] 8.4.1 Update main openapi.yaml to reference new components
- [] 8.4.2 Run `npm test` to validate specification
- [] 8.4.3 Update BeerOrderDto.yaml to include shipments if needed
- [] 8.4.4 Ensure consistent naming conventions

## 9. Final Integration and Testing

### 9.1 Database Migration Testing
- [] 9.1.1 Test migration on clean database
- [] 9.1.2 Test migration with existing data
- [] 9.1.3 Verify foreign key constraints work correctly

### 9.2 End-to-End Testing
- [] 9.2.1 Run all tests: `mvn test`
- [] 9.2.2 Verify application starts successfully
- [] 9.2.3 Test API endpoints manually or with integration tests
- [] 9.2.4 Validate OpenAPI documentation renders correctly

### 9.3 Code Review and Cleanup
- [] 9.3.1 Review code for Junie guidelines compliance
- [] 9.3.2 Ensure proper constructor injection usage
- [] 9.3.3 Verify package-private visibility where appropriate
- [] 9.3.4 Check transaction boundary definitions
- [] 9.3.5 Validate exception handling consistency

## 10. Deployment Considerations

### 10.1 Configuration Updates
- [] 10.1.1 Verify no additional configuration needed for JPA
- [] 10.1.2 Ensure Flyway picks up new migration
- [] 10.1.3 Check if any environment-specific settings needed

### 10.2 Documentation Updates
- [] 10.2.1 Update README.md if new endpoints should be documented
- [] 10.2.2 Consider updating CLAUDE.md if new patterns introduced
- [] 10.2.3 Add any new testing instructions if needed

## Implementation Notes

### Development Order
1. Start with database layer (entity, migration)
2. Build data transfer layer (DTOs, commands)
3. Create mapping layer
4. Implement repository layer
5. Build service layer
6. Create controller layer
7. Add comprehensive testing
8. Update OpenAPI documentation
9. Perform integration testing

### Key Considerations
- Follow constructor injection with final fields
- Use package-private visibility for Spring components
- Implement proper transaction boundaries
- Separate DTOs from entities completely
- Use command objects for business operations
- Add comprehensive validation
- Follow existing naming conventions
- Maintain consistency with existing codebase patterns

### Testing Strategy
- Unit tests for all components
- Integration tests for API endpoints
- Repository tests for data access
- Mapper tests for object conversion
- End-to-end workflow testing
- OpenAPI specification validation