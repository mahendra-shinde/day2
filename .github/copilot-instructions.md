# Copilot Repository Instructions

## Project purpose

- Build the marketplace described in `SRS.md` as a Java web application.
- Treat `SRS.md`, issue acceptance criteria, and open decision records under `decisions/` as the source of requirements.
- Do not invent unresolved business decisions. Preserve `TBD`, approval-required, and stakeholder-pending values until an approved source updates them.
- Keep changes traceable to an issue or SRS requirement.

## Technology baseline

- Java 17.
- Spring Boot 4.x.
- Maven or Gradle may be used, but prefer Maven unless the repository already establishes another build system.
- Package applications under `com.mahendra`.
- Produce a JAR by default.
- Use Spring MVC for HTTP APIs unless an existing module establishes another framework.
- Use Spring Data JPA for relational persistence unless a requirement justifies another approach.
- Use PostgreSQL for the primary database. Keep SQL and schema changes portable and migration-based.
- Use Flyway or Liquibase for database migrations.
- Use Bean Validation for API and domain input validation.
- Use Spring Security for authentication and authorization.
- Use Spring Actuator for health and operational endpoints.
- Add OpenAPI documentation with Springdoc where API documentation is useful.
- Use Jackson for JSON serialization.
- Do not add unnecessary frameworks, libraries, or infrastructure.

## Project structure

Use a package-by-feature layout by default:

```text
com.mahendra.marketplace
  account
  seller
  listing
  catalog
  checkout
  payment
  order
  shipping
  return
  dispute
  notification
  support
  administration
  shared
```

Within each feature, prefer separated classes for:

- Controller or resource
- Service
- Repository
- Domain or entity
- DTO/request/response
- Mapper
- Exception or error code
- Tests

Do not mix HTTP concerns, persistence concerns, and business rules in controllers.

## Coding conventions

- Follow standard Java naming and formatting conventions.
- Keep methods small and intent-revealing.
- Prefer constructor injection over field injection.
- Make external identifiers and provider response fields explicit; do not expose internal entities in API responses.
- Use immutable DTO records for small, read-only response/request shapes when appropriate.
- Use `Optional` only as a return type, not for fields or method parameters.
- Never return mutable internal collections without an appropriate copy or view.
- Prefer checked domain behavior over exceptions for expected validation failures.
- Validate at API boundaries and revalidate invariants in domain/service code.
- Use UTC for stored timestamps and configuration values.
- Define timezone and locale behavior explicitly for user-facing dates and currency.
- Use BigDecimal or integer minor units for money; never use binary floating-point types.
- Use enums for bounded states and explicit state-transition validation.
- Do not log passwords, tokens, secrets, card data, or unnecessary personal data.
- Keep third-party SDK and provider types inside adapter/service boundaries.

## REST API conventions

- Use resource-oriented paths and standard HTTP methods.
- Use `/api/v1` for versioned public APIs unless the repository establishes otherwise.
- Return JSON by default.
- Use HTTP status codes consistently:
  - 200 for successful reads or updates
  - 201 for created resources
  - 204 for successful operations with no body
  - 400 for invalid input
  - 401 for unauthenticated requests
  - 403 for authenticated but unauthorized requests
  - 404 for missing resources
  - 409 for state or concurrency conflicts
- Use a consistent RFC 7807 problem-details response for errors.
- Include a correlation ID in request processing and logs.
- Paginate collection responses.
- Keep provider callbacks, webhooks, and user-facing endpoints separate and authenticated appropriately.
- Idempotency keys are required for payment, refund, settlement, and retryable state-changing operations.

## Persistence

- Use JPA entities for durable domain data and repositories for persistence access.
- Create migrations for every schema change.
- Never rely on Hibernate auto-DDL in production.
- Explicitly version changes in migration names and keep migrations reversible when practical.
- Add indexes for search, foreign-key, uniqueness, reservation, and audit queries.
- Use optimistic or pessimistic locking where concurrent state changes require it.
- Restore inventory when reservations expire or an order is cancelled.
- Store audit events as append-only records with actor, timestamp, action, reason, and relevant entity reference.
- Keep secrets in environment variables or a secrets provider, not source control.

## Security and privacy

- Enforce least privilege and deny-by-default authorization.
- Implement role permissions for buyer, seller, seller-operator, support, finance, moderation, catalog, and platform-administrator workflows.
- Use password hashing supported by Spring Security's modern adaptive encoders.
- Require re-authentication or MFA for configured security-sensitive actions.
- Restrict serial numbers and IMEI values to authorized users and approved workflows.
- Protect listings and orders with object-level authorization, not only route-level authorization.
- Configure CSRF appropriately for browser sessions and disable it only for explicitly unauthenticated or correctly protected API flows.
- Apply security headers and secure cookie settings.
- Sanitize uploaded filenames and validate file type, size, dimensions, and content.
- Store the minimum personal data required and redact sensitive fields in logs and diagnostics.
- Implement privacy-preserving order messages and sensitive-data detection.

## Testing

- Use JUnit 5, Spring Boot Test, AssertJ, and Mockito.
- Prefer Testcontainers for PostgreSQL and external-service integration tests when supported.
- Write unit tests for domain/state-transition rules.
- Write slice tests for web, persistence, security, and validation behavior.
- Write end-to-end tests only for critical workflows.
- Cover happy paths and failure/retry/callback/deduplication paths.
- Add tests for authorization, stock restoration, payment duplication, refund duplication, and audit retention.
- Test migrations against a clean database and, where practical, an existing migration chain.
- Use descriptive test names that state scenario and expected outcome.
- Run the smallest relevant test suite during development, then the build test suite before completion.

## Frontend and web UI

- If building server-rendered views, prefer Thymeleaf with a responsive, accessible template structure.
- If building a separate SPA, keep a clear API contract and use Spring as the backend.
- Follow WCAG 2.2 AA.
- Ensure keyboard navigation, visible focus states, semantic landmarks, labels, error summaries, and screen-reader support.
- Preserve accessible operation of catalog search, listing management, checkout, support, and administration workflows.
- Do not rely on client-side checks for security or authorization.

## Resilience and operations

- Make critical operations idempotent and recoverable.
- Add timeouts and bounded retries to external payment, carrier, verification, and notification integrations.
- Use circuit breakers or resilience patterns only where the deployment/runtime supports them.
- Expose health, readiness, liveness, metrics, and structured logs.
- Use correlation IDs across API requests, provider callbacks, background jobs, and audit events.
- Fail closed for prohibited or sensitive operations and never signal success when a provider callback or required operation failed.
- Provide actionable error states for external-service outages.
- Test encrypted backup and restore exercises.
- Keep configuration environment-specific and deployment-safe.

## Configuration

- Keep configuration in `application.yml`/`application.properties`, environment variables, or a secrets manager.
- Provide profile-specific `dev`, `test`, and `prod` configuration.
- Do not commit credentials or default secrets.
- Centralize feature flags and policy values instead of embedding them in controllers or UI components.
- Keep unresolved policy values configuration-backed and explicitly marked until approved.

## Required delivery workflow

For each implementation issue:

1. Read the issue, acceptance criteria, dependencies, `SRS.md`, and any linked decision record.
2. Verify the issue is no longer blocked by unresolved stakeholder decisions.
3. Identify domain states, authorization roles, persistence changes, API operations, audit events, and tests.
4. Implement the smallest vertical slice that satisfies the acceptance criteria.
5. Add or update migration, API documentation, configuration, and tests.
6. Run formatting, compilation, targeted tests, and relevant full build checks.
7. Report the exact files changed, test commands run, and any unresolved requirements.

Do not close or mark an issue complete unless its acceptance criteria are demonstrated by tests or explicit verification.