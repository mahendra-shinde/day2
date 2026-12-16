Account and identity service (issue #9; SRS FR-001, FR-002, FR-004)
==================================================================

Build and test: mvn -f marketplace/pom.xml clean verify
Run: java -jar marketplace/target/marketplace-0.0.1-SNAPSHOT.jar
Java 17 and a PostgreSQL database are required. Flyway applies migrations;
Hibernate validates the schema and does not create it.

Configuration
-------------
Supply DATABASE_URL (JDBC PostgreSQL URL), DATABASE_USER, DATABASE_PASSWORD,
SMTP_HOST, SMTP_USER, SMTP_PASSWORD, ACCOUNT_MAIL_FROM and
ACCOUNT_ACTION_BASE_URL via environment or a secret manager. SMTP_PORT defaults
to 587. SMTP requires authentication, STARTTLS and hostname verification with
bounded socket timeouts. Configure a trusted CA; do not disable certificate
checks. ACCOUNT_ACTION_BASE_URL must be the public HTTPS origin followed by
/account, for example https://marketplace.example/account; it must point to
this application. ACCOUNT_TOKEN_MINUTES defaults to 30. The minimum password
length is ACCOUNT_PASSWORD_MIN_LENGTH (default 12, minimum 12); bcrypt's limit
is 72 UTF-8 bytes. These operational defaults are not approved legal policy.
The deployment owner must choose and approve applicable policy values.

Set SPRING_PROFILES_ACTIVE=prod in production; the default and prod profiles
require Secure, HttpOnly, SameSite=Strict session cookies. TLS must be
terminated at a trusted proxy. The optional dev profile disables only the
Secure cookie flag for local HTTP; it is unsafe for production. It still
requires explicit database and SMTP settings and an HTTPS action base URL.
The test classpath supplies an in-memory H2 database and mocked mail for tests;
it has no production credentials and must not be used as a deployment profile.
Never use example.invalid values for a real deployment.

Operation and API
-----------------
All routes below are same-origin. GET /api/v1/csrf creates/returns a CSRF
token (JSON fields token and headerName). Preserve the session cookie and send
the token in the named header on every POST, PUT, or DELETE, including
anonymous registration, login and token operations. Login invalidates the old
session; fetch a fresh CSRF token afterward. Logout invalidates the session.

POST /api/v1/accounts accepts {"email", "password", "role"}; role is BUYER or
SELLER. A 201 means a verification email was submitted to SMTP; the account
cannot sign in until verified. A duplicate normalized email returns 409 and a
delivery failure returns 503 with registration rolled back. Email is trimmed
and case-folded. The password is never returned. POST /api/v1/auth/login accepts
{"email","password"} and returns 204 or generic 401.

POST /api/v1/auth/resend-verification and /api/v1/auth/forgot-password accept
{"email"} and return the same generic 202 message for eligible and ineligible
accounts. 202 means only that the request was accepted for processing, not
that a message was sent; users should check spam, retry later or contact
support. A full bounded queue returns 503 independent of account existence.
Mail delivery runs asynchronously; a delivery failure rolls back issuance and
does not invalidate the prior token. Operators must alert on the generic
"Password reset request failed" and "Verification request failed" error logs
and monitor SMTP and queues externally; logs intentionally omit recipient,
exception text and token. Queue contents are in memory, not durable, and can
be lost on restart; there is no automatic retry. Provide appropriate rate
limits and abuse controls at the trusted edge before deployment.

Email links point to /account/verify.html#token=... or /account/reset.html#token=...
on the configured HTTPS host. The token is in the fragment, never a request
URL; the page removes it from browser history and requires an explicit submit.
GET never consumes it. Pages use no third-party resources and set a restrictive
content security policy and no-referrer policy. POST /api/v1/auth/verify accepts
{"token"}; POST /api/v1/auth/reset-password accepts {"token","password"}.
Invalid, expired, wrong-purpose and replayed tokens return 400 without an
account change. Tokens are random, hashed in storage, single-use, time-limited
and consumed under database locks. Reset invalidates all existing sessions on
their next request. Do not log request/response bodies, email messages, URL
fragments, credentials, or tokens in application, proxy, APM or mail logs.
TLS and trusted browser/host security remain essential.

GET /api/v1/me reads the authenticated user's profile and addresses. PUT
/api/v1/me replaces {"name","phone","marketingEmail","marketingEmailConsent"}.
The latter is specifically an optional marketing-email consent indication,
not legal terms, seller verification, or provider approval. It defaults false;
no legal basis, jurisdiction, consent text, retention period or marketing
delivery policy is assumed. The marketingEmail field is a non-essential
notification preference; both fields must be true before any future marketing
mail, subject to approved policy. POST /api/v1/me/addresses creates an address
with label, line1, optional line2, city, optional region and postalCode, and
country; PUT or DELETE /api/v1/me/addresses/{id} updates or removes only the
current account's address. No user-supplied account ID is accepted.

Account changes, authentication and token rejection produce audit records with
actor type, actor when known, action, target, time, result and a server-created
X-Correlation-ID, without credentials or profile contents. ANONYMOUS denotes
unverified requests, TOKEN denotes possession of an email token (not a logged
in session), and ACCOUNT denotes an authenticated session. Successful mutations
and audit records commit together. Restrict application database privileges to
INSERT and SELECT on account_audit (no UPDATE or DELETE), use a separate
migration owner, and configure approved retention and protected backups.
Failures other than login and token rejection are not comprehensively audited.

Release limitations
-------------------
This is an API plus email-action pages, not a complete account-management UI.
Account/profile APIs need a client. Sessions are held in memory; shared session
storage and deployment-wide revocation need validation for multi-node service.
No account suspension, MFA, legal consent evidence/versioning, email change,
notification delivery, durable outbox, abuse throttling or distributed tracing
is implemented. A successful SMTP submission is not proof of final delivery,
and an email can be delivered before the database transaction subsequently
fails, leaving an unusable link. The migration and concurrent token consumption
were tested with PostgreSQL 16 as well as H2; production topology and upgrades
still need validation. Real mail-provider delivery, privacy/legal review, rate
limiting, backup/restore, monitoring and deployment hardening are required
before production.
