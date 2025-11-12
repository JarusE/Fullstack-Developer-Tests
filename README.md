### Fullstack Developer Tests — Demo Application

This repository contains a compact, production‑style fullstack application that demonstrates a Kotlin + Spring Boot backend, a server‑rendered HTML UI with Thymeleaf, Flyway database migrations, and a PostgreSQL data layer. It also showcases an AI‑assisted feature: a live product search with real‑time table updates.


### Tech Stack

- Spring Boot 3.5
- Kotlin
- JdbcClient (Spring’s fluent JDBC API)
- PostgreSQL
- Flyway
- HTML
- Thymeleaf
- Web Awesome
- Gradle Kotlin DSL


### Features

- Scheduled job: fetches and stores products from https://famme.no/products.json (limited to 50 items)
- “Load Products” button: fetches DB data and renders via HTML
- Add Product form: creates a new product and updates the table dynamically
- Edit and Delete actions with a native <dialog> confirmation
- Search page with live filtering by title and instant table row updates
- Extra feature: optional variant listing on the Edit page (variants are tied to products and can be shown there)


### Database

Database schema is managed by Flyway migrations located under src/main/resources/db/migration. The primary tables are:

- products: product metadata (id, external_id, title, handle, vendor, created_at)
- variants: per‑product variants (id, product_id, external_id, title, price, sku)

Relationships: variants.product_id → products.id (FK with cascade delete). For search performance, a GIN index on products.title using to_tsvector('simple', title) is applied. The project models variants with a relational FK (not JSONB) to keep data normalized and editable.


### Setup & Run

1) Clone the repository

```bash
git clone https://github.com/JarusE/Fullstack-Developer-Tests.git
cd Fullstack-Developer-Tests
```

2) Configure PostgreSQL

Provide connection details via src/main/resources/application.properties (or environment variables). Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/test
spring.datasource.username=postgres
spring.datasource.password=postgres

# Flyway is auto-run on app start
spring.flyway.enabled=true
```

3) Run Flyway migrations

Migrations run automatically on application startup. If your environment manages Flyway separately, ensure V1__init.sql is applied before first use.

4) Start the Spring Boot application

Using Gradle:

```bash
./gradlew bootRun
```

Or run the main class TestApplication from your IDE (IntelliJ IDEA Ultimate is recommended for the best Spring/Thymeleaf experience).

5) Open the app

Navigate to:

```
http://localhost:8080
```


### AI Collaboration

Parts of this project were created with the help of an AI assistant (Junie). In particular, SearchController.kt and templates/search.html originated from AI‑generated drafts.


### Notes & References

- Spring Boot: https://spring.io/projects/spring-boot
- Spring JdbcClient: https://docs.spring.io/spring-framework/reference/data-access/jdbc/jdbc-client.html
- Flyway: https://flywaydb.org/
- Thymeleaf: https://www.thymeleaf.org/
- Web Awesome: https://webawesome.com/
- PostgreSQL: https://www.postgresql.org/
