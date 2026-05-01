# Real Login System with Spring Boot 4.0.5 + JWT

This project is a complete Spring Boot login/register API using:

- Spring Boot `4.0.5`
- Java `17`
- Spring Security
- JWT access tokens
- PostgreSQL
- BCrypt password hashing
- Lombok
- `ResponseEntity` controllers
- `@RestControllerAdvice` exception handling
- Request logging with `Correlation ID` and `User Flow ID`
- DTO names ending with `DTO`
- DTOs and mappers under the service package

## Package style

```text
com.example.reallogin
├── auth
│   ├── controller
│   ├── exception
│   └── service
│       ├── dto
│       └── mapper
├── user
│   ├── controller
│   ├── exception
│   ├── model
│   ├── repository
│   └── service
│       ├── dto
│       └── mapper
├── security
└── common
    ├── error
    ├── exception
    ├── logging
    └── service
        └── dto
```

## Run PostgreSQL

```bash
docker compose up -d
```

## Run the app

```bash
mvn spring-boot:run
```

## User Flow ID

The backend expects the frontend to send this header with every request:

```http
X-User-Flow-Id: <uuid-created-by-frontend>
```

This is different from `traceId` and `spanId`. It represents the full browser/app journey from the moment the user opens the app until they leave.

The backend also supports:

```http
X-Correlation-Id: <request-correlation-id>
```

If either header is missing, the backend generates a fallback UUID.

## Frontend example

```javascript
const USER_FLOW_ID_KEY = "userFlowId";

function getUserFlowId() {
  let userFlowId = sessionStorage.getItem(USER_FLOW_ID_KEY);

  if (!userFlowId) {
    userFlowId = crypto.randomUUID();
    sessionStorage.setItem(USER_FLOW_ID_KEY, userFlowId);
  }

  return userFlowId;
}

axios.interceptors.request.use((config) => {
  config.headers["X-User-Flow-Id"] = getUserFlowId();
  return config;
});
```

## Logging style

Logs use this style:

```java
log.info("Login successful, User ID [{}], Email [{}]", userId, email);
```

Not this:

```java
log.info("Login successful [userId:{}] [email:{}]", userId, email);
```

## Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -H "X-User-Flow-Id: flow-123" \
  -d '{
    "fullName": "Ahmed Mohamed",
    "email": "ahmed@example.com",
    "password": "Password123"
  }'
```

## Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -H "X-User-Flow-Id: flow-123" \
  -d '{
    "email": "ahmed@example.com",
    "password": "Password123"
  }'
```

## Current user

```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "X-User-Flow-Id: flow-123"
```

## Admin endpoint

```bash
curl http://localhost:8080/api/admin/hello \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "X-User-Flow-Id: flow-123"
```

A normal registered user will receive `403 Forbidden` from this endpoint because the admin endpoint requires `ROLE_ADMIN`.

## Production notes

For a real production system, add:

- Refresh tokens
- Logout/token revocation strategy
- Email verification
- Forgot password flow
- Login rate limiting
- Account locking
- Audit logs
- Proper secret management
- Flyway/Liquibase migrations instead of `ddl-auto: update`
- HTTPS only
