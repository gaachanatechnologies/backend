# 👤 User Service

Identity, authentication, profiles, and verification workflow. Exposes user-facing and internal admin operations. Emits user-facing notifications (built-in) on verification outcomes—no standalone notification service.

## Responsibilities
- User registration, login, refresh tokens.
- Profile retrieval and updates (immutable email/role).
- Verification request lifecycle (UNVERIFIED → PENDING → VERIFIED).
- Role and account status management (`ACTIVE`/`INACTIVE`).
- Notification creation for verification decisions.

## Core Models (Schemas)
- **User**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "passwordHash": "bcrypt",
  "role": "BUYER|SUPPLIER|ADMIN",
  "firstName": "John",
  "lastName": "Doe",
  "companyName": "Acme Inc",
  "phoneNumber": "+2519xxxxxxxx",
  "address": { "country": "ET", "city": "Addis Ababa", "zone": "Bole", "woreda": "03", "street": "Africa Ave" },
  "verificationStatus": "UNVERIFIED|PENDING|VERIFIED",
  "status": "ACTIVE|INACTIVE",
  "createdAt": "ISO8601",
  "updatedAt": "ISO8601"
}
```
- **VerificationRequest** (conceptual): `{ "documents": [{ "type": "BUSINESS_LICENSE|TAX_ID|COMPANY_REGISTRATION|IDENTITY_DOCUMENT|BANK_STATEMENT|TRADE_REFERENCE", "url": "https://..." }], "status": "PENDING|VERIFIED|UNVERIFIED" }`
- **Notification (built-in)**: `{ "id": "uuid", "userId": "uuid", "message": "Your verification was approved", "type": "INFO|SUCCESS|WARNING|ERROR", "targetUrl": "/profile/verification", "read": false, "createdAt": "ISO8601" }`

## Authentication & Authorization
- JWT required for protected routes; gateway validates, service enforces ownership/role.
- `role` determines access; admins can act on other users for verification/status.
- Ownership: `/me` endpoints only affect the authenticated user.

## Endpoints (through API Gateway)
- `POST /api/v1/users/register` — create account. Body: `email`, `password`, `role`, names, company. Resp `201` with user summary.
- `POST /api/v1/users/login` — returns `{ token, refreshToken, user }`.
- `POST /api/v1/users/refresh-token` — returns new `{ token, refreshToken }`.
- `GET /api/v1/users/me` — returns full profile.
- `PUT /api/v1/users/me` — update profile (not email/role). Returns updated profile.
- `POST /api/v1/users/request-verification` — submit `documents[]`; moves to `PENDING`.
- `POST /api/v1/users/{id}/approve-verification` — **ADMIN**: sets `VERIFIED`; emits notification.
- `POST /api/v1/users/{id}/reject-verification` — **ADMIN**: sets `UNVERIFIED`; optional `reason`; emits notification.
- `PUT /api/v1/users/{id}/status` — **ADMIN**: set `ACTIVE|INACTIVE`.

## Validation Rules
- Email required, unique, valid format.
- Password: ≥ 8 chars (store hashed).
- Profile fields length/format sanity checks (e.g., names, phone).
- Verification request: at least one document; `type` in allowed list `{BUSINESS_LICENSE, TAX_ID, COMPANY_REGISTRATION, IDENTITY_DOCUMENT, BANK_STATEMENT, TRADE_REFERENCE}`; URLs must be valid.
- Cannot request verification if already `PENDING` or `VERIFIED`.
- Status guards: cannot deactivate already `INACTIVE` user without purpose; verification approvals only from `PENDING`.

## Notifications (Built-In)
- Events: verification approved/rejected; account status changes (optional).
- Delivered via `/api/v1/notifications` routes exposed by this service; immutable except `read` flag.

## Persistence
- Owns its MongoDB database; stores users and notifications. No cross-service DB sharing.

## Failure Modes & Mitigations
- **Duplicate email** → 400 with error envelope.
- **Invalid credentials** → 401.
- **Forbidden role/ownership** → 403 for admin-only actions on other users.
- **Token skew** → ensure NTP; reject expired tokens.

## Observability
- Expose `/actuator/health` for liveness/readiness.
- Log auth failures, verification transitions, and admin actions with user IDs.

## Setup and Deployment

### Prerequisites
- Java 17
- Maven 3.6+
- MongoDB

### Running the Service
1.  **Clone the repository:**
    ```bash
    git clone https://github.com/your-repo/madda-platform.git
    ```
2.  **Navigate to the `user-service` directory:**
    ```bash
    cd madda-platform/user-service
    ```
3.  **Build the project:**
    ```bash
    mvn clean install
    ```
4.  **Run the service:**
    ```bash
    java -jar target/user-service-0.0.1-SNAPSHOT.jar
    ```

### Environment Variables
The following environment variables are required to run the service:

| Variable | Description |
| --- | --- |
| `MONGO_URI` | The URI of the MongoDB database. |
| `JWT_SECRET` | The secret key for signing JWTs. |
| `EUREKA_URI` | The URI of the Eureka server. |

### Configuration
The service is configured using the `application.yml` file located in the `src/main/resources` directory. The following properties can be configured:

| Property | Description |
| --- | --- |
| `server.port` | The port on which the service will run. |
| `spring.data.mongodb.uri` | The URI of the MongoDB database. |
| `app.jwtSecret` | The secret key for signing JWTs. |
| `app.jwtExpirationInMs` | The expiration time for JWTs in milliseconds. |
| `eureka.client.serviceUrl.defaultZone` | The URI of the Eureka server. |
