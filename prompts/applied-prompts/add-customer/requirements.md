### Change requirements
Add a new entity to the project called Customer.

The Customer entity has the following properties:
* id
* name - not null
* email
* phone number
* address line 1 - not null
* address line 2
* city - not null
* state - not null
* postal code - not null
* createdDate
* updatedDate

The Customer has OneToMany relationship with BeerOrder.
Add flyway migration script for the new Customer JPA Entity.
Add Java DTO's, Mappers, Spring Data Repositories, service interface and implementation to support a Spring MVC Resful CRUD controller.
Add Tests for all components. Update the OpenAPI documentation for the new controller operations.
Verify all tests are passing.