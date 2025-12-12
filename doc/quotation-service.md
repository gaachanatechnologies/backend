# 💬 Quotation Service

Handles supplier quotations for RFQs and buyer acceptance/rejection. Emits notifications (built-in) to keep buyers and suppliers informed—no separate notification service is required.

## Responsibilities
- Submit quotations for eligible RFQs.
- Enforce supplier role and one-quote-per-RFQ per supplier.
- Validate RFQ status (`PUBLISHED`) and deadline before accepting quotes.
- Allow buyers (RFQ owners) to accept or reject quotations.
- Update quotation status and deliver notifications on decisions.

## Core Models (Schemas)
- **Quotation**
```json
{
  "id": "uuid",
  "rfqId": "uuid",
  "supplierId": "uuid",
  "quotedPrice": "480000.00",
  "currency": "ETB",
  "deliveryDate": "2024-12-20",
  "notes": "Includes transport to warehouse.",
  "status": "SUBMITTED|ACCEPTED|REJECTED",
  "createdAt": "ISO8601",
  "updatedAt": "ISO8601"
}
```
- **Notification (built-in)**: `{ "id": "uuid", "userId": "uuid", "message": "Your quotation was accepted", "type": "INFO|SUCCESS|WARNING|ERROR", "targetUrl": "/rfqs/{rfqId}/quotations/{id}", "read": false, "createdAt": "ISO8601" }`

## Authentication & Authorization
- JWT required; gateway validates, service enforces roles/ownership.
- Only `SUPPLIER` can submit quotations.
- Only the RFQ owner (buyer) can accept or reject quotations tied to their RFQ.

## Endpoints (through API Gateway)
- `POST /api/v1/quotations` — submit quotation. Body: `{ rfqId, quotedPrice, currency, deliveryDate, notes? }`. Preconditions: RFQ exists, `PUBLISHED`, deadline not passed, supplier has not already quoted. Resp `201` with quotation in `SUBMITTED`.
- `GET /api/v1/quotations/{id}` — returns quotation detail.
- `GET /api/v1/quotations?rfqId={rfqId}` — paginated list of quotations for an RFQ.
- `PUT /api/v1/quotations/{id}/accept` — buyer (RFQ owner) accepts; status `SUBMITTED → ACCEPTED`; returns confirmation and supplier contact if stored.
- `PUT /api/v1/quotations/{id}/reject` — buyer (RFQ owner) rejects; status `SUBMITTED → REJECTED`; body `{ reason? }`.

## Validation Rules
- `quotedPrice` > 0; `currency` required.
- `deliveryDate` on/after RFQ creation date.
- `notes` optional, recommended ≤ 500 chars.
- Duplicate submissions by the same supplier for the same RFQ are rejected (`409`/`400` with clear message).
- State guards: accept/reject only from `SUBMITTED`.
- RFQ must be `PUBLISHED` and before `deadline` at submission time.

## Interactions
- **RFQ Service**: validates RFQ existence/status/deadline before submission; uses RFQ ownership to gate accept/reject.
- **User Service**: JWT role/identity source; may supply supplier contact details when a quote is accepted.
- **Notifications (built-in)**: create notifications for supplier (quote accepted/rejected) and optionally buyer (submission confirmations).

## Failure Modes & Mitigations
- **RFQ not eligible** (not published, deadline passed) → 400.
- **Role violation** (non-supplier submit, non-owner accept/reject) → 403.
- **Duplicate quote** → 409/400.
- **Stale status** (accepting already accepted/rejected) → 400 with clear message.
- **RFQ not found** → 404.

## Observability
- Health at `/actuator/health`.
- Log submissions and status transitions with `rfqId`, `supplierId`, and `buyerId`.
- Metrics: submission rate, acceptance/rejection counts, duplicate-attempt rate.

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
2.  **Navigate to the `quotation-service` directory:**
    ```bash
    cd madda-platform/quotation-service
    ```
3.  **Build the project:**
    ```bash
    mvn clean install
    ```
4.  **Run the service:**
    ```bash
    java -jar target/quotation-service-0.0.1-SNAPSHOT.jar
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
