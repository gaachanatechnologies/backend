# 🛡️ Admin Service

Admin-facing controls for governance across the platform. Handles admin authentication, user oversight, verification decisions, and system-level visibility. Emits notifications to users for verification decisions—no standalone notification service required.

## Responsibilities
- Admin auth (login/refresh) and session management.
- Review and decide on user verification requests (approve/reject).
- Manage user account status (`ACTIVE`/`INACTIVE`) for enforcement actions.
- View/search users with filters (status, verificationStatus, role).
- (Optional) Access to operational dashboards/metrics proxied from other services.

## Core Models (Schemas)
- **AdminUser**
```json
{
  "id": "uuid",
  "email": "admin@example.com",
  "passwordHash": "bcrypt",
  "role": "ADMIN",
  "firstName": "Ada",
  "lastName": "Lovelace",
  "createdAt": "ISO8601",
  "updatedAt": "ISO8601"
}
```
- **UserSummary (from User Service)**
```json
{
  "id": "uuid",
  "email": "user@example.com",
  "role": "BUYER|SUPPLIER|ADMIN",
  "firstName": "John",
  "lastName": "Doe",
  "companyName": "Acme Inc",
  "verificationStatus": "UNVERIFIED|PENDING|VERIFIED",
  "status": "ACTIVE|INACTIVE",
  "createdAt": "ISO8601"
}
```
- **Notification (built-in, created in User Service)**: `{ "id": "uuid", "userId": "uuid", "message": "Verification approved", "type": "INFO|SUCCESS|WARNING|ERROR", "targetUrl": "/users/{id}", "read": false, "createdAt": "ISO8601" }`

## Authentication & Authorization
- JWT-based; gateway validates tokens. Only `ADMIN` role can access these routes.
- Actions affecting another user require explicit admin role; fine-grained checks live here.

## Endpoints (through API Gateway)
- `POST /api/v1/admin/login` — body: `{ email, password }`; returns `{ token, refreshToken, admin }`.
- `POST /api/v1/admin/refresh-token` — body: `{ refreshToken }`; returns `{ token, refreshToken }`.
- `GET /api/v1/admin/users` — query: `role?`, `status?`, `verificationStatus?`, `page`, `size`; returns paginated `UserSummary[]`.
- `GET /api/v1/admin/users/{id}` — returns `UserSummary` + verification details.
- `POST /api/v1/admin/users/{id}/approve-verification` — transitions target user `PENDING → VERIFIED`; emits notification.
- `POST /api/v1/admin/users/{id}/reject-verification` — body `{ reason? }`; transitions `PENDING → UNVERIFIED`; emits notification.
- `PUT /api/v1/admin/users/{id}/status` — body `{ status: ACTIVE|INACTIVE }`; suspends or reactivates account.

## Validation Rules
- Login: valid email, password required.
- Verification decisions: target user must be `PENDING`; rejecting can include `reason` (≤ 500 chars recommended).
- Status change: only `ACTIVE|INACTIVE`; prevent self-deactivation (recommended guard); id must exist.

## Interactions
- **User Service**: source of truth for user data and verification state; this service delegates mutations and projections.
- **Notifications**: decisions trigger notification creation within User Service; no separate service.
- **Gateway**: enforces JWT and routing; admin routes isolated from general user routes.

## Failure Modes & Mitigations
- **Forbidden**: non-admin tokens → 403.
- **Stale state**: approving already-verified user → 400 with clear message.
- **Downstream unavailability (User Service)**: return 503 with retriable guidance; log correlation IDs.

## Observability
- Admin audit logging: who approved/rejected/changed status and when.
- Health endpoint exposed via `/actuator/health`; include readiness for dependencies (User Service reachability).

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
2.  **Navigate to the `admin-service` directory:**
    ```bash
    cd madda-platform/admin-service
    ```
3.  **Build the project:**
    ```bash
    mvn clean install
    ```
4.  **Run the service:**
    ```bash
    java -jar target/admin-service-0.0.1-SNAPSHOT.jar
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
