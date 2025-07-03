### Change requirements
Add a BaseEntity class and refactor.

Inspect the entities package.
Add a new entity to the project called BaseEntity.
The BaseEntity has the following properties: 
* id
* version
* createdDate
* updatedDate

Refactor the existing entities to extend from BaseEntity. Existing entities must have @SuperBuilder Lombok annotation.
Refactor the existing flyway migration scripts, DTOs, mappers, repositories, and services as required.
Refactor tests and verify that all tests pass.