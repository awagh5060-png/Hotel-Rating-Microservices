# Hotel rating microservices

Spring Boot 4 / Spring Cloud services where users rate hotels.

| Module | Port | Role | Database |
|---|---|---|---|
| ServiceRegistry | 8761 | Eureka | |
| configServer | 8086 | Shared configuration from Git | |
| Gateway | 8085 | Entry point, login, routing | |
| mivroservices | 8081 | Users | MySQL `mydb` |
| hotelService | 8082 | Hotels | PostgreSQL `mydb` |
| ratingService | 8083 | Ratings | PostgreSQL `rate_db` |

## Setup

1. Java 21, Maven, MySQL and PostgreSQL running, with the databases above created. Flyway creates the tables.
2. Copy `.env.example` to `.env` in this folder and fill it in. Real environment variables work too.
3. Start each module with `mvn spring-boot:run` from its folder, in the order of the table.

The services read `.env` from their own folder or from the one above it.

## Using the API

All requests go through the gateway on port 8085.

```bash
curl -X POST http://localhost:8085/auth/login -H "Content-Type: application/json" \
     -d '{"username":"admin","password":"<APP_ADMIN_PASSWORD>"}'
curl http://localhost:8085/user/1 -H "Authorization: Bearer <token>"
```

`admin` can read and write; `user` can only read. Tokens last one hour.

| Resource | Endpoints |
|---|---|
| `/user` | `GET ?page=&size=`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| `/hotel` | `GET ?page=&size=`, `GET /{id}`, `GET /batch?ids=1,2`, `POST`, `PUT /{id}`, `DELETE /{id}` |
| `/rating` | `GET ?page=&size=`, `GET /{id}`, `GET /user/{id}`, `GET /hotel/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}` |

Ratings are 1 to 10. Lists with `page` and `size` return `content`, `page`, `size`, `totalElements`, `totalPages`.
Creating returns `201` with a `Location` header. Errors always have this shape:

```json
{"timestamp":"...","success":false,"status":400,"error":"Bad Request",
 "message":"Validation failed","path":"/user","fieldErrors":{"user_email":"..."}}
```

`GET /user/{id}` is the only user call that includes ratings. It still answers when other services are down: a rating has `"hotel": null` if the hotel
cannot be loaded, and the user has `"ratingsAvailable": false` if ratings cannot be loaded.

## API docs and tracing

Swagger UI for each service: `http://localhost:8081/swagger-ui.html` (and 8082, 8083).

Every log line carries `[service] [traceId-spanId]`. The trace id is passed from the gateway through the
services, so searching the logs for it follows one request. No trace server is configured.

## Tests

`mvn test` in a module. The tests use an in-memory H2 database and need no running services.
The Config Server test clones the configuration repository, so it needs network access.

## Known limits

- The two login accounts are fixed; there is no user registration and no login rate limit.
- Eureka and the Config Server have no authentication. Keep them off public networks.
- Deleting a user or hotel does not delete its ratings.
