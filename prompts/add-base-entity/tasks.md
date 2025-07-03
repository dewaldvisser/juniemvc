# BaseEntity Refactoring Task List

## 1. Create BaseEntity Class

### 1.1 BaseEntity Implementation
- [x] 1.1.1 Create BaseEntity.java file in src/main/java/guru/springframework/juniemvc/entities/
- [x] 1.1.2 Add @MappedSuperclass annotation to BaseEntity class
- [x] 1.1.3 Add Lombok annotations (@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor, @SuperBuilder)
- [x] 1.1.4 Add common fields with proper JPA annotations:
  - [x] 1.1.4.1 Add id field with @Id and @GeneratedValue(strategy = GenerationType.IDENTITY)
  - [x] 1.1.4.2 Add version field with @Version annotation
  - [x] 1.1.4.3 Add createdDate field with @CreationTimestamp and @Column(updatable = false)
  - [x] 1.1.4.4 Add updatedDate field with @UpdateTimestamp (rename from updateDate)
- [x] 1.1.5 Add proper JavaDoc documentation for BaseEntity class

## 2. Refactor Existing Entities

### 2.1 Beer Entity Refactoring
- [x] 2.1.1 Update Beer.java to extend BaseEntity
- [x] 2.1.2 Remove common fields (id, version, createdDate, updateDate) from Beer entity
- [x] 2.1.3 Change @Builder to @SuperBuilder annotation
- [x] 2.1.4 Update imports to include BaseEntity
- [x] 2.1.5 Verify all Beer-specific fields and relationships remain intact

### 2.2 Customer Entity Refactoring
- [x] 2.2.1 Update Customer.java to extend BaseEntity
- [x] 2.2.2 Remove common fields (id, version, createdDate, updateDate) from Customer entity
- [x] 2.2.3 Change @Builder to @SuperBuilder annotation
- [x] 2.2.4 Update imports to include BaseEntity
- [x] 2.2.5 Verify all Customer-specific fields and relationships remain intact

### 2.3 BeerOrder Entity Refactoring
- [x] 2.3.1 Update BeerOrder.java to extend BaseEntity
- [x] 2.3.2 Remove common fields (id, version, createdDate, updateDate) from BeerOrder entity
- [x] 2.3.3 Change @Builder to @SuperBuilder annotation
- [x] 2.3.4 Update imports to include BaseEntity
- [x] 2.3.5 Verify all BeerOrder-specific fields and relationships remain intact

### 2.4 BeerOrderLine Entity Refactoring
- [x] 2.4.1 Update BeerOrderLine.java to extend BaseEntity
- [x] 2.4.2 Remove common fields (id, version, createdDate, updateDate) from BeerOrderLine entity
- [x] 2.4.3 Change @Builder to @SuperBuilder annotation
- [x] 2.4.4 Update imports to include BaseEntity
- [x] 2.4.5 Verify all BeerOrderLine-specific fields and relationships remain intact

## 3. Update DTOs and Models

### 3.1 DTO Field Consistency Updates
- [x] 3.1.1 Update BeerDto.java to use updatedDate instead of updateDate (if applicable)
- [x] 3.1.2 Update CustomerDto.java to use updatedDate instead of updateDate (if applicable)
- [x] 3.1.3 Update BeerOrderDto.java to use updatedDate instead of updateDate (if applicable)
- [x] 3.1.4 Update BeerOrderLineDto.java to use updatedDate instead of updateDate (if applicable)
- [x] 3.1.5 Verify all DTO field names are consistent with entity changes

## 4. Update Mappers

### 4.1 MapStruct Mapper Updates
- [x] 4.1.1 Review BeerMapper.java for inheritance compatibility
- [x] 4.1.2 Review CustomerMapper.java for inheritance compatibility
- [x] 4.1.3 Review BeerOrderMapper.java for inheritance compatibility
- [x] 4.1.4 Review BeerOrderLineMapper.java for inheritance compatibility
- [x] 4.1.5 Verify mapping of timestamp fields (updateDate to updatedDate)
- [x] 4.1.6 Test all mappers to ensure they work with new inheritance structure

## 5. Update Flyway Migrations

### 5.1 Database Schema Consistency
- [x] 5.1.1 Review existing migrations (V1__Create_initial_schema.sql, V2__Add_customer_table.sql)
- [x] 5.1.2 Check if column renaming is needed (update_date to updated_date)
- [x] 5.1.3 Create V3__Rename_update_date_columns.sql migration if field renaming is required
  - [x] 5.1.3.1 Rename update_date to updated_date in beer table
  - [x] 5.1.3.2 Rename update_date to updated_date in customer table
  - [x] 5.1.3.3 Rename update_date to updated_date in beer_order table
  - [x] 5.1.3.4 Rename update_date to updated_date in beer_order_line table
- [x] 5.1.4 Ensure all tables have consistent column naming
- [x] 5.1.5 Test migration scripts on development database

## 6. Update Repository Layer

### 6.1 Repository Interface Updates
- [x] 6.1.1 Review BeerRepository.java for compatibility with BaseEntity
- [x] 6.1.2 Review CustomerRepository.java for compatibility with BaseEntity
- [x] 6.1.3 Review BeerOrderRepository.java for compatibility with BaseEntity
- [x] 6.1.4 Review BeerOrderLineRepository.java for compatibility with BaseEntity
- [x] 6.1.5 Update any custom queries that reference timestamp fields
- [x] 6.1.6 Verify all repository methods work with inheritance structure

## 7. Update Service Layer

### 7.1 Service Implementation Updates
- [x] 7.1.1 Review BeerServiceImpl.java for compatibility with BaseEntity
- [x] 7.1.2 Review CustomerServiceImpl.java for compatibility with BaseEntity
- [x] 7.1.3 Review BeerOrderServiceImpl.java for compatibility with BaseEntity
- [x] 7.1.4 Verify any code that directly accesses timestamp fields
- [x] 7.1.5 Update builder patterns to use @SuperBuilder in service implementations
- [x] 7.1.6 Test all service methods with new inheritance structure

## 8. Update Tests

### 8.1 Unit Tests
- [x] 8.1.1 Update BeerMapperTest.java for new inheritance structure
- [x] 8.1.2 Update CustomerMapperTest.java for new inheritance structure
- [x] 8.1.3 Update BeerOrderMapperTest.java for new inheritance structure
- [x] 8.1.4 Update BeerOrderLineMapperTest.java for new inheritance structure
- [x] 8.1.5 Update BeerServiceImplTest.java for @SuperBuilder usage
- [x] 8.1.6 Update CustomerServiceImplTest.java for @SuperBuilder usage
- [x] 8.1.7 Update BeerOrderServiceImplTest.java for @SuperBuilder usage

### 8.2 Repository Tests
- [x] 8.2.1 Update BeerRepositoryTest.java for BaseEntity compatibility
- [x] 8.2.2 Update CustomerRepositoryTest.java for BaseEntity compatibility
- [x] 8.2.3 Update BeerOrderRepositoryTest.java for BaseEntity compatibility
- [x] 8.2.4 Update BeerOrderLineRepositoryTest.java for BaseEntity compatibility
- [x] 8.2.5 Verify timestamp field assertions (updateDate to updatedDate)

### 8.3 Controller Tests
- [x] 8.3.1 Update BeerControllerTest.java for new entity structure
- [x] 8.3.2 Update CustomerControllerTest.java for new entity structure
- [x] 8.3.3 Update BeerOrderControllerTest.java for new entity structure
- [x] 8.3.4 Update test data creation to use @SuperBuilder

### 8.4 Integration Tests
- [x] 8.4.1 Update CustomerIntegrationTest.java for BaseEntity changes
- [x] 8.4.2 Update BeerOrderIntegrationTest.java for BaseEntity changes
- [x] 8.4.3 Verify database operations work correctly with inheritance

## 9. Validation and Testing

### 9.1 Comprehensive Testing Strategy
- [x] 9.1.1 Run all unit tests and ensure they pass
- [x] 9.1.2 Run all integration tests and verify database operations
- [x] 9.1.3 Test @SuperBuilder functionality across all entities
- [x] 9.1.4 Verify entity inheritance works properly
- [x] 9.1.5 Test DTO mapping with new structure
- [x] 9.1.6 Verify timestamp fields are populated correctly

### 9.2 Regression Testing
- [x] 9.2.1 Run full test suite to ensure no regressions
- [x] 9.2.2 Test entity creation, update, and retrieval operations
- [x] 9.2.3 Test all CRUD operations through REST endpoints
- [x] 9.2.4 Verify application starts successfully
- [x] 9.2.5 Test entity relationships remain intact

## 10. Implementation Order and Final Steps

### 10.1 Implementation Sequence Verification
- [] 10.1.1 Verify BaseEntity class is created first
- [] 10.1.2 Verify all entities are updated to extend BaseEntity
- [] 10.1.3 Verify DTOs are updated for field consistency
- [] 10.1.4 Verify Flyway migrations are updated
- [] 10.1.5 Verify all tests are updated and passing
- [] 10.1.6 Verify mappers handle inheritance correctly

### 10.2 Final Quality Assurance
- [] 10.2.1 All tests pass (unit, integration, controller)
- [] 10.2.2 Application starts successfully
- [] 10.2.3 All CRUD operations work correctly
- [] 10.2.4 Timestamp fields populate automatically
- [] 10.2.5 Entity relationships remain intact
- [] 10.2.6 No performance degradation observed

## 11. Success Criteria Checklist

### 11.1 Core Requirements Completion
- [] 11.1.1 BaseEntity class created with all required fields and annotations
- [] 11.1.2 All entities successfully extend BaseEntity
- [] 11.1.3 All entities use @SuperBuilder annotation
- [] 11.1.4 Common fields removed from individual entities
- [] 11.1.5 Field renamed from updateDate to updatedDate
- [] 11.1.6 DTOs updated for field consistency
- [] 11.1.7 Flyway migrations updated for field renaming

### 11.2 Testing and Validation Complete
- [] 11.2.1 All tests updated and passing
- [] 11.2.2 No regression in functionality
- [] 11.2.3 Code follows Spring Boot best practices
- [] 11.2.4 All mappers work with inheritance structure
- [] 11.2.5 Repository layer compatible with BaseEntity
- [] 11.2.6 Service layer updated for @SuperBuilder usage

### 11.3 Documentation and Cleanup
- [] 11.3.1 JavaDoc documentation added to BaseEntity
- [] 11.3.2 Code comments updated where necessary
- [] 11.3.3 Remove any unused imports
- [] 11.3.4 Verify code formatting and style consistency
- [] 11.3.5 Update any relevant project documentation
