# Library Management System

A production-style full-stack application for managing books, members, and borrowing operations.

**Backend:** Java 17 · Spring Boot 3.2 · MySQL 8 · Flyway · MapStruct · Swagger  
**Frontend:** Angular 17 · Bootstrap 5 · Reactive Forms · Angular Signals

---

## Project Architecture

```
Library Management System
├── Backend  (Spring Boot REST API)
│   ├── controller/       REST endpoints — delegates to service layer only
│   ├── service/          Business logic — interfaces + implementations
│   ├── repository/       Spring Data JPA + Specifications for dynamic queries
│   ├── entity/           JPA entities with BaseEntity audit fields
│   ├── dto/              Request/Response DTOs — no entity leakage to API
│   ├── mapper/           MapStruct mappers — zero boilerplate conversion
│   ├── exception/        Custom exceptions + @RestControllerAdvice handler
│   ├── config/           CORS, OpenAPI, Request logging filter
│   ├── validation/       Cross-field constraint (@ValidBookCopies)
│   └── response/         ApiResponse<T> uniform wrapper
│
└── Frontend (Angular 17 standalone)
    ├── core/
    │   ├── models/       TypeScript interfaces mirroring backend DTOs
    │   ├── services/     HttpClient services (Book, Member, Transaction)
    │   └── interceptors/ Global loading + error toast interceptor
    ├── features/
    │   ├── dashboard/    Stat cards + recent transactions
    │   ├── books/        List (search/sort/paginate) + Form (add/edit)
    │   ├── members/      List + Form + deactivate workflow
    │   └── transactions/ Issue, Return, History
    └── shared/
        └── components/   Toast, Spinner, Pagination, ConfirmModal
```

---

## Prerequisites

| Tool    | Version  |
|---------|----------|
| JDK     | 17+      |
| Maven   | 3.8+     |
| MySQL   | 8+       |
| Node.js | 20+      |
| Angular CLI | 17+ |
| Docker  | 24+ (optional) |

---

## Quick Start — Local

### 1. Create MySQL database

```sql
CREATE DATABASE library CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. Configure credentials

`src/main/resources/application.yml` already contains:

```yaml
datasource:
  url: jdbc:mysql://localhost:3306/library
  username: root
  password: Singh@123
```

Update if your credentials differ.

### 3. Run the backend

```bash
mvn clean spring-boot:run
```

Flyway runs automatically and applies all migrations on startup.

### 4. Run the frontend

```bash
cd library-ui
npm install
npm start          # proxies /api → http://localhost:8080
```

Open **http://localhost:4200**

---

## Quick Start — Docker

```bash
# Build and start all services (MySQL + Backend + Frontend)
docker-compose up --build

# Stop
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

Services:
- Frontend: http://localhost:4200
- Backend API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/api/swagger-ui.html

---

## Running Tests

```bash
# All tests
mvn test

# Service layer only
mvn test -Dtest="*ServiceTest"

# Controller layer only
mvn test -Dtest="*ControllerTest"

# Repository layer only
mvn test -Dtest="*RepositoryTest"
```

---

## API Reference

Base URL: `http://localhost:8080/api`

### Books `/books`

| Method | Endpoint          | Description              | Status |
|--------|-------------------|--------------------------|--------|
| POST   | `/books`          | Add a new book           | 201    |
| GET    | `/books`          | List all books (paginated)| 200   |
| GET    | `/books/{id}`     | Get book by ID           | 200    |
| GET    | `/books/search`   | Search by title/author/isbn/category | 200 |
| PUT    | `/books/{id}`     | Update a book            | 200    |
| DELETE | `/books/{id}`     | Soft delete a book       | 200    |

### Members `/members`

| Method | Endpoint                  | Description              | Status |
|--------|---------------------------|--------------------------|--------|
| POST   | `/members`                | Register a member        | 201    |
| GET    | `/members`                | List all members (paginated) | 200 |
| GET    | `/members/{id}`           | Get member by ID         | 200    |
| GET    | `/members/search`         | Search by name/email/status | 200 |
| PUT    | `/members/{id}`           | Update a member          | 200    |
| PATCH  | `/members/{id}/deactivate`| Deactivate a member      | 200    |
| DELETE | `/members/{id}`           | Delete a member          | 200    |

### Transactions `/transactions`

| Method | Endpoint                        | Description                    | Status |
|--------|---------------------------------|--------------------------------|--------|
| POST   | `/transactions/issue`           | Issue a book to a member       | 201    |
| PATCH  | `/transactions/{id}/return`     | Return a borrowed book         | 200    |
| GET    | `/transactions`                 | All transactions (paginated)   | 200    |
| GET    | `/transactions/{id}`            | Get transaction by ID          | 200    |
| GET    | `/transactions/member/{id}`     | Member transaction history     | 200    |
| GET    | `/transactions/book/{id}`       | Book transaction history       | 200    |
| GET    | `/transactions/overdue`         | All overdue transactions       | 200    |
| PATCH  | `/transactions/mark-overdue`    | Bulk mark past-due as OVERDUE  | 200    |

### Pagination & Sorting (all list endpoints)

```
?page=0&size=10&sortBy=title&direction=asc
```

### Health Check

```
GET /api/actuator/health
GET /api/actuator/info
GET /api/actuator/metrics
```

---

## Database Migrations (Flyway)

| Version | File                                  | Description                        |
|---------|---------------------------------------|------------------------------------|
| V1      | `V1__init_schema.sql`                 | Create books, members, borrow_records tables |
| V2      | `V2__seed_data.sql`                   | Insert sample books and members    |
| V3      | `V3__book_add_columns.sql`            | Add shelf_location, deleted, indexes |
| V4      | `V4__member_add_inactive_status.sql`  | Extend member status enum          |
| V5      | `V5__create_transactions_table.sql`   | Create transactions table, migrate data |

---

## Environment Profiles

| Profile | Activation                    | SQL logging | CORS origins              |
|---------|-------------------------------|-------------|---------------------------|
| `dev`   | Default / `--spring.profiles.active=dev` | ON | localhost:4200, localhost:3000 |
| `prod`  | `SPRING_PROFILES_ACTIVE=prod` | OFF         | `$CORS_ORIGINS` env var   |

---

## SOLID Principles Applied

| Principle | Implementation |
|-----------|----------------|
| **S** — Single Responsibility | Each class has one job: controllers delegate, services contain logic, repositories handle data |
| **O** — Open/Closed | `BookSpecification` and `MemberSpecification` extend filtering without modifying existing code |
| **L** — Liskov Substitution | `BookServiceImpl` fully satisfies the `BookService` contract |
| **I** — Interface Segregation | Separate `BookService`, `MemberService`, `TransactionService` interfaces |
| **D** — Dependency Inversion | All dependencies injected via constructor (`@RequiredArgsConstructor`) |
