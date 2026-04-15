# TaskFlow — Backend API

> A production-ready task management REST API built with Java 21 and Spring Boot 3.3.5.
> Features JWT authentication, project and task management, role-based ownership enforcement,
> and a fully Dockerised setup that runs with a single command.

---

## Table of Contents

1. [Overview](#1-overview)
2. [Tech Stack](#2-tech-stack)
3. [Architecture Decisions](#3-architecture-decisions)
4. [Project Structure](#4-project-structure)
5. [Getting Started](#5-getting-started)
6. [Environment Variables](#6-environment-variables)
7. [Running Locally](#7-running-locally)
8. [Running Migrations](#8-running-migrations)
9. [Test Credentials](#9-test-credentials)
10. [API Reference](#10-api-reference)
11. [Running Tests](#11-running-tests)
12. [Postman Collection](#12-postman-collection)
13. [What I Would Do With More Time](#13-what-i-would-do-with-more-time)

---

## 1. Overview

TaskFlow is a minimal but complete task management system. Users can register, log in,
create projects, add tasks to projects, and assign tasks to themselves or other users.

**Note on language choice:** The assignment specifies Go as the preferred language.
Go is not a language I have built production systems in. The assignment explicitly
permits using a language the candidate knows well, with the choice noted in the README.
I chose Java 21 with Spring Boot 3.3.5 — my primary backend language — to deliver
a complete, correct, and reviewable submission rather than incomplete Go code.

---

## 2. Tech Stack

| Layer            | Technology                            |
| ---------------- | ------------------------------------- |
| Language         | Java 21                               |
| Framework        | Spring Boot 3.3.5                     |
| Security         | Spring Security 6 + JWT (jjwt 0.12.6) |
| Persistence      | Spring Data JPA + Hibernate           |
| Database         | PostgreSQL 16                         |
| Migrations       | Flyway                                |
| Build tool       | Maven                                 |
| Containerisation | Docker + Docker Compose               |
| Utilities        | Lombok                                |

---

## 3. Architecture Decisions

### Layered monolith (Controller → Service → Repository)

The assignment scope — auth, projects, tasks, one database — does not justify the
operational overhead of microservices. A layered monolith delivers clean separation of
concerns, is fast to navigate in a code review, and maps directly to what the rubric
evaluates: API design, data modelling, and code quality.

### Maven over Gradle

Maven has a well-established lifecycle for Spring Boot projects. Every Spring Boot
tutorial, official documentation page, and enterprise Java codebase defaults to Maven.
Gradle adds flexibility that this project does not need, and its DSL is an additional
surface for subtle bugs under time pressure.

### Flyway over Liquibase

Flyway is SQL-first. Migrations are plain `.sql` files — readable, diffable, and
reviewable without knowing a DSL. The assignment explicitly requires migrations;
Flyway's deterministic versioned file naming (`V1__`, `V2__`) makes the migration
history self-documenting.

### BCrypt cost factor 12

Cost 10 is the Spring Security default. Cost 12 adds meaningful brute-force resistance
with a sub-second hash time on modern hardware (~300 ms). Cost factors above 12 start
to noticeably impact login latency under load without proportional security benefit for
this use case.

### JWT in `Authorization: Bearer` header

Keeping tokens in the `Authorization` header makes the API stateless and avoids
cookie/CSRF coupling entirely. The assignment requires a stateless REST API — this
is the natural fit.

### UUID primary keys over auto-increment

UUID keys are safe to expose in URLs (no sequential enumeration attacks), work
across distributed systems without coordination, and are the correct choice for
entities that may eventually be partitioned or replicated.

### Ownership checks in the service layer, not `@PreAuthorize`

`@PreAuthorize` is annotation-driven and scatters authorization logic across
controller method signatures. Putting ownership checks in the service layer keeps
business rules in one place, makes them testable in isolation, and makes the code
behaviour explicit and obvious during a code review.

### Strict 401 vs 403 separation

`401 Unauthorized` means the request has no valid identity — the token is missing,
expired, or invalid. `403 Forbidden` means the identity is known but lacks permission
for this specific action. Conflating these is a common API design error that makes
debugging harder for API consumers. Spring Security's `HttpStatusEntryPoint` is
configured to return `401` JSON for missing/invalid tokens before any controller is
reached.

---

## 4. Project Structure

```
taskflow/
├── backend/
│   ├── src/
│   │   ├── main/java/com/taskflow/
│   │   │   ├── config/           # SecurityConfig, ApplicationConfig
│   │   │   ├── controller/       # AuthController, ProjectController, TaskController
│   │   │   ├── dto/
│   │   │   │   ├── request/      # RegisterRequest, LoginRequest, Create/Update DTOs
│   │   │   │   └── response/     # AuthResponse, ProjectResponse, TaskResponse
│   │   │   ├── entity/           # User, Project, Task
│   │   │   ├── enums/            # TaskStatus, TaskPriority
│   │   │   ├── exception/        # GlobalExceptionHandler, custom exceptions
│   │   │   ├── repository/       # UserRepository, ProjectRepository, TaskRepository
│   │   │   ├── security/         # JwtService, JwtAuthFilter, UserDetailsServiceImpl
│   │   │   └── service/          # AuthService, ProjectService, TaskService
│   │   ├── main/resources/
│   │   │   ├── application.properties
│   │   │   └── db/migration/     # V1–V4 Flyway SQL files
│   │   └── test/java/com/taskflow/integration/
│   │       └── AuthIntegrationTest.java
│   ├── Dockerfile                # Multi-stage build
│   └── pom.xml
├── postman/
│   ├── TaskFlow.postman_collection.json
│   └── TaskFlow.postman_environment.json
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 5. Getting Started

**Prerequisites:** Docker and Docker Compose installed and running. Nothing else is required.

```bash
git clone https://github.com/rahulprabhakar26/taskflow-rahulprabhakar.git
cd taskflow
cp .env.example .env
docker compose up
```

The API will be available at `http://localhost:8080`.

Flyway migrations run automatically on startup. The seed data is applied on first run —
you can log in immediately using the test credentials below without registering.

---

## 6. Environment Variables

Copy `.env.example` to `.env` and update values if needed.

```env
DB_NAME=taskflow
DB_USER=taskflow_user
DB_PASSWORD=taskflow_pass
JWT_SECRET=your-base64-encoded-secret-minimum-32-chars
```

| Variable      | Description                                                           |
| ------------- | --------------------------------------------------------------------- |
| `DB_NAME`     | PostgreSQL database name                                              |
| `DB_USER`     | PostgreSQL username                                                   |
| `DB_PASSWORD` | PostgreSQL password                                                   |
| `JWT_SECRET`  | Base64-encoded HMAC secret for JWT signing (minimum 32 bytes decoded) |

> `.env` is listed in `.gitignore` and must never be committed.
> `.env.example` is committed and contains safe placeholder values.

---

## 7. Running Locally

### Option A — Full Docker (recommended for submission review)

```bash
cp .env.example .env
docker compose up
```

This starts PostgreSQL and the API server. Migrations run automatically.

### Option B — Postgres in Docker, API locally (recommended for development)

```bash
# Start only the database
docker compose up postgres -d

# Run the API from the backend directory
cd backend
./mvnw spring-boot:run
```

The API reads `.env` automatically via the `spring-dotenv` dependency.

---

## 8. Running Migrations

Flyway migrations run **automatically** every time the application starts.
No manual steps are required.

Migration files are located at `backend/src/main/resources/db/migration/`:

| File                      | Description                                            |
| ------------------------- | ------------------------------------------------------ |
| `V1__create_users.sql`    | Creates the `users` table                              |
| `V2__create_projects.sql` | Creates the `projects` table with indexes              |
| `V3__create_tasks.sql`    | Creates the `tasks` table with indexes and constraints |
| `V4__seed_data.sql`       | Inserts one test user, one project, and three tasks    |

Each migration has a corresponding undo file (e.g. `V1__create_users_undo.sql`).

---

## 9. Test Credentials

The seed data creates a ready-to-use account:

```
Email:    test@example.com
Password: password123
```

Use `POST /auth/login` with these credentials to get a JWT token, then pass it as
`Authorization: Bearer <token>` on all subsequent requests.

---

## 10. API Reference

All endpoints return `Content-Type: application/json`.
All non-auth endpoints require `Authorization: Bearer <token>`.

### Authentication

#### `POST /auth/register`

Register a new user.

**Request**

```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "password123"
}
```

**Response `201`**

```json
{
  "token": "<jwt>",
  "user": {
    "id": "uuid",
    "name": "Jane Doe",
    "email": "jane@example.com"
  }
}
```

**Errors:** `400` validation failed · `409` email already in use

---

#### `POST /auth/login`

Authenticate and receive a JWT token.

**Request**

```json
{
  "email": "jane@example.com",
  "password": "password123"
}
```

**Response `200`**

```json
{
  "token": "<jwt>",
  "user": {
    "id": "uuid",
    "name": "Jane Doe",
    "email": "jane@example.com"
  }
}
```

**Errors:** `401` invalid credentials

---

### Projects

#### `GET /projects`

Returns all projects the current user owns or has tasks assigned to them in.
Supports optional pagination via `?page=0&limit=10`.

**Response `200`**

```json
{
  "projects": [
    {
      "id": "uuid",
      "name": "Website Redesign",
      "description": "Q2 project",
      "ownerId": "uuid",
      "createdAt": "2026-04-14T12:00:00"
    }
  ],
  "pagination": {
    "page": 0,
    "limit": 10,
    "totalItems": 1,
    "totalPages": 1
  }
}
```

---

#### `POST /projects`

Create a new project. The authenticated user becomes the owner.

**Request**

```json
{
  "name": "New Project",
  "description": "Optional description"
}
```

**Response `201`** — returns the created project object.

**Errors:** `400` validation failed

---

#### `GET /projects/{id}`

Get project details including all its tasks.

**Response `200`**

```json
{
  "id": "uuid",
  "name": "Website Redesign",
  "description": "Q2 project",
  "ownerId": "uuid",
  "createdAt": "2026-04-14T12:00:00",
  "tasks": [
    {
      "id": "uuid",
      "title": "Design homepage",
      "description": "Create mockups",
      "status": "in_progress",
      "priority": "high",
      "projectId": "uuid",
      "assigneeId": "uuid",
      "dueDate": "2026-05-01",
      "createdAt": "2026-04-14T12:00:00",
      "updatedAt": "2026-04-14T12:00:00"
    }
  ]
}
```

**Errors:** `404` not found

---

#### `PATCH /projects/{id}`

Update a project's name or description. Only the project owner can do this.

**Request** _(all fields optional)_

```json
{
  "name": "Updated Name",
  "description": "Updated description"
}
```

**Response `200`** — returns the updated project object.

**Errors:** `403` not owner · `404` not found

---

#### `DELETE /projects/{id}`

Delete a project and all its tasks. Only the project owner can do this.

**Response `204`** — no content.

**Errors:** `403` not owner · `404` not found

---

### Tasks

#### `GET /projects/{id}/tasks`

List tasks for a project. Supports filtering and pagination.

**Query params**

| Param      | Type    | Description                                |
| ---------- | ------- | ------------------------------------------ |
| `status`   | string  | Filter by `todo`, `in_progress`, or `done` |
| `assignee` | uuid    | Filter by assignee user ID                 |
| `page`     | integer | Page number (default `0`)                  |
| `limit`    | integer | Page size (default `10`)                   |

**Response `200`**

```json
{
  "tasks": [
    {
      "id": "uuid",
      "title": "Design homepage",
      "description": "Create mockups",
      "status": "todo",
      "priority": "high",
      "projectId": "uuid",
      "assigneeId": "uuid",
      "dueDate": "2026-05-01",
      "createdAt": "2026-04-14T12:00:00",
      "updatedAt": "2026-04-14T12:00:00"
    }
  ],
  "pagination": {
    "page": 0,
    "limit": 10,
    "totalItems": 1,
    "totalPages": 1
  }
}
```

**Errors:** `404` project not found

---

#### `POST /projects/{id}/tasks`

Create a new task in a project. Status defaults to `todo`.

**Request**

```json
{
  "title": "Design homepage",
  "description": "Create mockups for the new design",
  "priority": "high",
  "assigneeId": "uuid",
  "dueDate": "2026-05-01"
}
```

| Field         | Required | Default  |
| ------------- | -------- | -------- |
| `title`       | Yes      | —        |
| `description` | No       | null     |
| `priority`    | No       | `medium` |
| `assigneeId`  | No       | null     |
| `dueDate`     | No       | null     |

**Response `201`** — returns the created task object.

**Errors:** `400` validation failed · `404` project not found

---

#### `PATCH /tasks/{id}`

Update a task. All fields are optional. Pass only what you want to change.

**Request**

```json
{
  "title": "Updated title",
  "description": "Updated description",
  "status": "in_progress",
  "priority": "medium",
  "assigneeId": "uuid",
  "dueDate": "2026-06-01"
}
```

**Response `200`** — returns the updated task object.

**Errors:** `404` task not found

---

#### `DELETE /tasks/{id}`

Delete a task. Only the project owner can delete tasks.

**Response `204`** — no content.

**Errors:** `403` not owner · `404` task not found

---

### Stats (Bonus)

#### `GET /projects/{id}/stats`

Returns task count aggregations for a project. Computed in the database —
no in-memory counting.

**Response `200`**

```json
{
  "total": 5,
  "byStatus": {
    "todo": 2,
    "in_progress": 2,
    "done": 1
  },
  "byAssignee": [
    {
      "assigneeId": "uuid",
      "assigneeName": "Alice",
      "count": 3
    },
    {
      "assigneeId": null,
      "assigneeName": "Unassigned",
      "count": 2
    }
  ]
}
```

**Errors:** `401` unauthorized · `404` project not found

---

### Error Response Shapes

Every error response uses a consistent JSON structure.

| Status | Body                                                                     |
| ------ | ------------------------------------------------------------------------ |
| `400`  | `{ "error": "validation failed", "fields": { "fieldName": "message" } }` |
| `401`  | `{ "error": "unauthorized" }`                                            |
| `403`  | `{ "error": "forbidden" }`                                               |
| `404`  | `{ "error": "not found" }`                                               |
| `500`  | `{ "error": "internal server error" }`                                   |

---

## 11. Running Tests

Three integration tests are included covering the core auth and security flows.

```bash
cd backend
./mvnw test
```

| Test                               | What it verifies                                                     |
| ---------------------------------- | -------------------------------------------------------------------- |
| `register_success`                 | `POST /auth/register` returns `201` with a token and user object     |
| `login_success`                    | `POST /auth/login` returns `200` with a token                        |
| `protected_endpoint_without_token` | `GET /projects` without a token returns `401` with correct JSON body |

---

## 12. Postman Collection

A Postman collection and environment file are included in the `postman/` directory.

```
postman/
├── TaskFlow.postman_collection.json
└── TaskFlow.postman_environment.json
```

**Setup:**

1. Import both files into Postman
2. Select the `TaskFlow` environment
3. Run `Auth → Login` — the token is automatically saved to the `token` environment variable
4. All other requests use `{{token}}` automatically

---

## 13. What I Would Do With More Time

**API**

- Add cursor-based pagination for large datasets
- Add sorting parameters on list endpoints (`?sort=createdAt&order=desc`)
- Add API versioning (`/v1/`) from the start to protect consumers from breaking changes

**Auth**

- Add role-based access control (admin, member, viewer) per project
- Add email verification on registration

**Data**

- Add soft deletes with `deleted_at` timestamp instead of hard deletes
- Add an audit trail table for task status changes

**Testing**

- Full integration test coverage for all 12 endpoints
- Load tests for the list endpoints under pagination
