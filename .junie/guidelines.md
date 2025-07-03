# Spring Boot Guidelines

## 1. Prefer Constructor Injection over Field/Setter Injection
* Declare all the mandatory dependencies as `final` fields and inject them through the constructor.
* Spring will auto-detect if there is only one constructor, no need to add `@Autowired` on the constructor.
* Avoid field/setter injection in production code.

**Explanation:**

* Making all the required dependencies as `final` fields and injecting them through constructor make sure that the object is always in a properly initialized state using the plain Java language feature itself. No need to rely on any framework-specific initialization mechanism.
* You can write unit tests without relying on reflection-based initialization or mocking.
* The constructor-based injection clearly communicates what are the dependencies of a class without having to look into the source code.
* Spring Boot provides extension points as builders such as `RestClient.Builder`, `ChatClient.Builder`, etc. Using constructor-injection, we can do the customization and initialize the actual dependency.

```java
@Service
public class OrderService {
   private final OrderRepository orderRepository;
   private final RestClient restClient;

   public OrderService(OrderRepository orderRepository, 
                       RestClient.Builder builder) {
       this.orderRepository = orderRepository;
       this.restClient = builder
               .baseUrl("http://catalog-service.com")
               .requestInterceptor(new ClientCredentialTokenInterceptor())
               .build();
   }

   //... methods
}
```

## 2. Prefer package-private over public for Spring components
* Declare Controllers, their request-handling methods, `@Configuration` classes and `@Bean` methods with default (package-private) visibility whenever possible. There's no obligation to make everything `public`.

**Explanation:**

* Keeping classes and methods package-private reinforces encapsulation and abstraction by hiding implementation details from the rest of your application.
* Spring Boot's classpath scanning will still detect and invoke package-private components (for example, invoking your `@Bean` methods or controller handlers), so you can safely restrict visibility to only what clients truly need. This approach confines your internal APIs to a single package while still allowing the framework to wire up beans and handle HTTP requests.

## 3. Organize Configuration with Typed Properties
* Group application-specific configuration properties with a common prefix in `application.properties` or `.yml`.
* Bind them to `@ConfigurationProperties` classes with validation annotations so that the application will fail fast if the configuration is invalid.
* Prefer environment variables instead of profiles for passing different configuration properties for different environments.

**Explanation:**

* By grouping and binding configuration in a single `@ConfigurationProperties` bean, you centralize both the property names and their validation rules. 
  In contrast, using `@Value("${…}")` across many components forces you to update each injection point whenever a key or validation requirement changes.
* Overusing profiles to customize the application configuration may lead to unexpected issues due to the order of profiles specified. 
  As you can enable multiple profiles with different combinations, making sense of the effective application configuration becomes tricky.

## 4. Define Clear Transaction Boundaries
* Define each Service-layer method as a transactional unit.
* Annotate query-only methods with `@Transactional(readOnly = true)`.
* Annotate data-modifying methods with `@Transactional`.
* Limit the code inside each transaction to the smallest necessary scope.

**Explanation:**

* **Single Unit of Work:** Group all database operations for a given use case into one atomic unit, which in Spring Boot is typically a `@Service` annotated class method. This ensures that either all operations succeed or none do.
* **Connection Reuse:** A `@Transactional` method runs on a single database connection for its entire scope, avoiding the overhead of acquiring and returning connections from the connection pool for each operation.
* **Read-only Optimizations:** Marking methods as `readOnly = true` disables unnecessary dirty-checking and flushes, improving performance for pure reads.
* **Reduced Contention:** Keeping transactions as brief as possible minimizes lock duration, lowering the chance of contention in high-traffic applications.

## 5. Disable Open Session in View Pattern
* While using Spring Data JPA, disable the Open Session in View filter by setting ` spring.jpa.open-in-view=false` in `application.properties/yml.`

**Explanation:**

* Open Session In View (OSIV) filter transparently enables loading the lazy associations while rendering the view or serializing JPA entities. This may lead to the N + 1 Select problem.
* Disabling OSIV forces you to fetch exactly the associations you need via fetch joins, entity graphs, or explicit queries, and hence you can avoid unexpected N + 1 selects and `LazyInitializationExceptions`.

## 6. Separate Web Layer from Persistence Layer
* Don't expose entities directly as responses in controllers.
* Define explicit request and response record (DTO) classes instead.
* Apply Jakarta Validation annotations on your request records to enforce input rules.

**Explanation:**

* Returning or binding directly to entities couples your public API to your database schema, making future changes riskier.
* DTOs let you clearly declare exactly which fields clients can send or receive, improving clarity and security.
* With dedicated DTOs per use case, you can annotate fields for validation without relying on complex validation groups.
* Use Java bean mapper libraries to simplify DTO conversions. Prefer MapStruct library that can generate bean mapper implementation at compile time so that there won't be runtime reflection overhead.

## 7. Follow REST API Design Principles
* **Versioned, resource-oriented URLs:** Structure your endpoints as `/api/v{version}/resources` (e.g. `/api/v1/orders`).
* **Consistent patterns for collections and sub-resources:** Keep URL conventions uniform (for example, `/posts` for posts collection and `/posts/{slug}/comments` for comments of a specific post).
* **Explicit HTTP status codes via ResponseEntity:** Use `ResponseEntity<T>` to return the correct status (e.g. 200 OK, 201 Created, 404 Not Found) along with the response body.
* Use pagination for collection resources that may contain an unbounded number of items.
* The JSON payload must use a JSON object as a top-level data structure to allow for future extension.
* Use snake_case or camelCase for JSON property names consistently.

**Explanation:**

* **Predictability and discoverability:** Adhering to well-known REST conventions makes your API intuitive. Clients can guess URLs and behaviors without extensive documentation.
* **Reliable client integrations:** Standardized URL structures, status codes, and headers enable consumers to build against your API with confidence, knowing exactly what each response will look like.
* For more comprehensive REST API Guidelines, please refer [Zalando RESTful API and Event Guidelines](https://opensource.zalando.com/restful-api-guidelines/).

## 8. Use Command Objects for Business Operations
* Create purpose-built command records (e.g., `CreateOrderCommand`) to wrap input data.
* Accept these commands in your service methods to drive creation or update workflows.

**Explanation:**

* Using the use-case specific Command and Query objects clearly communicates what input data is expected from the caller. 
  Otherwise, the caller had to guess whether they should create and pass the unique key or created_date, or they will be generated by the server/database.

## 9. Centralize Exception Handling
* Define a global handler class annotated with `@ControllerAdvice` (or `@RestControllerAdvice` for REST APIs) using `@ExceptionHandler` methods to handle specific exceptions.
* Return consistent error responses. Consider using the ProblemDetails response format ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)).

**Explanation:**

* We should always handle all possible exceptions and return a standard error response instead of throwing exceptions.
* It is better to centralize the exception handling in a `GlobalExceptionHandler` using `(Rest)ControllerAdvice` instead of duplicating the try/catch exception handling logic across the controllers.

## 10. Actuator
* Expose only essential actuator endpoints (such as `/health`, `/info`, `/metrics`) without requiring authentication. All the other actuator endpoints must be secured.

**Explanation:**

* Endpoints like `/actuator/health` and `/actuator/metrics` are critical for external health checks and metric collection (e.g., by Prometheus). Allowing these to be accessed anonymously ensures monitoring tools can function without extra credentials. All the remaining endpoints should be secured.
* In non-production environments (DEV, QA), you can expose additional actuator endpoints such as `/actuator/beans`, `/actuator/loggers` for debugging purpose.

## 11. Internationalization with ResourceBundles
* Externalize all user-facing text such as labels, prompts, and messages into ResourceBundles rather than embedding them in code.

**Explanation:**

* Hardcoded strings make it difficult to support multiple languages. By placing your labels, error messages, and other text in locale-specific ResourceBundle files, you can maintain separate translations for each language.
* At runtime, Spring can load the appropriate bundle based on the user's locale or a preference setting, making it simple to add new languages and switch between them dynamically.

## 12. Use Testcontainers for integration tests
* Spin up real services (databases, message brokers, etc.) in your integration tests to mirror production environments.

**Explanation:**

* Most of the modern applications use a wide range of technologies such as SQL/NoSQL databases, key-value stores, message brokers, etc. Instead of using in-memory variants or mocks, Testcontainers can spin up those dependencies as Docker containers and allow you to test using the same type of dependencies that you will use in the production. This reduces environment inconsistencies and increases confidence in your integration tests.
* Always use docker images with a specific version of the dependency that you are using in production instead of using the `latest` tag.

## 13. Use random port for integration tests
* When writing integration tests, start the application on a random available port to avoid port conflicts by annotating the test class with:

    ```java
    @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
    ```

**Explanation:**

* **Avoid conflicts in CI/CD:** In your CI/CD environment, there can be multiple builds running in parallel on the same server/agent. In such cases, it is better to run the integration tests using a random available port rather than a fixed port to avoid port conflicts.

## 14. Logging
* **Use a proper logging framework.**  
  Never use `System.out.println()` for application logging. Rely on SLF4J (or a compatible abstraction) and your chosen backend (Logback, Log4j2, etc.).

* **Protect sensitive data.**  
  Ensure that no credentials, personal information, or other confidential details ever appear in log output.

* **Guard expensive log calls.**  
  When building verbose messages at `DEBUG` or `TRACE` level, especially those involving method calls or complex string concatenations, wrap them in a level check or use suppliers:

```java
if (logger.isDebugEnabled()) {
    logger.debug("Detailed state: {}", computeExpensiveDetails());
}

// using Supplier/Lambda expression
logger.atDebug()
	.setMessage("Detailed state: {}")
	.addArgument(() -> computeExpensiveDetails())
    .log();
```

**Explanation:**

* **Flexible verbosity control:** A logging framework lets you adjust what gets logged and where with the support for tuning log levels per environment (development, testing, production).

* **Rich contextual metadata:** Beyond the message itself, you can capture class/method names, thread IDs, process IDs, and any custom context via MDC, aiding diagnosis.

* **Multiple outputs and formats:** Direct logs to consoles, rolling files, databases, or remote systems, and choose formats like JSON for seamless ingestion into ELK, Loki, or other log-analysis tools.

* **Better tooling and analysis:** Structured logs and controlled log levels make it easier to filter noise, automate alerts, and visualize application behavior in real time.

## 15. Database Migrations with Flyway
* Use Flyway for versioned database schema migrations in Spring Boot applications.
* Follow the naming convention: `V{version}__{description}.sql` (e.g., `V1__Create_user_table.sql`, `V2__Add_email_column_to_user.sql`).
* Place migration files in `src/main/resources/db/migration/` directory.
* Use sequential version numbers starting from V1, avoiding gaps in version sequences.
* Write idempotent migrations when possible and always test migrations on a copy of production data.
* Use H2 compliant SQL syntax for database migrations.
* When altering tables to add a property with a foreign key constraint, add the new colum first and then add the foreign key constraint in a second SQL statement.

**Explanation:**

* **Versioned schema evolution:** Flyway automatically tracks which migrations have been applied to your database, ensuring consistent schema evolution across different environments (development, testing, production).
* **Team collaboration:** With versioned migration files in source control, team members can easily sync database schema changes, reducing conflicts and manual coordination.
* **Deployment reliability:** Automated migrations during application startup eliminate manual database update steps, reducing deployment errors and ensuring consistency.
* **Rollback safety:** While Flyway doesn't automatically rollback failed migrations, following proper naming conventions and testing practices helps identify and resolve migration issues quickly.

## 16. OpenAPI Documentation Structure and Organization
* Organize OpenAPI specifications using file references with a clear directory structure.
* Follow consistent file naming conventions for paths and components.
* Use the `openapi/` directory structure with separate folders for `paths/` and `components/`.
* Test the OpenAPI specification regularly using `npm test` to ensure validity.

**File Structure:**
```
openapi/
├── openapi/
│   ├── openapi.yaml          # Main OpenAPI specification file
│   ├── paths/                # Path operation definitions
│   │   ├── README.md         # Path organization guidelines
│   │   ├── echo.yaml         # /echo endpoint
│   │   ├── user.yaml         # /user endpoint
│   │   └── users_{username}.yaml  # /users/{username} endpoint
│   └── components/           # Reusable components
│       ├── README.md         # Component organization guidelines
│       ├── schemas/          # Schema definitions
│       │   ├── User.yaml
│       │   ├── Email.yaml
│       │   └── Problem.yaml
│       ├── headers/          # Header definitions
│       │   └── ExpiresAfter.yaml
│       └── responses/        # Response definitions
│           └── Problem.yaml
└── package.json              # npm scripts for testing and building
```

**Path File Naming Conventions:**
* Use the "each path in a separate file" approach for better organization
* Replace path separators (`/`) with underscores (`_`) in filenames
* Keep path parameters in curly braces `{}` in filenames
* Examples:
  - `/users/{username}` → `users_{username}.yaml`
  - `/user` → `user.yaml`
  - `/echo` → `echo.yaml`

**Component File Naming Conventions:**
* Component filenames represent the component name directly
* Use PascalCase for component names (e.g., `User.yaml`, `Email.yaml`)
* Organize components by type in subdirectories:
  - `schemas/` - Schema Objects
  - `responses/` - Response Objects  
  - `parameters/` - Parameter Objects
  - `headers/` - Header Objects
  - `requestBodies/` - Request Body Objects
  - `securitySchemes/` - Security Scheme Objects

**File References:**
* Use `$ref` to reference external files from the main specification
* Path references: `$ref: 'paths/users_{username}.yaml'`
* Component references: `$ref: 'components/schemas/User.yaml'`
* Keep individual component files focused - contain only the component definition without wrapper structure

**Testing and Validation:**
* Run `npm test` to validate the OpenAPI specification using Redocly CLI
* Use `npm run build` to bundle the specification into a single file
* Use `npm start` to preview the documentation locally
* Always validate the specification before committing changes

**Explanation:**

* **Modular Organization:** Breaking the OpenAPI specification into separate files makes it easier to maintain, review, and collaborate on API documentation. Each path and component can be edited independently.
* **Consistent Naming:** Following established naming conventions ensures predictability and makes it easier for team members to locate and reference specific API definitions.
* **Automated Validation:** Regular testing with `npm test` catches specification errors early, ensuring the API documentation remains valid and can be used reliably by code generation tools and API consumers.
* **Version Control Friendly:** Separate files result in cleaner diffs and reduce merge conflicts when multiple team members are working on different parts of the API specification.

## 17. Use Project Lombok
* Use Lombok to reduce boilerplate code.
* Enable annotation processing for your IDE to generate boilerplate code for you.
* When adding builder to a class, if the class extends a parent class, add `@SuperBuilder` annotation instead of `@Builder` annotation.

## 18. Use Mapstruct for Type Conversions
* Use Mapstruct to convert between entity objects and DTOs.
* Use `@Mapper` to configure the mapping between the two classes.
* Use `@Mapping` to configure the mapping between the two fields.
* After modifying a Mapper, recompile the project to generate the new Mapper implementation.
* Use Mappers to update existing entities.

## 19. Service Operations
* When updating existing entities, use Mappers to update existing entities. The entity should be fetched from the database
  and then updated using the mapper prior to saving the entity back to the database.

## 20. Task lists
* Task lists must be enumerated and have a placeholder [] for marking as done [x] upon task completion.
* **Task List Structure:**
```
# Heading description

## 1. Section 1

### 1.1 Sub-section
- [] 1.1.1 Task 1
- [] 1.1.2 Task 2
  - [] 1.1.2.1 Item 1
  - [] 1.1.2.2 Item 2
- [] 1.1.3 Task 3
- [] 1.1.4 Task 4

### 1.2 Sub-section
- [] 1.2.1 Task 1
- [] 1.2.2 Task 2

## 2. Section 2

### 2.1 Sub-section
- [] 2.1.1 Task 1
- [] 2.1.2 Task 2
  - [] 2.1.2.1 Item 1
  - [] 2.1.2.2 Item 2
- [] 2.1.3 Task 3
- [] 2.1.4 Task 4

```
