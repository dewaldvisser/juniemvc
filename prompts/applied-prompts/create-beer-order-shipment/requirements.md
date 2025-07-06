### Change requirements
Add a new entity to the project called BeerOrderShipment.

The BeerOrderShipment entity has the following properties:
* id
* shipmentDate
* carrier
* trackingNumber
* createdDate
* updatedDate

The BeerOrder has OneToMany relationship with BeerOrderShipment.
Add flyway migration script for the new BeerOrderShipment JPA Entity.
Add Java DTO's, Mappers, Spring Data Repositories, service interface and implementation to support a Spring MVC Resful CRUD controller.
Add Tests for all components. Update the OpenAPI documentation for the new controller operations.
Verify all tests are passing.