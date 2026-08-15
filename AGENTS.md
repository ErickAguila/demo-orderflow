# Repository Guidelines

## Project Structure & Module Organization

This Java 21 Spring Boot API is a single Maven module. Application code lives under `src/main/java/com/deverick/orderflow`, organized into `controller`, `service`, `repository`, `entity`, `dto`, `mapper`, and `shared/exception`. Preserve boundaries: controllers handle HTTP concerns, services own business rules, and repositories provide persistence.

Configuration and database assets live in `src/main/resources`. Add schema changes as ordered Flyway migrations in `db/migration` (for example, `V4__add_order_index.sql`); never edit an applied migration. Tests mirror production packages under `src/test/java`. Maven output in `target/` is generated and must not be committed.

## Build, Test, and Development Commands

- `docker compose up -d`: starts the PostgreSQL 17 development database on port 5432.
- `./mvnw spring-boot:run`: runs the API locally on port 8080 and applies Flyway migrations.
- `./mvnw test`: runs the complete JUnit test suite.
- `./mvnw -Dtest=OrderServiceTest test`: runs one test class during focused development.
- `./mvnw clean verify`: performs a clean compile, test, and package verification.

Use the checked-in Maven wrapper.

## Coding Style & Naming Conventions

Use four-space indentation, Java standard brace placement, and explicit imports. Types use `PascalCase`; methods and fields use `camelCase`; constants use `UPPER_SNAKE_CASE`. Follow suffixes such as `ProductController`, `InventoryService`, `OrderRepository`, and `CreateOrderRequest`. Prefer immutable DTO records and constructor injection. Lombok supports entities and builders. No formatter or linter is configured; match nearby code.

## Testing Guidelines

Tests use JUnit 5, Mockito, and Spring Boot Test. Name classes `*Test` and behavior-focused methods such as `shouldCreateProductSuccessfully`. Keep unit tests isolated with mocks and Arrange-Act-Assert structure; reserve `@SpringBootTest` for integration or context checks. Add tests for successful paths, validation, missing resources, state transitions, and concurrency-sensitive updates. No coverage threshold is enforced, but changed business behavior should be covered.

## Commit & Pull Request Guidelines

Recent history follows Conventional Commit-style subjects: `feat(products): add product module`, `refactor(order): cancel order`, and `test(products): create crud test`. Use an imperative, concise subject with a relevant scope and correct spelling.

Pull requests should explain the behavior change, list verification commands, and link related issues. Call out API or migration changes explicitly and include example requests/responses when endpoints change. Keep PRs focused and ensure `./mvnw clean verify` passes before review.

## Configuration & Security

Local defaults are in `application.yaml` and `compose.yaml`. Do not commit production credentials; use environment-specific configuration. Review migrations and actuator exposure before deployment.
