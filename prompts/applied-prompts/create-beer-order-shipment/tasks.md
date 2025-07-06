# Beer Order Shipment Feature Implementation Tasks

## 1. Database Layer

### 1.1 Entity Design
- [x] 1.1.1 Create BeerOrderShipment entity extending BaseEntity
- [x] 1.1.2 Add shipmentDate (LocalDateTime) property
- [x] 1.1.3 Add carrier (String) property
- [x] 1.1.4 Add trackingNumber (String) property
- [x] 1.1.5 Use Lombok annotations (@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @SuperBuilder)
- [x] 1.1.6 Add JPA annotations (@Entity, @Table if needed)

### 1.2 Entity Relationships
- [x] 1.2.1 Add @ManyToOne relationship to BeerOrder
- [x] 1.2.2 Add @JoinColumn(name = "beer_order_id") annotation
- [x] 1.2.3 Update BeerOrder entity to add @OneToMany relationship to BeerOrderShipment
- [x] 1.2.4 Configure cascade operations and fetch strategy
- [x] 1.2.5 Add convenience methods to BeerOrder for managing shipments

### 1.3 Database Migration
- [x] 1.3.1 Create V4__Create_beer_order_shipment_table.sql
- [x] 1.3.2 Define beer_order_shipment table structure
  - [x] 1.3.2.1 Add id (PRIMARY KEY, AUTO_INCREMENT)
  - [x] 1.3.2.2 Add version (INTEGER)
  - [x] 1.3.2.3 Add created_date (TIMESTAMP)
  - [x] 1.3.2.4 Add updated_date (TIMESTAMP)
  - [x] 1.3.2.5 Add shipment_date (TIMESTAMP)
  - [x] 1.3.2.6 Add carrier (VARCHAR(255))
  - [x] 1.3.2.7 Add tracking_number (VARCHAR(255))
  - [x] 1.3.2.8 Add beer_order_id (INTEGER, FOREIGN KEY)
- [x] 1.3.3 Add foreign key constraint to beer_order table
- [x] 1.3.4 Use H2 compliant SQL syntax

## 2. Data Transfer Layer

### 2.1 DTO Design
- [x] 2.1.1 Create BeerOrderShipmentDto record
- [x] 2.1.2 Add validation annotations following existing patterns
  - [x] 2.1.2.1 Add @NotNull for required fields
  - [x] 2.1.2.2 Add @NotBlank for string fields
  - [x] 2.1.2.3 Add @Size constraints where appropriate
- [x] 2.1.3 Include all entity properties (id, version, createdDate, updatedDate, shipmentDate, carrier, trackingNumber, beerOrderId)

### 2.2 Command Objects
- [x] 2.2.1 Create CreateBeerOrderShipmentCommand record
- [x] 2.2.2 Include shipmentDate, carrier, trackingNumber, beerOrderId
- [x] 2.2.3 Add validation annotations for business rules
- [x] 2.2.4 Create UpdateBeerOrderShipmentCommand record
- [x] 2.2.5 Include fields that can be updated (shipmentDate, carrier, trackingNumber)

### 2.3 Update Existing DTOs
- [x] 2.3.1 Update BeerOrderDto to include Set<BeerOrderShipmentDto> shipments
- [x] 2.3.2 Add @Valid annotation for shipments collection
- [x] 2.3.3 Ensure proper validation cascading

## 3. Mapping Layer

### 3.1 MapStruct Mapper
- [x] 3.1.1 Create BeerOrderShipmentMapper interface
- [x] 3.1.2 Add @Mapper annotation with componentModel = "spring"
- [x] 3.1.3 Implement entity to DTO mapping methods
- [x] 3.1.4 Implement DTO to entity mapping methods
- [x] 3.1.5 Implement command to entity mapping methods
- [x] 3.1.6 Configure custom mappings if needed
- [x] 3.1.7 Handle bidirectional relationship mapping carefully

### 3.2 Update Existing Mappers
- [x] 3.2.1 Update BeerOrderMapper to handle shipments collection
- [x] 3.2.2 Add mapping for shipments in both directions
- [x] 3.2.3 Ensure proper handling of circular references

## 4. Repository Layer

### 4.1 Repository Interface
- [x] 4.1.1 Create BeerOrderShipmentRepository interface
- [x] 4.1.2 Extend JpaRepository<BeerOrderShipment, Integer>
- [x] 4.1.3 Add custom query methods as needed
  - [x] 4.1.3.1 findByBeerOrderId(Integer beerOrderId)
  - [x] 4.1.3.2 findByTrackingNumber(String trackingNumber)
  - [x] 4.1.3.3 findByCarrier(String carrier)
- [x] 4.1.4 Use package-private visibility following guidelines

## 5. Service Layer

### 5.1 Service Interface
- [x] 5.1.1 Create BeerOrderShipmentService interface
- [x] 5.1.2 Define CRUD operations
  - [x] 5.1.2.1 List<BeerOrderShipmentDto> getAllBeerOrderShipments()
  - [x] 5.1.2.2 Optional<BeerOrderShipmentDto> getBeerOrderShipmentById(Integer id)
  - [x] 5.1.2.3 List<BeerOrderShipmentDto> getBeerOrderShipmentsByBeerOrderId(Integer beerOrderId)
  - [x] 5.1.2.4 BeerOrderShipmentDto createBeerOrderShipment(CreateBeerOrderShipmentCommand command)
  - [x] 5.1.2.5 BeerOrderShipmentDto updateBeerOrderShipment(Integer id, UpdateBeerOrderShipmentCommand command)
  - [x] 5.1.2.6 void deleteBeerOrderShipmentById(Integer id)

### 5.2 Service Implementation
- [x] 5.2.1 Create BeerOrderShipmentServiceImpl class
- [x] 5.2.2 Use constructor injection with final fields
- [x] 5.2.3 Inject BeerOrderShipmentRepository and BeerOrderShipmentMapper
- [x] 5.2.4 Implement all interface methods
- [x] 5.2.5 Add @Transactional annotations
  - [x] 5.2.5.1 Use @Transactional(readOnly = true) for query methods
  - [x] 5.2.5.2 Use @Transactional for data-modifying methods
- [x] 5.2.6 Add proper exception handling
- [x] 5.2.7 Validate business rules (e.g., beer order exists)

## 6. Controller Layer

### 6.1 REST Controller
- [x] 6.1.1 Create BeerOrderShipmentController class
- [x] 6.1.2 Use @RestController and @RequestMapping("/api/v1/beer-order-shipments")
- [x] 6.1.3 Use package-private visibility for controller methods
- [x] 6.1.4 Use constructor injection for service dependency
- [x] 6.1.5 Implement CRUD endpoints
  - [x] 6.1.5.1 GET /api/v1/beer-order-shipments - getAllBeerOrderShipments()
  - [x] 6.1.5.2 GET /api/v1/beer-order-shipments/{id} - getBeerOrderShipmentById()
  - [x] 6.1.5.3 GET /api/v1/beer-order-shipments?beerOrderId={id} - filter by beer order
  - [x] 6.1.5.4 POST /api/v1/beer-order-shipments - createBeerOrderShipment()
  - [x] 6.1.5.5 PUT /api/v1/beer-order-shipments/{id} - updateBeerOrderShipment()
  - [x] 6.1.5.6 DELETE /api/v1/beer-order-shipments/{id} - deleteBeerOrderShipment()

### 6.2 Response Handling
- [x] 6.2.1 Use ResponseEntity<T> for all endpoints
- [x] 6.2.2 Return appropriate HTTP status codes
  - [x] 6.2.2.1 200 OK for successful GET/PUT
  - [x] 6.2.2.2 201 Created for successful POST
  - [x] 6.2.2.3 204 No Content for successful DELETE
  - [x] 6.2.2.4 404 Not Found when resource doesn't exist
- [x] 6.2.3 Use @Valid for request body validation
- [x] 6.2.4 Handle query parameters properly

### 6.3 Exception Handling
- [x] 6.3.1 Create BeerOrderShipmentNotFoundException
- [x] 6.3.2 Update ControllerExceptionHandler to handle new exceptions
- [x] 6.3.3 Return consistent error responses

## 7. Testing Layer

### 7.1 Unit Tests
- [x] 7.1.1 Create BeerOrderShipmentMapperTest
  - [x] 7.1.1.1 Test entity to DTO mapping
  - [x] 7.1.1.2 Test DTO to entity mapping
  - [x] 7.1.1.3 Test command to entity mapping
  - [x] 7.1.1.4 Test null handling
- [x] 7.1.2 Create BeerOrderShipmentServiceImplTest
  - [x] 7.1.2.1 Test all service methods
  - [x] 7.1.2.2 Test exception scenarios
  - [x] 7.1.2.3 Test transaction boundaries
  - [x] 7.1.2.4 Mock repository and mapper dependencies
- [x] 7.1.3 Create BeerOrderShipmentControllerTest
  - [x] 7.1.3.1 Test all REST endpoints
  - [x] 7.1.3.2 Test request validation
  - [x] 7.1.3.3 Test response status codes
  - [x] 7.1.3.4 Test query parameter handling

### 7.2 Repository Tests
- [x] 7.2.1 Create BeerOrderShipmentRepositoryTest
- [x] 7.2.2 Test custom query methods
- [x] 7.2.3 Test entity relationships
- [x] 7.2.4 Test cascade operations
- [x] 7.2.5 Use @DataJpaTest annotation

### 7.3 Integration Tests
- [x] 7.3.1 Create BeerOrderShipmentIntegrationTest
- [x] 7.3.2 Use @SpringBootTest(webEnvironment = RANDOM_PORT)
- [x] 7.3.3 Test complete API workflows
- [x] 7.3.4 Test with TestRestTemplate
- [x] 7.3.5 Test database transactions end-to-end

### 7.4 Update Existing Tests
- [x] 7.4.1 Update BeerOrderMapperTest to handle shipments
- [x] 7.4.2 Update BeerOrderServiceImplTest if needed
- [x] 7.4.3 Update BeerOrderControllerTest if endpoints are affected
- [x] 7.4.4 Update BeerOrderIntegrationTest to include shipments

## 8. OpenAPI Documentation

### 8.1 OpenAPI Specification
- [x] 8.1.1 Create components/schemas/BeerOrderShipmentDto.yaml
- [x] 8.1.2 Create components/schemas/CreateBeerOrderShipmentCommand.yaml
- [x] 8.1.3 Create components/schemas/UpdateBeerOrderShipmentCommand.yaml
- [x] 8.1.4 Create paths/beer-order-shipments.yaml (collection endpoints)
- [x] 8.1.5 Create paths/beer-order-shipments_{id}.yaml (individual resource endpoints)

### 8.2 Schema Definitions
- [x] 8.2.1 Define all properties with correct types
- [x] 8.2.2 Add validation rules (required, format, etc.)
- [x] 8.2.3 Include examples for better documentation
- [x] 8.2.4 Add descriptions for all fields

### 8.3 Path Operations
- [x] 8.3.1 Document all HTTP methods
- [x] 8.3.2 Define request/response schemas
- [x] 8.3.3 Add proper status codes
- [x] 8.3.4 Include query parameters documentation
- [x] 8.3.5 Add error response definitions

### 8.4 Integration and Testing
- [x] 8.4.1 Update main openapi.yaml to reference new components
- [x] 8.4.2 Run `npm test` to validate specification
- [x] 8.4.3 Update BeerOrderDto.yaml to include shipments if needed
- [x] 8.4.4 Ensure consistent naming conventions

## 9. Final Integration and Testing

### 9.1 Database Migration Testing
- [x] 9.1.1 Test migration on clean database
- [x] 9.1.2 Test migration with existing data
- [x] 9.1.3 Verify foreign key constraints work correctly

### 9.2 End-to-End Testing
- [x] 9.2.1 Run all tests: `mvn test`
- [x] 9.2.2 Verify application starts successfully
- [x] 9.2.3 Test API endpoints manually or with integration tests
- [x] 9.2.4 Validate OpenAPI documentation renders correctly

### 9.3 Code Review and Cleanup
- [x] 9.3.1 Review code for Junie guidelines compliance
- [x] 9.3.2 Ensure proper constructor injection usage
- [x] 9.3.3 Verify package-private visibility where appropriate
- [x] 9.3.4 Check transaction boundary definitions
- [x] 9.3.5 Validate exception handling consistency

## 10. Deployment Considerations

### 10.1 Configuration Updates
- [x] 10.1.1 Verify no additional configuration needed for JPA
- [x] 10.1.2 Ensure Flyway picks up new migration
- [x] 10.1.3 Check if any environment-specific settings needed

### 10.2 Documentation Updates
- [x] 10.2.1 Update README.md if new endpoints should be documented
- [x] 10.2.2 Consider updating CLAUDE.md if new patterns introduced
- [x] 10.2.3 Add any new testing instructions if needed