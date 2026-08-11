# Smart Home Device Management System - Backend


A RESTful backend for managing, monitoring, and automating smart home devices: device registration and status tracking, device groups, automation rules (conditions/actions), usage statistics, and JWT/OAuth2-based authentication with role-based access control.


The repository also contains an Angular frontend, but this README covers the **backend only** - the backend is the subject under test and evaluation for the diploma thesis. It is built with Java and Spring Boot and exposes a documented REST API (see [API Documentation](#api-documentation)).


---


## Academic Context

This backend is the practical implementation accompanying the following diploma thesis:

- **Title (BG):** „Изследване и проектиране на система за управление на устройства в интелигентен дом с фокус върху потребителското преживяване“
- **Title (EN):** *Research and Design of a Smart Home Device Management System with a Focus on User Experience*
- **Author:** Джансу Емин Дикмемехмед, фак. № 2201561009
- **Specialty:** Бизнес информационни технологии
- **University:** Пловдивски университет „Паисий Хилендарски“, Факултет по математика и информатика, Катедра „Компютърни технологии“

---

## Technology Stack

- Java 21
- Spring Boot 3.5.4
- Spring Data JPA / Hibernate
- Spring Security - JWT (access + refresh tokens) and Google OAuth2 login
- PostgreSQL (runtime), H2 + Testcontainers (tests)
- MapStruct, Lombok
- springdoc-openapi (Swagger UI)
- Maven
- JUnit 5, Mockito, Cucumber (BDD)

---

## Prerequisites

- Java 21 (JDK)
- Maven
- PostgreSQL (local installation) **or** Docker, to run PostgreSQL in a container
- IntelliJ IDEA (recommended)

---

## Cloning the Repository


```bash
git clone https://github.com/DzhansuDikmemehmed/DzhansuFMIProjectSmartHomeManagement.git
```

Open the `backend` folder as the project root in IntelliJ IDEA (`File → Open` → select `backend`).

## Running Locally (without Docker)

1. **Start PostgreSQL** (local install, or via Docker):
 ```bash
 docker run \
   -e POSTGRES_USER=postgres \
   -e POSTGRES_PASSWORD=postgres \
   -e POSTGRES_DB=smart_home \
   -p 5432:5432 \
   -d postgres
 ```

2. **Build and run the backend:**
 ```bash
 cd backend
 mvn clean package -DskipTests
 mvn spring-boot:run
 ```

The API will be available at `http://localhost:8080`. There is no controller mapped to `/`, and it isn't in the security allow-list, so opening `http://localhost:8080` directly in a browser returns a `401 Whitelabel Error Page` - this is expected. To confirm the backend is up and to try out endpoints, use the Swagger UI instead:

```
http://localhost:8080/swagger-ui/index.html
```

### Trying Out Endpoints in Swagger

A default admin account is seeded automatically on first startup (see `AdminInitializer`):

- **Email:** `admin@admin.com`
- **Password:** `admin123`

To call protected endpoints from Swagger:

1. Execute `POST /auth/login` with the admin credentials (or your own registered user) via "Try it out". This does two things at once:
- The server sets an `access_token` (and `refresh_token`) cookie on the response - the browser stores this automatically, and Swagger UI (served from the same origin) will send it with every subsequent request from then on. **No further action is needed** for this - you can immediately call other endpoints and they will already be authenticated via this cookie.
- The response body also returns the same JWT as plain text (the `token` field), for cases where you don't want to rely on the cookie.

2. **The "Authorize" button (padlock icon) is a separate, optional mechanism** - it does not read the cookie and is not required after logging in. It lets you manually paste a JWT (copied from the login response body) so Swagger UI attaches it as an `Authorization: Bearer <token>` header to every request. This exists to document/test the Bearer-token auth path that non-browser API clients (mobile apps, other services, `curl`/Postman) rely on, since they don't have a browser cookie jar. If a `Bearer` header is present, the backend prioritizes it over the cookie (see `JwtAuthenticationFilter`); otherwise it falls back to the cookie.

3. **Logging out:** clicking "Logout" inside the Authorize dialog only clears the token Swagger UI is holding in memory - it does not call the backend and does not affect the cookie. To actually invalidate the session (clear the cookies), execute `POST /auth/logout` via "Try it out" instead.

---

## Configuration


The backend reads its configuration from `src/main/resources/application.properties`. Key properties:


| Property | Purpose |
|---|---|
| `spring.datasource.url` / `username` / `password` | PostgreSQL connection |
| `jwt.secret` | Signing key for JWT access/refresh tokens |
| `jwt.expiration` / `jwt.refresh.expiration` | Token lifetimes (ms) |
| `security.role.hierarchy` | Role hierarchy (`ROLE_ADMIN > ROLE_USER`) |
| `GOOGLE_CLIENT_ID` | Google OAuth2 client ID (env variable, no default committed) |
| `GOOGLE_CLIENT_SECRET` | Google OAuth2 client secret (env variable, no default committed) |
| `GOOGLE_REDIRECT_URI` | Redirect URI for Google OAuth2 login |


For local development, the committed defaults work out of the box against a local PostgreSQL instance. For anything beyond local development, override `jwt.secret` and the datasource credentials via environment variables rather than committing real secrets.

`GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` default to an empty string if not set, so the application starts without them - but Google Sign-In will fail until both are provided as environment variables with real values from the Google Cloud Console.


### Setting Up Google OAuth Credentials (for testing Google Sign-In)


1. Go to the [Google Cloud Console](https://console.cloud.google.com/) and create (or select) a project.
2. Under **APIs & Services → OAuth consent screen**, configure it (External user type is fine for testing; add yourself as a test user if the app is in "Testing" mode).
3. Under **APIs & Services → Credentials**, click **Create Credentials → OAuth client ID**:
- Application type: **Web application**
- Authorized redirect URI: must exactly match the `GOOGLE_REDIRECT_URI` property, e.g. `http://localhost:8080/auth/google/callback`
4. Copy the generated **Client ID** and **Client Secret**.
5. Provide them as environment variables (do **not** put real secrets in `application.properties`):
 ```bash
 export GOOGLE_CLIENT_ID=your_client_id
 export GOOGLE_CLIENT_SECRET=your_client_secret
 ```
In IntelliJ, set them under the Run Configuration's Environment Variables instead. In Docker/Docker Compose, pass them via `-e` or the `environment:` section.
6. The backend exchanges the code at `GET /auth/google/callback?code={code}` (`AuthenticationController`) for a Google token and logs the user in. This endpoint expects the `code` returned by Google after the frontend/browser completes the Google OAuth consent redirect - it's not something you can call standalone with an arbitrary value.


---


## Docker Support

### Dockerfile Overview


The backend `Dockerfile` uses a multi-stage build:
1. **Builder stage** – Compiles the application using Maven
2. **Runtime stage** – Runs the packaged JAR using a lightweight JDK image

```dockerfile
FROM maven:3.9.11-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-alpine
WORKDIR /app
COPY --from=builder /app/target/SmartHomeDeviceManagementSystem-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Build and Run with Docker

From the `backend` directory:

```bash
docker build -t smart-home-backend .
docker run -p 8080:8080 -d smart-home-backend
```

This starts the backend inside a container, accessible at `http://localhost:8080`. It expects a reachable PostgreSQL instance (see [Configuration](#configuration)).

### Running with Docker Compose

From the repository root (`docker-compose.yml` builds the backend and starts PostgreSQL together):

```bash
docker compose up
```

This starts:
- PostgreSQL (`db` service)
- The backend API (`app` service), built from `backend/Dockerfile`, on port `8080`

---

## API Documentation

Once the backend is running, the Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

---

## Testing

```bash
mvn test
```

The test suite includes:
- Unit tests (JUnit 5 + Mockito) for the service and mapper layers
- `@WebMvcTest`/MockMvc tests for controllers, covering role-based access (`ADMIN`/`USER`)
- `@DataJpaTest` repository tests
- Cucumber BDD feature tests for authentication (login, registration, authorization)
