# Issue Tracker API

A small SaaS-style backend service for tracking issues/tasks — the kind of internal tool a
product or engineering team might use to manage a backlog. Built with **Java 17 + Spring Boot 3**,
backed by an in-memory **H2** database, secured with HTTP Basic auth, tested with JUnit 5 +
Mockito + MockMvc, and built/tested automatically on every push via **GitHub Actions**.

This project was built as a hands-on way to practice the day-to-day loop of a software engineer
working on an existing SaaS codebase: writing a feature end-to-end, testing it, using AI tools to
speed up debugging and test coverage, and shipping through CI.

## Tech Stack

- Java 17
- Spring Boot 3 (Web, Data JPA, Security, Validation)
- H2 in-memory database
- JUnit 5, Mockito, Spring MockMvc
- Maven
- GitHub Actions (CI)

## Features

- Full CRUD REST API for issues (`title`, `description`, `priority`, `status`, `assignee`)
- Filtering by `status` and/or `priority` via query params
- Request validation (e.g. title required, max lengths) with structured 400 error responses
- Centralized exception handling (404 for missing issues, 400 for validation, 500 fallback)
- HTTP Basic authentication protecting all `/api/**` endpoints
- Auto-managed `createdAt` / `updatedAt` timestamps
- Unit tests (service layer, mocked repository) and integration tests (full HTTP layer via MockMvc)
- CI pipeline that compiles, tests, and packages the app on every push/PR to `main`

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run locally
```bash
mvn spring-boot:run
```
The API will be available at `http://localhost:8080`.

Default credentials (in-memory user, for local dev only — see `SecurityConfig`):
- username: `dev`
- password: `changeme`

### Run tests
```bash
mvn test
```

### H2 console (dev only)
Available at `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:mem:issuetracker`.

## API Reference

| Method | Endpoint                              | Description                          | Auth |
|--------|----------------------------------------|---------------------------------------|------|
| GET    | `/api/issues`                          | List all issues                       | ✅ |
| GET    | `/api/issues?status=OPEN`              | Filter by status                      | ✅ |
| GET    | `/api/issues?priority=HIGH`            | Filter by priority                    | ✅ |
| GET    | `/api/issues/{id}`                     | Get a single issue                    | ✅ |
| POST   | `/api/issues`                          | Create a new issue                    | ✅ |
| PUT    | `/api/issues/{id}`                     | Update an existing issue              | ✅ |
| DELETE | `/api/issues/{id}`                     | Delete an issue                       | ✅ |

**Priority values:** `LOW`, `MEDIUM`, `HIGH`, `CRITICAL`
**Status values:** `OPEN`, `IN_PROGRESS`, `RESOLVED`, `CLOSED`

### Example request
```bash
curl -u dev:changeme -X POST http://localhost:8080/api/issues \
  -H "Content-Type: application/json" \
  -d '{
        "title": "Payment webhook fails silently",
        "description": "Stripe webhook returns 200 but does not update order status",
        "priority": "CRITICAL",
        "status": "OPEN",
        "assignee": "bao"
      }'
```

## AI-Assisted Development Log

Part of the point of this project was to practice an AI-assisted engineering workflow — using
Claude as a pair for scaffolding, debugging, and test coverage rather than just writing everything
by hand. A few concrete examples from building this:

- **Scaffolding the layered architecture.** Used Claude to generate the initial
  entity/repository/service/controller skeleton so I could focus on business logic (filtering
  rules, validation, error responses) instead of boilerplate.
- **Test-gap review.** After writing the service layer, asked Claude to review `IssueService`
  against `IssueServiceTest` and flag untested branches. It caught that `updateIssue()` on a
  non-existent ID was never actually asserted to throw `IssueNotFoundException` — added
  `updateIssue_nonExistentIssue_throwsIssueNotFoundException` to close that gap.
  See the note at the top of `IssueServiceTest.java`.
- **Debugging the security config.** Initially got 403s instead of 401s on unauthenticated
  requests because of a CSRF/H2-console frame interaction. Used Claude to trace the cause
  through Spring Security's filter chain and land on the fix in `SecurityConfig`.
- **Validation error shape.** Asked Claude for a cleaner `GlobalExceptionHandler` design so
  validation errors return field-level messages instead of Spring's default exception dump —
  makes the API easier for a frontend (or Postman/curl) to consume.

> **Note for reuse:** if you're adapting this project yourself, swap these bullets for your own
> real prompts/decisions as you build — interviewers may ask you to walk through a specific
> example, so it's worth keeping a short running note of what you actually asked and why while
> you work, rather than writing this section after the fact.

## Possible Extensions

- Role-based access (e.g. `ADMIN` can delete, `USER` can only create/update)
- Pagination and sorting on `GET /api/issues`
- Audit log of status changes per issue
- Swap H2 for PostgreSQL with Testcontainers-based integration tests
# ai-assisted-issue-tracker
