# Spring Boot JWT Auth & Role-Based Access — Users & Orders API

A REST API built with **Spring Boot 4**, **Spring Security 7** and **PostgreSQL**. Users register and log in to get a **JWT**. Every later request is authorised by **role** (`USER` / `ADMIN`):

- users manage **their own** profile and orders; their identity comes from the token, never from an `{id}` in the URL;
- admins manage everything.

## Tech Stack

| Layer | Tech |
|---|---|
| Language | Java 17+ |
| Framework | Spring Boot 4.1, Spring Web MVC, Spring Data JPA (Hibernate 7) |
| Security | Spring Security 7, JWT (`jjwt` 0.13, HS512), BCrypt |
| Database | PostgreSQL |
| Other | Lombok, Jakarta Bean Validation, Maven |

## Features

- **Register / Login:**
  - passwords are hashed with BCrypt;
  - login returns a signed JWT that expires after 15 minutes.
- **Stateless security:**
  - no sessions;
  - a custom `JwtAuthFilter` validates the `Authorization: Bearer <token>` header on every request.
- **Role-based access control:**
  - URL rules in `SecurityConfig`;
  - users only ever reach their own data.
- **Ownership checks:** a user asking for another user's order gets `404`.
- **Consistent error responses:**
  - `{ "code": "...", "message": "..." }` with the right status code (`400`, `401`, `403`, `404`, `409`);
  - DTOs everywhere, so password hashes are never returned.
- **Extras:**
  - pagination and sorting for the user list;
  - `PATCH` partial updates;
  - idempotent seed data.

## How Authentication Works

```
POST /auth/login ──► AuthenticationManager ──► CustomUserDetailsService (DB lookup)
                                          └──► BCrypt password check
                     ◄── JWT (sub = email, iat, exp) signed with secret

GET /orders/my  (Authorization: Bearer <JWT>)
   └─► JwtAuthFilter: verify signature + expiry → load user → set SecurityContext
       └─► AuthorizationFilter: check role rule for the URL
           └─► Controller → Service reads the logged-in user from SecurityContext
```

## API Endpoints

Base URL: `http://localhost:8080/api/v1`

### Auth (public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a new user (role `USER`) |
| POST | `/auth/login` | Log in and receive a JWT |

### User (role `USER`; identity comes from the JWT)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/users/me` | Get my profile |
| PUT | `/users/me` | Update my profile |
| POST | `/orders` | Create an order |
| GET | `/orders/my` | List my orders |
| GET | `/orders/my/{orderId}` | Get one of my orders |

### Admin (role `ADMIN`)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/users` | List all users |
| GET | `/users/paginated?page=0&pageSize=5&direction=asc&sortBy=name` | Paginated, sorted users |
| GET | `/users/{id}` | Get a user |
| PUT | `/users/{id}` | Update a user |
| PATCH | `/users/{id}` | Partially update a user |
| DELETE | `/users/{id}` | Delete a user and their orders |
| GET | `/orders` | List all orders |
| GET | `/orders/user/{userId}` | List orders of a user |
| GET | `/orders/user/{userId}/{orderId}` | Get a specific order of a user |
| DELETE | `/orders/{orderId}` | Delete an order |

### Error format
```json
{ "code": "ORDER_NOT_FOUND", "message": "Order with given id not found for this user" }
```

| Status | When |
|---|---|
| 400 | Validation failed |
| 401 | Missing, invalid or expired token, or wrong login |
| 403 | Logged in but the wrong role |
| 404 | User or order not found |
| 409 | Email already registered |

## Running Locally

### 1. Start PostgreSQL (Docker)
```bash
docker run -d --name postgres -e POSTGRES_PASSWORD=<db-password> -e POSTGRES_DB=testDB -p 5432:5432 postgres
```

### 2. Set environment variables
Secrets are not stored in the repo. `application.properties` reads them from the environment:

| Variable | Description |
|---|---|
| `DB_PASSWORD` | PostgreSQL password |
| `JWT_SECRET` | Random string of at least 64 characters (HS512 needs 512 bits) |

**IntelliJ:** Run → Edit Configurations → Modify options → Environment variables.

**PowerShell:**
```powershell
$env:DB_PASSWORD="<db-password>"; $env:JWT_SECRET="<long-random-secret>"
```

### 3. Run
```bash
./mvnw spring-boot:run
```
The app starts on `http://localhost:8080`. Hibernate creates the tables (`ddl-auto=update`), and `data.sql` seeds sample users and orders.

### 4. Try it
```bash
# register
curl -X POST localhost:8080/api/v1/auth/register -H "Content-Type: application/json" \
  -d '{"name":"John","email":"john@example.com","password":"secret123"}'

# login -> copy jwtToken
curl -X POST localhost:8080/api/v1/auth/login -H "Content-Type: application/json" \
  -d '{"email":"john@example.com","password":"secret123"}'

# use the token
curl localhost:8080/api/v1/orders/my -H "Authorization: Bearer <jwtToken>"
```

## Project Structure

```
src/main/java/com/telusko/springdatajpademo
├── controller   AuthController, UserController, OrderController
├── service      AuthService, UserService, OrderService
├── repositories UserRepository, OrderRepository (Spring Data JPA)
├── entities     User, Order
├── dto          Request/response DTOs (no entities exposed)
├── enums        Role
├── exception    Custom exceptions + GlobalExceptionHandler
└── security     SecurityConfig, JwtAuthFilter, JwtService, CustomUserDetailsService
```

## Roadmap

- [ ] Refresh tokens stored in Redis
- [ ] Logout by putting tokens on a Redis blacklist (TTL = token expiry)
- [ ] JSON bodies for 401/403 responses from the security layer
- [ ] Unit and integration tests
