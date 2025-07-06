# Customer Entity Implementation Plan

## Overview
This plan outlines the implementation of a new Customer entity with full CRUD functionality, following Spring Boot best practices and the existing project patterns.

## Requirements Analysis
Based on the requirements.md file, we need to:
- Add a Customer entity with specific properties
- Establish OneToMany relationship with BeerOrder
- Create complete CRUD functionality with all supporting components
- Add comprehensive tests
- Update OpenAPI documentation
- Ensure all tests pass

## Implementation Plan

### 1. Database Layer

#### 1.1 Flyway Migration Script
**File**: `src/main/resources/db/migration/V2__Add_customer_table.sql`
- Create customer table with all required fields
- Add foreign key constraint to beer_order table
- Follow existing naming conventions (snake_case for columns)

**Customer Table Structure**:
```sql
CREATE TABLE customer (
    id INTEGER NOT NULL AUTO_INCREMENT,
    version INTEGER,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone_number VARCHAR(255),
    address_line_1 VARCHAR(255) NOT NULL,
    address_line_2 VARCHAR(255),
    city VARCHAR(255) NOT NULL,
    state VARCHAR(255) NOT NULL,
    postal_code VARCHAR(255) NOT NULL,
    created_date TIMESTAMP,
    update_date TIMESTAMP,
    PRIMARY KEY (id)
);

ALTER TABLE beer_order ADD COLUMN customer_id INTEGER;
ALTER TABLE beer_order ADD FOREIGN KEY (customer_id) REFERENCES customer(id);
```

### 2. Entity Layer

#### 2.1 Customer Entity
**File**: `src/main/java/guru/springframework/juniemvc/entities/Customer.java`
- Follow existing entity patterns (Lombok annotations, JPA annotations)
- Include all required properties with proper validation
- Add OneToMany relationship with BeerOrder
- Include convenience methods for managing relationships
- Use @CreationTimestamp and @UpdateTimestamp for audit fields

**Key Features**:
- Use Integer for ID (consistent with existing entities)
- Include @Version for optimistic locking
- Proper nullable/non-nullable constraints
- Bidirectional relationship management methods

#### 2.2 Update BeerOrder Entity
**File**: `src/main/java/guru/springframework/juniemvc/entities/BeerOrder.java`
- Add ManyToOne relationship to Customer
- Update existing methods if needed
- Maintain backward compatibility

### 3. Model Layer (DTOs and Commands)

#### 3.1 Customer DTO
**File**: `src/main/java/guru/springframework/juniemvc/models/CustomerDto.java`
- Include all customer properties
- Use proper validation annotations
- Follow existing DTO patterns

#### 3.2 Create Customer Command
**File**: `src/main/java/guru/springframework/juniemvc/models/CreateCustomerCommand.java`
- Include only fields needed for creation (exclude id, version, timestamps)
- Add Jakarta validation annotations
- Follow existing command patterns

#### 3.3 Update Customer Command
**File**: `src/main/java/guru/springframework/juniemvc/models/UpdateCustomerCommand.java`
- Include fields that can be updated
- Add proper validation
- Follow existing patterns

#### 3.4 Update BeerOrder DTO
**File**: `src/main/java/guru/springframework/juniemvc/models/BeerOrderDto.java`
- Add customer reference (customerId or nested CustomerDto)
- Maintain backward compatibility

### 4. Repository Layer

#### 4.1 Customer Repository
**File**: `src/main/java/guru/springframework/juniemvc/repositories/CustomerRepository.java`
- Extend JpaRepository<Customer, Integer>
- Add custom query methods if needed (e.g., findByEmail, findByName)
- Follow existing repository patterns

### 5. Mapper Layer

#### 5.1 Customer Mapper
**File**: `src/main/java/guru/springframework/juniemvc/mappers/CustomerMapper.java`
- Use MapStruct for mapping between entities and DTOs
- Include methods for:
  - Entity to DTO conversion
  - Create command to entity conversion
  - Update command to entity conversion
- Handle relationship mapping appropriately
- Follow existing mapper patterns

#### 5.2 Update BeerOrder Mapper
**File**: `src/main/java/guru/springframework/juniemvc/mappers/BeerOrderMapper.java`
- Update to handle customer relationship
- Ensure proper mapping of customer data

### 6. Service Layer

#### 6.1 Customer Service Interface
**File**: `src/main/java/guru/springframework/juniemvc/services/CustomerService.java`
- Define CRUD operations:
  - findAll() with pagination support
  - findById(Integer id)
  - create(CreateCustomerCommand command)
  - update(Integer id, UpdateCustomerCommand command)
  - deleteById(Integer id)
- Follow existing service interface patterns

#### 6.2 Customer Service Implementation
**File**: `src/main/java/guru/springframework/juniemvc/services/CustomerServiceImpl.java`
- Implement CustomerService interface
- Use constructor injection for dependencies
- Add proper transaction boundaries (@Transactional)
- Include proper error handling
- Follow existing service implementation patterns

### 7. Controller Layer

#### 7.1 Customer Controller
**File**: `src/main/java/guru/springframework/juniemvc/controllers/CustomerController.java`
- Implement RESTful CRUD endpoints:
  - GET /api/v1/customers (with pagination)
  - GET /api/v1/customers/{id}
  - POST /api/v1/customers
  - PUT /api/v1/customers/{id}
  - DELETE /api/v1/customers/{id}
- Use ResponseEntity for proper HTTP status codes
- Add proper validation
- Follow REST API design principles
- Use package-private visibility where appropriate

### 8. Exception Handling

#### 8.1 Customer-specific Exceptions
**Files**: 
- `src/main/java/guru/springframework/juniemvc/exceptions/CustomerNotFoundException.java`
- Update `src/main/java/guru/springframework/juniemvc/controllers/ControllerExceptionHandler.java`

- Add customer-specific exception handling
- Return consistent error responses using ProblemDetails format
- Follow existing exception handling patterns

### 9. Testing Strategy

#### 9.1 Unit Tests
**Repository Tests**:
- `src/test/java/guru/springframework/juniemvc/repositories/CustomerRepositoryTest.java`
- Test CRUD operations, custom queries, and constraints

**Mapper Tests**:
- `src/test/java/guru/springframework/juniemvc/mappers/CustomerMapperTest.java`
- Test all mapping scenarios including edge cases

**Service Tests**:
- `src/test/java/guru/springframework/juniemvc/services/CustomerServiceImplTest.java`
- Test business logic, error handling, and transaction boundaries
- Use Mockito for mocking dependencies

**Controller Tests**:
- `src/test/java/guru/springframework/juniemvc/controllers/CustomerControllerTest.java`
- Test HTTP endpoints, request/response handling, and validation
- Use MockMvc for testing

#### 9.2 Integration Tests
**Integration Test**:
- `src/test/java/guru/springframework/juniemvc/integration/CustomerIntegrationTest.java`
- Test end-to-end functionality using Testcontainers
- Test with real database interactions
- Use @SpringBootTest with RANDOM_PORT

### 10. OpenAPI Documentation

#### 10.1 Customer API Paths
**Files**:
- `openapi/openapi/paths/customers.yaml` - Collection operations
- `openapi/openapi/paths/customers_{id}.yaml` - Individual resource operations

#### 10.2 Customer Components
**Files**:
- `openapi/openapi/components/schemas/Customer.yaml`
- `openapi/openapi/components/schemas/CreateCustomerRequest.yaml`
- `openapi/openapi/components/schemas/UpdateCustomerRequest.yaml`

#### 10.3 Update Main OpenAPI Specification
**File**: `openapi/openapi/openapi.yaml`
- Add references to new customer paths
- Ensure proper API versioning and organization

### 11. Configuration Updates

#### 11.1 Application Properties
- Ensure JPA settings are appropriate for new entity
- Verify Flyway configuration for new migration

#### 11.2 Test Configuration
- Update test profiles if needed
- Ensure Testcontainers configuration supports new entity

## Implementation Order

1. **Database Layer** - Create migration script and run it
2. **Entity Layer** - Create Customer entity and update BeerOrder
3. **Repository Layer** - Create CustomerRepository
4. **Model Layer** - Create DTOs and Command objects
5. **Mapper Layer** - Create CustomerMapper and update BeerOrderMapper
6. **Service Layer** - Create service interface and implementation
7. **Controller Layer** - Create CustomerController
8. **Exception Handling** - Add customer-specific exceptions
9. **Testing** - Create comprehensive test suite
10. **OpenAPI Documentation** - Update API documentation
11. **Integration Testing** - Run full test suite and verify functionality

## Quality Assurance Checklist

### Code Quality
- [ ] Follow Spring Boot best practices (constructor injection, package-private visibility)
- [ ] Use proper transaction boundaries
- [ ] Implement proper error handling
- [ ] Follow existing code patterns and conventions
- [ ] Use appropriate validation annotations

### Testing
- [ ] Unit tests for all components (repositories, services, controllers, mappers)
- [ ] Integration tests with Testcontainers
- [ ] Test coverage for edge cases and error scenarios
- [ ] All tests pass without failures

### Documentation
- [ ] OpenAPI specification updated and valid
- [ ] API documentation follows established patterns
- [ ] Code comments where necessary

### Database
- [ ] Migration script follows naming conventions
- [ ] Foreign key constraints properly defined
- [ ] Indexes added where appropriate for performance

### API Design
- [ ] RESTful endpoint design
- [ ] Proper HTTP status codes
- [ ] Consistent request/response formats
- [ ] Proper pagination support

## Success Criteria

1. **Functional Requirements**:
   - Customer entity created with all required properties
   - OneToMany relationship with BeerOrder established
   - Full CRUD functionality implemented
   - All tests passing

2. **Technical Requirements**:
   - Code follows Spring Boot best practices
   - Proper separation of concerns maintained
   - Database migration successful
   - OpenAPI documentation updated and valid

3. **Quality Requirements**:
   - Comprehensive test coverage
   - No breaking changes to existing functionality
   - Performance considerations addressed
   - Security best practices followed

## Risk Mitigation

1. **Database Migration Risks**:
   - Test migration on copy of production data
   - Ensure rollback strategy if needed
   - Verify foreign key constraints don't break existing data

2. **Breaking Changes**:
   - Maintain backward compatibility in existing APIs
   - Use proper versioning if breaking changes are necessary
   - Update existing tests that might be affected

3. **Performance Risks**:
   - Consider lazy loading for relationships
   - Add appropriate database indexes
   - Monitor query performance in tests

## Spring Boot Best Practices Applied

This implementation plan incorporates the following Spring Boot best practices:

1. **Constructor Injection**: All services and controllers will use constructor injection with final fields
2. **Package-Private Visibility**: Controllers and configuration classes will use package-private visibility where appropriate
3. **Typed Configuration Properties**: If configuration is needed, use @ConfigurationProperties with validation
4. **Clear Transaction Boundaries**: Service methods will be properly annotated with @Transactional
5. **Disable Open Session in View**: Ensure spring.jpa.open-in-view=false is maintained
6. **Separate Web from Persistence**: Use DTOs instead of exposing entities directly
7. **REST API Design Principles**: Follow versioned, resource-oriented URLs with proper HTTP status codes
8. **Command Objects**: Use purpose-built command records for business operations
9. **Centralized Exception Handling**: Use @RestControllerAdvice for consistent error responses
10. **Testcontainers for Integration Tests**: Use real database instances for integration testing
11. **Random Port for Tests**: Use RANDOM_PORT for integration tests to avoid conflicts
12. **Proper Logging**: Use SLF4J with appropriate log levels and guard expensive operations
13. **Database Migrations with Flyway**: Follow proper versioning and naming conventions
14. **OpenAPI Documentation Structure**: Organize specifications with clear file structure and references

This comprehensive plan ensures that the Customer entity implementation follows all Spring Boot best practices while maintaining consistency with the existing codebase and providing full CRUD functionality with proper testing and documentation.