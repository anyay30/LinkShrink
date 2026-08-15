# URL Shortener Service

A scalable URL shortener built with **Java, Spring Boot, and MySQL**, exposing REST APIs for
shortening, redirection, metadata retrieval, and click analytics — with hashing-based short code
generation, MVC architecture, and centralized exception handling.

## Features

- **9 REST endpoints** covering shortening, redirection, metadata, updates, deletion, listing, and analytics
- **O(1) average-time lookups** via a unique DB index on `short_code`, backing both redirection and metadata reads
- **Collision-resistant hashing**: SHA-256 + Base62 encoding generates compact 6–8 character codes, with automatic retry/escalation on collision
- **Custom aliases** and **link expiration** support
- **MVC + layered architecture**: Controller → Service (interface + impl) → Repository → Entity
- **Global exception handling** via `@RestControllerAdvice` with a consistent error envelope
- **Bean validation** on all inputs (URL format, alias format, future-dated expiry)
- **Click analytics**: per-link counts, top-performing links, aggregate summary
- **Scheduled housekeeping**: expired links auto-deactivated every 15 minutes
- **Swagger/OpenAPI docs** at `/swagger-ui.html`
- **Dockerized** with a MySQL service via `docker-compose`

## Architecture

```
Controller Layer   → UrlShortenerController, RedirectController, UrlMetadataController, AnalyticsController
Service Layer      → UrlShortenerService, HashGeneratorService, AnalyticsService, UrlValidationService
                      (+ Impl classes for each)
Repository Layer   → UrlMappingRepository (Spring Data JPA)
Entity Layer       → UrlMapping (unique-indexed on shortCode)
Cross-cutting      → GlobalExceptionHandler, custom exceptions, DTOs, scheduled cleanup
```

11 service/controller classes total, following single-responsibility separation between HTTP handling,
business logic, hashing, validation, and analytics.

## Short Code Generation Strategy

1. Concatenate the original URL with a nonce (nanotime + UUID + random long) so repeated shortening
   of the same URL yields different codes.
2. Hash the salted input with **SHA-256**.
3. **Base62-encode** a windowed slice of the digest into an alphanumeric string.
4. Start at **6 characters**; check uniqueness against the DB via an indexed `existsByShortCode` query.
5. On collision, retry with fresh entropy (up to 5 attempts), then escalate to 7, then 8 characters —
   keeping codes compact while remaining collision-resistant at scale.

## REST API Reference

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/urls/shorten` | Create a shortened URL (optional custom alias / expiry) |
| GET | `/{shortCode}` | Redirect (302) to the original URL; increments click count |
| GET | `/api/v1/urls/{shortCode}/metadata` | Retrieve full metadata for a short link |
| GET | `/api/v1/urls` | List all active short links (paginated) |
| PUT | `/api/v1/urls/{shortCode}` | Update destination URL, expiry, or active status |
| DELETE | `/api/v1/urls/{shortCode}` | Delete a short link |
| GET | `/api/v1/analytics/{shortCode}/clicks` | Get click count for a link |
| GET | `/api/v1/analytics/top?limit=10` | Top-performing links by clicks |
| GET | `/api/v1/analytics/summary` | Aggregate stats (total links, clicks, averages) |

### Example: Create a short URL

```bash
curl -X POST http://localhost:8080/api/v1/urls/shorten \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://www.example.com/some/very/long/path"}'
```

Response:
```json
{
  "shortCode": "aB3xY9",
  "shortUrl": "http://localhost:8080/aB3xY9",
  "originalUrl": "https://www.example.com/some/very/long/path",
  "createdAt": "2026-07-23T10:15:30",
  "expiresAt": null,
  "active": true
}
```

### Example: Custom alias + expiry

```bash
curl -X POST http://localhost:8080/api/v1/urls/shorten \
  -H "Content-Type: application/json" \
  -d '{"originalUrl": "https://example.com", "customAlias": "my-promo", "expiresAt": "2026-12-31T23:59:59"}'
```

## Running Locally

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0 (or use Docker Compose below)

### Option A: Docker Compose (recommended)
```bash
docker-compose up --build
```
App will be available at `http://localhost:8080`.

### Option B: Local MySQL
1. Create a database (or let `createDatabaseIfNotExist=true` handle it):
   ```sql
   CREATE DATABASE url_shortener_db;
   ```
2. Set environment variables (or edit `application.properties`):
   ```bash
   export DB_HOST=localhost
   export DB_USERNAME=root
   export DB_PASSWORD=yourpassword
   ```
3. Run:
   ```bash
   mvn spring-boot:run
   ```

### Running Tests
```bash
mvn test
```
Tests run against an in-memory H2 database in MySQL-compatibility mode, so no live MySQL instance is required for CI.

## API Docs

Once running, visit:
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI spec: `http://localhost:8080/api-docs`

## Project Structure

```
url-shortener/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
└── src/
    ├── main/java/com/urlshortener/
    │   ├── UrlShortenerApplication.java
    │   ├── config/            (AppConfig, OpenApiConfig)
    │   ├── controller/        (4 controllers)
    │   ├── service/           (4 interfaces + 3 impls)
    │   ├── repository/        (UrlMappingRepository)
    │   ├── entity/             (UrlMapping)
    │   ├── dto/                (Request/Response/Update/Metadata DTOs)
    │   └── exception/          (Custom exceptions + GlobalExceptionHandler)
    ├── main/resources/application.properties
    └── test/java/com/urlshortener/service/ (unit tests)
```
