# TaskFlow — Kanban Task Manager API

RESTful API for a Kanban-style task manager with user registration, JWT authentication, role-based authorization, and per-user data isolation, built with **Java 17+**, **Spring Boot**, **Spring Security (JWT)**, and **H2**.

## Overview & Core Security Promises

TaskFlow replaces an insecure shared spreadsheet workflow with an authenticated backend API designed around three core guarantees:

1. **No unauthenticated access:** Every protected endpoint requires proof of identity via a valid JWT (`Authorization: Bearer <token>`).
2. **Strict data isolation (IDOR prevention):** Each user only views and modifies resources they own; attempting to access another user's resource returns `404 Not Found` rather than leaking existence via `403 Forbidden`.
3. **Zero plaintext or exposed secrets:** Passwords are validated (8–72 characters, at least one letter and one digit), hashed with **BCrypt**, never logged, never returned in API responses, and never stored as plaintext in the repository.

### Suggested Package Structure

* `controllers`
* `services`
* `repositories`
* `domain`
* `dtos`
* `security`
* `config`
* `exceptions`

## Domain Model & State Transitions

### Entities

* **`User` (`users` table):** `id` (`Long`, PK, `IDENTITY`), `name` (required, max 100), `email` (required, unique, max 150, normalized with `trim()` and `toLowerCase()`), `passwordHash` (required, max 100, BCrypt hash), `role` (`Role`, required, default `USER`), `createdAt` (`LocalDateTime`, required, non-updatable).
* **`Board` (`boards` table):** `id` (`Long`, PK, `IDENTITY`), `name` (required, 1–100 chars), `owner` (`User`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `createdAt` (`LocalDateTime`, required, non-updatable).
* **`Task` (`tasks` table):** `id` (`Long`, PK, `IDENTITY`), `board` (`Board`, `@ManyToOne(fetch = FetchType.LAZY)`, required), `title` (required, 1–100 chars), `description` (optional, max 500 chars), `status` (`TaskStatus`, required, default `TODO`), `priority` (`TaskPriority`, required, default `MEDIUM`), `dueDate` (`LocalDate`, optional), `createdAt` (`LocalDateTime`, required, non-updatable), `updatedAt` (`LocalDateTime`, required, updated on modifications via `@PreUpdate`).

### Enums & Workflow Rules

* **`Role`:** `USER`, `ADMIN`
* **`TaskPriority`:** `LOW`, `MEDIUM`, `HIGH`
* **`TaskStatus`:** `TODO`, `DOING`, `DONE`

Allowed transitions enforced by `TaskStatus#canTransitionTo` (any other transition—including staying in the same status—returns `422 Unprocessable Entity`):

| From | Allowed Target States |
| :--- | :--- |
| `TODO` | `DOING` |
| `DOING` | `DONE`, `TODO` |
| `DONE` | `DOING` (reopen) |

## Security, Authentication & Authorization

* **Stateless JWT (`HS256`):**
    * Secret read from `app.jwt.secret` (at least 32 bytes; provided via environment variable / non-committed config).
    * Configurable expiration via `app.jwt.expiration-minutes` (default `60`), computed using an injected `Clock`.
    * Claims include user `id` (subject), `email`, and `role` (never the password).
    * Missing, malformed, invalid, or expired tokens return `401 Unauthorized`.
* **Route Access:**
    * `POST /auth/register` and `POST /auth/login`: public.
    * `/admin/**`: `ADMIN` role only (`USER` receives `403 Forbidden`).
    * All other endpoints: any authenticated user with a valid JWT.
* **Security Filter Chain & Error Formatting:**
    * Stateless sessions and CSRF disabled (no session cookies).
    * Custom JWT filter populates `SecurityContext` from `Authorization: Bearer <token>`.
    * Custom `AuthenticationEntryPoint` (`401`) and `AccessDeniedHandler` (`403`) format filter-level security errors using the same JSON structure as `@RestControllerAdvice` (`timestamp`, `status`, `error`, `message`, `path`).
    * Failed login returns `401` with `"Invalid credentials"` for both unknown emails and wrong passwords to prevent account enumeration.
    * Controllers extract the authenticated user via `@AuthenticationPrincipal` and pass the user ID to services; services do not read HTTP requests.
* **Initial Admin Seed:**
    * Created at startup via a `CommandLineRunner` if not already present, reading credentials from `app.admin.email` and `app.admin.password` and hashing with `PasswordEncoder` (no hardcoded passwords or `data.sql` seed files).

## Endpoints & DTOs

### Authentication & Admin

| Method | Route | Request Body | Success | Errors |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | `name`, `email`, `password` | `201 Created` | `400`, `409` |
| `POST` | `/auth/login` | `email`, `password` | `200 OK` (`TokenResponse`) | `400`, `401` |
| `GET` | `/admin/users` | — | `200 OK` (list without hashes) | `401`, `403` |

### Boards

| Method | Route | Request Body | Success | Errors |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/boards` | `name` | `201 Created` (with `Location`) | `400`, `401` |
| `GET` | `/boards` | — | `200 OK` (owner's boards, newest first) | `401` |
| `GET` | `/boards/{id}` | — | `200 OK` | `401`, `404` |
| `PUT` | `/boards/{id}` | `name` | `200 OK` | `400`, `401`, `404` |
| `DELETE` | `/boards/{id}` | — | `204 No Content` (deletes board's tasks) | `401`, `404` |

### Tasks

| Method | Route | Query / Body | Success | Errors |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/boards/{boardId}/tasks` | `title`, `description`, `priority`, `dueDate` | `201 Created` (with `Location`) | `400`, `401`, `404` |
| `GET` | `/boards/{boardId}/tasks` | `?status=&priority=&page=0&size=10` (max `size` `50`, newest first) | `200 OK` (`PageResponse<TaskResponse>`) | `400`, `401`, `404` |
| `GET` | `/tasks/{id}` | — | `200 OK` | `401`, `404` |
| `PUT` | `/tasks/{id}` | `title`, `description`, `priority`, `dueDate` (does not change `status`) | `200 OK` | `400`, `401`, `404` |
| `PATCH` | `/tasks/{id}/status` | `status` | `200 OK` | `400`, `401`, `404`, `422` |
| `DELETE` | `/tasks/{id}` | — | `204 No Content` | `401`, `404` |

### DTOs

* `RegisterRequest`: `name` (`@NotBlank`), `email` (`@NotBlank`, `@Email`), `password` (8–72 chars, at least one letter and one digit)
* `LoginRequest`: `email` (`@NotBlank`), `password` (`@NotBlank`)
* `TokenResponse`: `token`, `type` (`"Bearer"`), `expiresIn` (seconds, e.g., `3600`)
* `UserResponse`: `id`, `name`, `email`, `role`, `createdAt` (no `passwordHash`)
* `BoardRequest` / `BoardResponse`: `name` (`@NotBlank`, up to 100 chars) / `id`, `name`, `createdAt`
* `TaskRequest`: `title` (`@NotBlank`, up to 100 chars), `description` (up to 500 chars), `priority` (defaults to `MEDIUM`), `dueDate` (cannot be in the past relative to `Clock`)
* `StatusRequest`: `status` (`@NotNull`)
* `TaskResponse`: `id`, `boardId`, `title`, `description`, `status`, `priority`, `dueDate`, `createdAt`, `updatedAt`
* `PageResponse<T>`: `content`, `page`, `size`, `totalElements`, `totalPages`

### Standard Error Payload

```json
{
  "timestamp": "2026-12-03T21:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/boards"
}