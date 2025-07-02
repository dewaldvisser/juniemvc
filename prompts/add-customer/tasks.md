# Customer Entity Implementation Tasks

## 1. Database Layer

### 1.1 Flyway Migration Script
- [x] 1.1.1 Create migration file `src/main/resources/db/migration/V2__Add_customer_table.sql`
- [x] 1.1.2 Define customer table structure with all required fields
  - [x] 1.1.2.1 Add id (INTEGER, AUTO_INCREMENT, PRIMARY KEY)
  - [x] 1.1.2.2 Add version (INTEGER) for optimistic locking
  - [x] 1.1.2.3 Add name (VARCHAR(255), NOT NULL)
  - [x] 1.1.2.4 Add email (VARCHAR(255), nullable)
  - [x] 1.1.2.5 Add phone_number (VARCHAR(255), nullable)
  - [x] 1.1.2.6 Add address_line_1 (VARCHAR(255), NOT NULL)
  - [x] 1.1.2.7 Add address_line_2 (VARCHAR(255), nullable)
  - [x] 1.1.2.8 Add city (VARCHAR(255), NOT NULL)
  - [x] 1.1.2.9 Add state (VARCHAR(255), NOT NULL)
  - [x] 1.1.2.10 Add postal_code (VARCHAR(255), NOT NULL)
  - [x] 1.1.2.11 Add created_date (TIMESTAMP)
  - [x] 1.1.2.12 Add update_date (TIMESTAMP)
- [x] 1.1.3 Add customer_id column to beer_order table
- [x] 1.1.4 Add foreign key constraint from beer_order to customer
- [x] 1.1.5 Follow snake_case naming conventions for columns

## 2. Entity Layer

### 2.1 Customer Entity
- [x] 2.1.1 Create `src/main/java/guru/springframework/juniemvc/entities/Customer.java`
- [x] 2.1.2 Add Lombok annotations (@Data, @Builder, @NoArgsConstructor, @AllArgsConstructor)
- [x] 2.1.3 Add JPA annotations (@Entity, @Table)
- [x] 2.1.4 Define entity properties
  - [x] 2.1.4.1 Add id field with @Id and @GeneratedValue
  - [x] 2.1.4.2 Add version field with @Version
  - [x] 2.1.4.3 Add name field with @Column(nullable = false)
  - [x] 2.1.4.4 Add email field
  - [x] 2.1.4.5 Add phoneNumber field
  - [x] 2.1.4.6 Add addressLine1 field with @Column(nullable = false)
  - [x] 2.1.4.7 Add addressLine2 field
  - [x] 2.1.4.8 Add city field with @Column(nullable = false)
  - [x] 2.1.4.9 Add state field with @Column(nullable = false)
  - [x] 2.1.4.10 Add postalCode field with @Column(nullable = false)
  - [x] 2.1.4.11 Add createdDate field with @CreationTimestamp
  - [x] 2.1.4.12 Add updateDate field with @UpdateTimestamp
- [x] 2.1.5 Add OneToMany relationship with BeerOrder
  - [x] 2.1.5.1 Add beerOrders field with @OneToMany annotation
  - [x] 2.1.5.2 Configure mappedBy and cascade options
  - [x] 2.1.5.3 Use Set<BeerOrder> for collection type
- [x] 2.1.6 Add convenience methods for managing relationships
  - [x] 2.1.6.1 Add addBeerOrder method
  - [x] 2.1.6.2 Add removeBeerOrder method

### 2.2 Update BeerOrder Entity
- [x] 2.2.1 Open `src/main/java/guru/springframework/juniemvc/entities/BeerOrder.java`
- [x] 2.2.2 Add ManyToOne relationship to Customer
  - [x] 2.2.2.1 Add customer field with @ManyToOne annotation
  - [x] 2.2.2.2 Add @JoinColumn for customer_id foreign key
- [x] 2.2.3 Update existing methods if needed for relationship management
- [x] 2.2.4 Ensure backward compatibility is maintained

## 3. Model Layer (DTOs and Commands)

### 3.1 Customer DTO
- [x] 3.1.1 Create `src/main/java/guru/springframework/juniemvc/models/CustomerDto.java`
- [x] 3.1.2 Define as record with all customer properties
- [x] 3.1.3 Add validation annotations
  - [x] 3.1.3.1 Add @NotBlank for required string fields
  - [x] 3.1.3.2 Add @Email for email field validation
  - [x] 3.1.3.3 Add @Size constraints where appropriate
- [x] 3.1.4 Follow existing DTO patterns and naming conventions

### 3.2 Create Customer Command
- [x] 3.2.1 Create `src/main/java/guru/springframework/juniemvc/models/CreateCustomerCommand.java`
- [x] 3.2.2 Define as record excluding id, version, and timestamps
- [x] 3.2.3 Add Jakarta validation annotations
  - [x] 3.2.3.1 Add @NotBlank for required fields
  - [x] 3.2.3.2 Add @Email for email validation
  - [x] 3.2.3.3 Add @Size constraints for string fields
- [x] 3.2.4 Follow existing command patterns

### 3.3 Update Customer Command
- [x] 3.3.1 Create `src/main/java/guru/springframework/juniemvc/models/UpdateCustomerCommand.java`
- [x] 3.3.2 Include fields that can be updated
- [x] 3.3.3 Add proper validation annotations
- [x] 3.3.4 Follow existing update command patterns

### 3.4 Update BeerOrder DTO
- [x] 3.4.1 Open `src/main/java/guru/springframework/juniemvc/models/BeerOrderDto.java`
- [x] 3.4.2 Add customer reference (customerId or nested CustomerDto)
- [x] 3.4.3 Ensure backward compatibility is maintained
- [x] 3.4.4 Update any related DTOs if necessary

## 4. Repository Layer

### 4.1 Customer Repository
- [x] 4.1.1 Create `src/main/java/guru/springframework/juniemvc/repositories/CustomerRepository.java`
- [x] 4.1.2 Extend JpaRepository<Customer, Integer>
- [x] 4.1.3 Add custom query methods
  - [x] 4.1.3.1 Add findByEmail method
  - [x] 4.1.3.2 Add findByName method (if needed)
  - [x] 4.1.3.3 Add any other custom queries as required
- [x] 4.1.4 Follow existing repository patterns and naming conventions

## 5. Mapper Layer

### 5.1 Customer Mapper
- [x] 5.1.1 Create `src/main/java/guru/springframework/juniemvc/mappers/CustomerMapper.java`
- [x] 5.1.2 Add @Mapper annotation with MapStruct configuration
- [x] 5.1.3 Define mapping methods
  - [x] 5.1.3.1 Add customerToCustomerDto method
  - [x] 5.1.3.2 Add createCustomerCommandToCustomer method
  - [x] 5.1.3.3 Add updateCustomerCommandToCustomer method
  - [x] 5.1.3.4 Add customerDtoToCustomer method (if needed)
- [x] 5.1.4 Handle relationship mapping appropriately
- [x] 5.1.5 Follow existing mapper patterns and configurations

### 5.2 Update BeerOrder Mapper
- [x] 5.2.1 Open `src/main/java/guru/springframework/juniemvc/mappers/BeerOrderMapper.java`
- [x] 5.2.2 Update to handle customer relationship mapping
- [x] 5.2.3 Ensure proper mapping of customer data
- [x] 5.2.4 Test mapping functionality

## 6. Service Layer

### 6.1 Customer Service Interface
- [x] 6.1.1 Create `src/main/java/guru/springframework/juniemvc/services/CustomerService.java`
- [x] 6.1.2 Define CRUD operation methods
  - [x] 6.1.2.1 Add findAll() method with pagination support
  - [x] 6.1.2.2 Add findById(Integer id) method
  - [x] 6.1.2.3 Add create(CreateCustomerCommand command) method
  - [x] 6.1.2.4 Add update(Integer id, UpdateCustomerCommand command) method
  - [x] 6.1.2.5 Add deleteById(Integer id) method
- [x] 6.1.3 Follow existing service interface patterns

### 6.2 Customer Service Implementation
- [x] 6.2.1 Create `src/main/java/guru/springframework/juniemvc/services/CustomerServiceImpl.java`
- [x] 6.2.2 Implement CustomerService interface
- [x] 6.2.3 Use constructor injection for dependencies
  - [x] 6.2.3.1 Inject CustomerRepository as final field
  - [x] 6.2.3.2 Inject CustomerMapper as final field
- [x] 6.2.4 Add proper transaction boundaries
  - [x] 6.2.4.1 Add @Transactional(readOnly = true) for query methods
  - [x] 6.2.4.2 Add @Transactional for data-modifying methods
- [x] 6.2.5 Implement all service methods
  - [x] 6.2.5.1 Implement findAll with pagination
  - [x] 6.2.5.2 Implement findById with proper error handling
  - [x] 6.2.5.3 Implement create method
  - [x] 6.2.5.4 Implement update method
  - [x] 6.2.5.5 Implement deleteById method
- [x] 6.2.6 Add proper error handling and exception throwing
- [x] 6.2.7 Follow existing service implementation patterns

## 7. Controller Layer

### 7.1 Customer Controller
- [x] 7.1.1 Create `src/main/java/guru/springframework/juniemvc/controllers/CustomerController.java`
- [x] 7.1.2 Add @RestController and @RequestMapping annotations
- [x] 7.1.3 Use constructor injection for CustomerService
- [x] 7.1.4 Implement RESTful CRUD endpoints
  - [x] 7.1.4.1 GET /api/v1/customers (with pagination)
  - [x] 7.1.4.2 GET /api/v1/customers/{id}
  - [x] 7.1.4.3 POST /api/v1/customers
  - [x] 7.1.4.4 PUT /api/v1/customers/{id}
  - [x] 7.1.4.5 DELETE /api/v1/customers/{id}
- [x] 7.1.5 Use ResponseEntity for proper HTTP status codes
  - [x] 7.1.5.1 Return 200 OK for successful GET requests
  - [x] 7.1.5.2 Return 201 Created for successful POST requests
  - [x] 7.1.5.3 Return 204 No Content for successful DELETE requests
  - [x] 7.1.5.4 Return 404 Not Found for missing resources
- [x] 7.1.6 Add proper validation using @Valid annotation
- [x] 7.1.7 Use package-private visibility where appropriate
- [x] 7.1.8 Follow REST API design principles

## 8. Exception Handling

### 8.1 Customer-specific Exceptions
- [x] 8.1.1 Create `src/main/java/guru/springframework/juniemvc/exceptions/CustomerNotFoundException.java`
- [x] 8.1.2 Follow existing exception patterns
- [x] 8.1.3 Update `src/main/java/guru/springframework/juniemvc/controllers/ControllerExceptionHandler.java`
  - [x] 8.1.3.1 Add @ExceptionHandler for CustomerNotFoundException
  - [x] 8.1.3.2 Return consistent error responses using ProblemDetails format
  - [x] 8.1.3.3 Follow existing exception handling patterns

## 9. Testing Strategy

### 9.1 Repository Tests
- [x] 9.1.1 Create `src/test/java/guru/springframework/juniemvc/repositories/CustomerRepositoryTest.java`
- [x] 9.1.2 Test CRUD operations
  - [x] 9.1.2.1 Test save and findById operations
  - [x] 9.1.2.2 Test findAll operation
  - [x] 9.1.2.3 Test update operations
  - [x] 9.1.2.4 Test delete operations
- [x] 9.1.3 Test custom query methods
  - [x] 9.1.3.1 Test findByEmail method
  - [x] 9.1.3.2 Test findByName method (if implemented)
- [x] 9.1.4 Test constraints and validation
- [x] 9.1.5 Use @DataJpaTest annotation

### 9.2 Mapper Tests
- [x] 9.2.1 Create `src/test/java/guru/springframework/juniemvc/mappers/CustomerMapperTest.java`
- [x] 9.2.2 Test all mapping scenarios
  - [x] 9.2.2.1 Test entity to DTO mapping
  - [x] 9.2.2.2 Test create command to entity mapping
  - [x] 9.2.2.3 Test update command to entity mapping
- [x] 9.2.3 Test edge cases and null handling
- [x] 9.2.4 Test relationship mapping

### 9.3 Service Tests
- [x] 9.3.1 Create `src/test/java/guru/springframework/juniemvc/services/CustomerServiceImplTest.java`
- [x] 9.3.2 Test business logic for all service methods
  - [x] 9.3.2.1 Test findAll method with pagination
  - [x] 9.3.2.2 Test findById method (success and not found cases)
  - [x] 9.3.2.3 Test create method
  - [x] 9.3.2.4 Test update method (success and not found cases)
  - [x] 9.3.2.5 Test deleteById method (success and not found cases)
- [x] 9.3.3 Test error handling and exception scenarios
- [x] 9.3.4 Use Mockito for mocking dependencies
- [x] 9.3.5 Test transaction boundaries

### 9.4 Controller Tests
- [x] 9.4.1 Create `src/test/java/guru/springframework/juniemvc/controllers/CustomerControllerTest.java`
- [x] 9.4.2 Test HTTP endpoints using MockMvc
  - [x] 9.4.2.1 Test GET /api/v1/customers endpoint
  - [x] 9.4.2.2 Test GET /api/v1/customers/{id} endpoint
  - [x] 9.4.2.3 Test POST /api/v1/customers endpoint
  - [x] 9.4.2.4 Test PUT /api/v1/customers/{id} endpoint
  - [x] 9.4.2.5 Test DELETE /api/v1/customers/{id} endpoint
- [x] 9.4.3 Test request/response handling
- [x] 9.4.4 Test validation scenarios
- [x] 9.4.5 Test error handling and HTTP status codes
- [x] 9.4.6 Use @WebMvcTest annotation

### 9.5 Integration Tests
- [x] 9.5.1 Create `src/test/java/guru/springframework/juniemvc/integration/CustomerIntegrationTest.java`
- [x] 9.5.2 Test end-to-end functionality using Testcontainers
- [x] 9.5.3 Test with real database interactions
- [x] 9.5.4 Use @SpringBootTest with RANDOM_PORT
- [x] 9.5.5 Test complete CRUD workflows
- [x] 9.5.6 Test relationship functionality with BeerOrder
- [x] 9.5.7 Verify database constraints and foreign keys

## 10. OpenAPI Documentation

### 10.1 Customer API Paths
- [x] 10.1.1 Create `openapi/openapi/paths/customers.yaml` for collection operations
  - [x] 10.1.1.1 Define GET /customers endpoint with pagination
  - [x] 10.1.1.2 Define POST /customers endpoint
- [x] 10.1.2 Create `openapi/openapi/paths/customers_{id}.yaml` for individual resource operations
  - [x] 10.1.2.1 Define GET /customers/{id} endpoint
  - [x] 10.1.2.2 Define PUT /customers/{id} endpoint
  - [x] 10.1.2.3 Define DELETE /customers/{id} endpoint

### 10.2 Customer Components
- [x] 10.2.1 Create `openapi/openapi/components/schemas/Customer.yaml`
  - [x] 10.2.1.1 Define Customer schema with all properties
  - [x] 10.2.1.2 Add proper data types and constraints
- [x] 10.2.2 Create `openapi/openapi/components/schemas/CreateCustomerRequest.yaml`
  - [x] 10.2.2.1 Define schema for customer creation
  - [x] 10.2.2.2 Include validation requirements
- [x] 10.2.3 Create `openapi/openapi/components/schemas/UpdateCustomerRequest.yaml`
  - [x] 10.2.3.1 Define schema for customer updates
  - [x] 10.2.3.2 Include validation requirements

### 10.3 Update Main OpenAPI Specification
- [x] 10.3.1 Open `openapi/openapi/openapi.yaml`
- [x] 10.3.2 Add references to new customer paths
  - [x] 10.3.2.1 Add reference to customers.yaml
  - [x] 10.3.2.2 Add reference to customers_{id}.yaml
- [x] 10.3.3 Ensure proper API versioning and organization
- [x] 10.3.4 Validate OpenAPI specification using npm test

## 11. Configuration Updates

### 11.1 Application Properties
- [] 11.1.1 Verify JPA settings are appropriate for new entity
- [] 11.1.2 Ensure Flyway configuration supports new migration
- [] 11.1.3 Confirm spring.jpa.open-in-view=false is maintained

### 11.2 Test Configuration
- [] 11.2.1 Update test profiles if needed
- [] 11.2.2 Ensure Testcontainers configuration supports new entity
- [] 11.2.3 Verify test database configuration

## 12. Quality Assurance and Validation

### 12.1 Code Quality Verification
- [] 12.1.1 Verify Spring Boot best practices are followed
  - [] 12.1.1.1 Constructor injection used throughout
  - [] 12.1.1.2 Package-private visibility applied where appropriate
- [] 12.1.2 Verify proper transaction boundaries are implemented
- [] 12.1.3 Verify proper error handling is implemented
- [] 12.1.4 Verify existing code patterns and conventions are followed
- [] 12.1.5 Verify appropriate validation annotations are used

### 12.2 Testing Verification
- [] 12.2.1 Run all unit tests and verify they pass
- [] 12.2.2 Run integration tests with Testcontainers and verify they pass
- [] 12.2.3 Verify test coverage for edge cases and error scenarios
- [] 12.2.4 Ensure no existing tests are broken

### 12.3 Documentation Verification
- [] 12.3.1 Validate OpenAPI specification using npm test
- [] 12.3.2 Verify API documentation follows established patterns
- [] 12.3.3 Add code comments where necessary

### 12.4 Database Verification
- [] 12.4.1 Verify migration script follows naming conventions
- [] 12.4.2 Verify foreign key constraints are properly defined
- [] 12.4.3 Add indexes where appropriate for performance
- [] 12.4.4 Test migration on copy of production data

### 12.5 API Design Verification
- [] 12.5.1 Verify RESTful endpoint design
- [] 12.5.2 Verify proper HTTP status codes are returned
- [] 12.5.3 Verify consistent request/response formats
- [] 12.5.4 Verify proper pagination support is implemented

## 13. Final Integration and Testing

### 13.1 Full System Testing
- [] 13.1.1 Run complete test suite and verify all tests pass
- [] 13.1.2 Test database migration in clean environment
- [] 13.1.3 Verify no breaking changes to existing functionality
- [] 13.1.4 Test Customer-BeerOrder relationship functionality
- [] 13.1.5 Verify API endpoints work correctly end-to-end

### 13.2 Performance and Security Verification
- [] 13.2.1 Monitor query performance in tests
- [] 13.2.2 Verify lazy loading works correctly for relationships
- [] 13.2.3 Verify security best practices are followed
- [] 13.2.4 Test with realistic data volumes

### 13.3 Documentation and Deployment Readiness
- [] 13.3.1 Final validation of OpenAPI documentation
- [] 13.3.2 Verify all code is properly documented
- [] 13.3.3 Ensure deployment scripts account for new migration
- [] 13.3.4 Verify rollback strategy is in place if needed
