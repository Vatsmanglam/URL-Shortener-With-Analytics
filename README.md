# URL Shortener with Analytics

Java 21, Spring Boot, PostgreSQL, Redis, Flyway, Maven, OpenAPI and Docker.

## API
- POST /shorten with JSON {"url":"https://example.com"}
- GET /{shortCode} returns HTTP 302
- GET /analytics/{shortCode} returns total clicks and the latest 100 click records
- GET /actuator/health
- Swagger UI: /swagger-ui/index.html

## Configuration
Set JDBC_DATABASE_URL (a PostgreSQL JDBC URL), DB_USERNAME, DB_PASSWORD, REDIS_URL (redis:// or rediss:// URI), and optionally PORT. Never commit credentials. Use a fresh PostgreSQL database. Flyway creates the schema.

## Build
Run mvn verify with Java 21 and Maven. Run mvn spring-boot:run with PostgreSQL and Redis configured. Alternatively build the Docker image with docker build -t url-shortener . and run with environment variables supplied securely.

Redis caches URL lookups for one hour. PostgreSQL persists URLs and click events. Rate limiting uses Redis with a fixed 15-minute window and a limit of 10 creation requests per remote address. Device/browser classification is heuristic. Configure trusted proxy handling before relying on per-client rate limits behind a reverse proxy.

## Status
Java migration in development. CI builds and unit tests are configured; cloud deployment and integration verification are pending. The previous Node.js implementation is preserved on backup-nodejs.
