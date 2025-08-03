# BaseEntity Refactoring Plan

## Overview
This plan outlines the comprehensive refactoring required to introduce a BaseEntity class and update all existing entities to extend from it. The BaseEntity will contain common fields (id, version, createdDate, updatedDate) that are currently duplicated across all entities.

## Current State Analysis

### Existing Entities
All current entities contain the following common fields:
- `Integer id` - Primary key with `@GeneratedValue(strategy = GenerationType.IDENTITY)`
- `Integer version` - Optimistic locking with `@Version`
- `LocalDateTime createdDate` - Creation timestamp with `@CreationTimestamp`
- `LocalDateTime updateDate` - Update timestamp with `@UpdateTimestamp`

**Entities to be refactored:**
1. `Beer.java`
2. `Customer.java`
3. `BeerOrder.java`
4. `BeerOrderLine.java`

### Current Lombok Annotations
All entities currently use `@Builder` annotation, which needs to be changed to `@SuperBuilder` to support inheritance.

## Implementation Plan

## 1. Create BaseEntity Class

### 1.1 BaseEntity Implementation
**File**: `src/main/java/guru/springframework/juniemvc/entities/BaseEntity.java`

**Requirements:**
- Create abstract base class with common fields
- Use appropriate JPA annotations
- Use Lombok `@SuperBuilder` and other necessary annotations
- Include proper JavaDoc documentation

**Fields to include:**
```java
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Integer id;

@Version
private Integer version;

@CreationTimestamp
@Column(updatable = false)
private LocalDateTime createdDate;

@UpdateTimestamp
private LocalDateTime updatedDate;  // Note: Rename from updateDate to updatedDate
```

**Annotations needed:**
- `@MappedSuperclass`
- `@Getter`
- `@Setter`
- `@NoArgsConstructor`
- `@AllArgsConstructor`
- `@SuperBuilder`

## 2. Refactor Existing Entities

### 2.1 Entity Refactoring Steps
For each entity (`Beer`, `Customer`, `BeerOrder`, `BeerOrderLine`):

**Changes required:**
1. Extend `BaseEntity` class
2. Remove common fields (id, version, createdDate, updateDate)
3. Change `@Builder` to `@SuperBuilder`
4. Update imports to include BaseEntity
5. Ensure all entity-specific fields and relationships remain intact

**Files to modify:**
- `src/main/java/guru/springframework/juniemvc/entities/Beer.java`
- `src/main/java/guru/springframework/juniemvc/entities/Customer.java`
- `src/main/java/guru/springframework/juniemvc/entities/BeerOrder.java`
- `src/main/java/guru/springframework/juniemvc/entities/BeerOrderLine.java`

## 3. Update DTOs and Models

### 3.1 DTO Field Consistency
**Note**: The requirement mentions `updatedDate` but current implementation uses `updateDate`. Need to decide on consistent naming.

**Files to potentially update:**
- `src/main/java/guru/springframework/juniemvc/models/BeerDto.java`
- `src/main/java/guru/springframework/juniemvc/models/CustomerDto.java`
- `src/main/java/guru/springframework/juniemvc/models/BeerOrderDto.java`
- `src/main/java/guru/springframework/juniemvc/models/BeerOrderLineDto.java`

**Action**: If renaming `updateDate` to `updatedDate`, update all DTOs accordingly.

## 4. Update Mappers

### 4.1 Mapper Updates
All MapStruct mappers need to be reviewed and potentially updated to handle the new inheritance structure.

**Files to review:**
- `src/main/java/guru/springframework/juniemvc/mappers/BeerMapper.java`
- `src/main/java/guru/springframework/juniemvc/mappers/CustomerMapper.java`
- `src/main/java/guru/springframework/juniemvc/mappers/BeerOrderMapper.java`
- `src/main/java/guru/springframework/juniemvc/mappers/BeerOrderLineMapper.java`

**Expected changes:**
- Mappers should continue to work without changes due to inheritance
- Verify mapping of timestamp fields (especially if renaming updateDate to updatedDate)

## 5. Update Flyway Migrations

### 5.1 Database Schema Consistency
**Current migrations:**
- `V1__Create_initial_schema.sql`
- `V2__Add_customer_table.sql`

**Action required:**
- Review existing migrations to ensure column names are consistent
- If renaming `update_date` to `updated_date`, create a new migration `V3__Rename_update_date_columns.sql`
- Ensure all tables have consistent column naming

### 5.2 Migration Strategy
If field renaming is required:
1. Create new migration to rename columns across all tables
2. Ensure backward compatibility during deployment
3. Update any existing data

## 6. Update Repository Layer

### 6.1 Repository Interface Updates
**Files to review:**
- `src/main/java/guru/springframework/juniemvc/repositories/BeerRepository.java`
- `src/main/java/guru/springframework/juniemvc/repositories/CustomerRepository.java`
- `src/main/java/guru/springframework/juniemvc/repositories/BeerOrderRepository.java`
- `src/main/java/guru/springframework/juniemvc/repositories/BeerOrderLineRepository.java`

**Expected impact:**
- Repositories should continue to work without changes
- Verify any custom queries that reference timestamp fields

## 7. Update Service Layer

### 7.1 Service Implementation Updates
**Files to review:**
- `src/main/java/guru/springframework/juniemvc/services/BeerServiceImpl.java`
- `src/main/java/guru/springframework/juniemvc/services/CustomerServiceImpl.java`
- `src/main/java/guru/springframework/juniemvc/services/BeerOrderServiceImpl.java`

**Expected impact:**
- Services should continue to work without changes
- Verify any code that directly accesses timestamp fields
- Update builder patterns to use `@SuperBuilder`

## 8. Update Tests

### 8.1 Unit Tests
**Files to update:**
- `src/test/java/guru/springframework/juniemvc/mappers/BeerMapperTest.java`
- `src/test/java/guru/springframework/juniemvc/mappers/CustomerMapperTest.java`
- `src/test/java/guru/springframework/juniemvc/mappers/BeerOrderMapperTest.java`
- `src/test/java/guru/springframework/juniemvc/mappers/BeerOrderLineMapperTest.java`
- `src/test/java/guru/springframework/juniemvc/services/BeerServiceImplTest.java`
- `src/test/java/guru/springframework/juniemvc/services/CustomerServiceImplTest.java`
- `src/test/java/guru/springframework/juniemvc/services/BeerOrderServiceImplTest.java`

### 8.2 Repository Tests
**Files to update:**
- `src/test/java/guru/springframework/juniemvc/repositories/BeerRepositoryTest.java`
- `src/test/java/guru/springframework/juniemvc/repositories/CustomerRepositoryTest.java`
- `src/test/java/guru/springframework/juniemvc/repositories/BeerOrderRepositoryTest.java`
- `src/test/java/guru/springframework/juniemvc/repositories/BeerOrderLineRepositoryTest.java`

### 8.3 Controller Tests
**Files to update:**
- `src/test/java/guru/springframework/juniemvc/controllers/BeerControllerTest.java`
- `src/test/java/guru/springframework/juniemvc/controllers/CustomerControllerTest.java`
- `src/test/java/guru/springframework/juniemvc/controllers/BeerOrderControllerTest.java`

### 8.4 Integration Tests
**Files to update:**
- `src/test/java/guru/springframework/juniemvc/integration/CustomerIntegrationTest.java`
- `src/test/java/guru/springframework/juniemvc/integration/BeerOrderIntegrationTest.java`

### 8.5 Test Updates Required
1. Update entity creation in tests to use `@SuperBuilder`
2. Verify timestamp field assertions (especially if renaming fields)
3. Ensure all tests pass after refactoring
4. Add specific tests for BaseEntity functionality

## 9. Validation and Testing

### 9.1 Comprehensive Testing Strategy
1. **Unit Tests**: Ensure all existing unit tests pass
2. **Integration Tests**: Verify database operations work correctly
3. **Builder Pattern Tests**: Test `@SuperBuilder` functionality
4. **Inheritance Tests**: Verify entity inheritance works properly
5. **Mapping Tests**: Ensure DTOs map correctly with new structure

### 9.2 Regression Testing
1. Run full test suite to ensure no regressions
2. Test entity creation, update, and retrieval operations
3. Verify timestamp fields are populated correctly
4. Test all CRUD operations through REST endpoints

## 10. Implementation Order

### 10.1 Recommended Implementation Sequence
1. **Create BaseEntity class** - Foundation for all changes
2. **Update entities** - Refactor to extend BaseEntity
3. **Update DTOs** - Ensure consistency (if field renaming required)
4. **Update flyway migrations** - Database schema changes
5. **Update and run tests** - Verify functionality
6. **Update mappers** - Handle any mapping issues
7. **Final testing** - Comprehensive regression testing

## 11. Risk Mitigation

### 11.1 Potential Issues and Solutions
1. **Builder Pattern Compatibility**: `@SuperBuilder` may require updates to test data creation
2. **Field Naming Consistency**: Decide on `updateDate` vs `updatedDate` early
3. **Database Migration**: Ensure smooth column renaming if required
4. **Test Failures**: Update test assertions for new field names
5. **Mapping Issues**: Verify MapStruct handles inheritance correctly

### 11.2 Rollback Strategy
1. Keep backup of original entity files
2. Use version control to track changes
3. Implement changes incrementally
4. Test each step before proceeding

## 12. Success Criteria

### 12.1 Completion Checklist
- [ ] BaseEntity class created with all required fields and annotations
- [ ] All entities successfully extend BaseEntity
- [ ] All entities use `@SuperBuilder` annotation
- [ ] Common fields removed from individual entities
- [ ] DTOs updated for field consistency (if required)
- [ ] Flyway migrations updated (if field renaming required)
- [ ] All tests updated and passing
- [ ] No regression in functionality
- [ ] Code follows Spring Boot best practices
- [ ] Documentation updated

### 12.2 Quality Assurance
1. All tests pass (unit, integration, controller)
2. Application starts successfully
3. All CRUD operations work correctly
4. Timestamp fields populate automatically
5. Entity relationships remain intact
6. No performance degradation

## Notes

### Field Naming Decision
**Important**: The requirements mention `updatedDate` but current implementation uses `updateDate`. This plan assumes we'll standardize on `updatedDate` to match the requirements. If keeping `updateDate`, adjust DTOs and migrations accordingly.

### Spring Boot Best Practices Applied
1. **Constructor Injection**: Maintained in services
2. **Package-private visibility**: Maintained where appropriate
3. **Transaction boundaries**: Preserved in service layer
4. **Proper exception handling**: Maintained
5. **Validation**: Preserved in DTOs
6. **Database migrations**: Proper versioning with Flyway