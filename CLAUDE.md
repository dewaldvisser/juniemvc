# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Spring Boot 3 / Spring Framework 6 REST API application demonstrating a complete beer inventory and order management system. The application follows Spring Boot best practices with comprehensive testing, proper error handling, and clean architecture.

## Development Commands

### Build and Run
```bash
# Run the application
mvn spring-boot:run

# Build the project
mvn clean compile

# Run all tests
mvn test

# Clean and package
mvn clean package
```

### Testing
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=CustomerControllerTest

# Run integration tests
mvn test -Dtest=*IntegrationTest
```

### OpenAPI Documentation
```bash
# Navigate to openapi directory
cd openapi

# Install dependencies
npm install

# Validate OpenAPI specification
npm test

# Build bundled specification
npm run build

# Preview documentation locally
npm start
```

## Architecture Overview

### Core Domain Structure
- **BaseEntity**: Abstract superclass for all entities with common fields (id, version, createdDate, updatedDate)
- **Entities**: Beer, Customer, BeerOrder, BeerOrderLine, BeerOrderShipment extending BaseEntity
- **DTOs**: Separate data transfer objects for API communication
- **Command Objects**: Purpose-built command records (e.g., CreateCustomerCommand, CreateBeerOrderCommand, CreateBeerOrderShipmentCommand)
- **Mappers**: MapStruct mappers for entity-DTO conversion
- **Services**: Business logic layer with interface-implementation pattern
- **Controllers**: REST controllers with proper exception handling

### Key Technologies
- **Spring Boot 3.4.5** with Java 21
- **Spring Data JPA** with H2 database
- **Flyway** for database migrations
- **MapStruct** for object mapping
- **Lombok** for boilerplate reduction
- **Bean Validation** for input validation

### Database Schema
Database migrations are in `src/main/resources/db/migration/`:
- V1: Initial schema (Beer, BeerOrder, BeerOrderLine tables)
- V2: Customer table
- V3: Rename update_date columns to updated_date
- V4: Create beer_order_shipment table

### API Structure
Base URL: `/api/v1/`

**Beer Management**:
- GET/POST `/beers` - List/create beers
- GET/PUT/DELETE `/beers/{id}` - Individual beer operations

**Customer Management**:
- GET/POST `/customers` - List/create customers
- GET/PUT/DELETE `/customers/{id}` - Individual customer operations

**Order Management**:
- GET/POST `/beer-orders` - List/create orders
- GET/DELETE `/beer-orders/{id}` - Individual order operations
- PUT `/beer-orders/{id}/status` - Update order status

**Shipment Management**:
- GET/POST `/beer-order-shipments` - List/create shipments
- GET/PUT/DELETE `/beer-order-shipments/{id}` - Individual shipment operations
- GET `/beer-order-shipments?beerOrderId={id}` - Filter shipments by order

### Error Handling
Global exception handler in `ControllerExceptionHandler` with custom exceptions:
- `BeerNotFoundException`
- `CustomerNotFoundException`
- `BeerOrderNotFoundException`
- `BeerOrderShipmentNotFoundException`
- `InsufficientInventoryException`
- `InvalidOrderStatusException`

### Testing Strategy
- **Unit Tests**: Services, controllers, mappers, repositories
- **Integration Tests**: Full API endpoint testing with `@SpringBootTest(webEnvironment = RANDOM_PORT)`
- **Repository Tests**: Data access layer testing
- **Transaction Testing**: Database transaction behavior

## Development Guidelines

### Dependency Injection
- Use constructor injection with `final` fields
- Avoid `@Autowired` on constructors (auto-detected with single constructor)
- Make all mandatory dependencies `final`

### Service Layer
- Interface-implementation pattern for all services
- Define clear transaction boundaries with `@Transactional`
- Use `@Transactional(readOnly = true)` for query-only methods
- Use command objects for business operations (e.g., CreateCustomerCommand)
- Update entities using MapStruct mappers after fetching from database

### Controller Layer
- Use package-private visibility when possible
- REST controllers with proper HTTP status codes via `ResponseEntity<T>`
- Input validation using Bean Validation on DTOs
- Exception handling delegated to global handler
- Never expose entities directly - use DTOs

### Entity Development
- All entities extend `BaseEntity` for common fields
- Use Lombok annotations: `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@SuperBuilder`
- Entity relationships properly mapped with JPA annotations
- Use `@Column(name = "column_name")` for snake_case database columns when entity fields use camelCase
- Configure bidirectional relationships with `@OneToMany` and `@ManyToOne` annotations
- Use `cascade = CascadeType.ALL` and `orphanRemoval = true` for parent-child relationships
- Add convenience methods for managing bidirectional relationships

### Database Migrations
- Use Flyway with naming convention: `V{version}__{description}.sql`
- Place migrations in `src/main/resources/db/migration/`
- Use sequential version numbers starting from V1
- Write H2 compliant SQL
- When adding foreign keys, add column first, then constraint in separate statement

### Mapper Configuration
- MapStruct mappers with Spring component model
- Configured for Lombok compatibility via maven plugin
- Custom mapping methods for complex transformations
- After modifying mappers, recompile to generate implementations
- For entity relationships, avoid nested object creation in `@Mapping` annotations
- Use `@Mapping(target = "relationshipField", ignore = true)` and handle relationships manually in service layer
- Map foreign key IDs with `@Mapping(source = "entity.id", target = "entityId")` for DTOs

### OpenAPI Documentation
OpenAPI specification in `/openapi` directory with modular structure:
- `openapi/openapi.yaml` - Main specification file
- `paths/` - Individual path operations (e.g., `users_{username}.yaml`)
- `components/schemas/` - Schema definitions
- Use `$ref` for external file references
- Validate with `npm test` before committing

### Configuration
- Set `spring.jpa.open-in-view=false` to disable Open Session in View
- Use `@ConfigurationProperties` for grouped configuration
- Prefer environment variables over profiles for different environments

### Testing
- Use random ports for integration tests: `@SpringBootTest(webEnvironment = RANDOM_PORT)`
- Consider Testcontainers for integration tests with real dependencies
- Use specific Docker image versions, not `latest`

### Task Lists
When creating task lists, use enumerated structure with checkboxes:
```
# Task Description

## 1. Section 1
- [] 1.1 Task 1
- [] 1.2 Task 2
  - [] 1.2.1 Sub-task 1
  - [] 1.2.2 Sub-task 2
```