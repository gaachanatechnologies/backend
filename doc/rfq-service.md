# 📄 RFQ Service

Manages the lifecycle of Requests for Quotation (RFQs): creation, publication, browsing, updates, and closure. Emits notifications (built-in) to inform buyers/suppliers when RFQs are published or closed—no standalone notification service.

## Responsibilities
- Create, update, delete RFQs while in `DRAFT`.
- Publish RFQs (`DRAFT → PUBLISHED`) and close them (`PUBLISHED → CLOSED`).
- Validate attachments (type/size) and required commercial fields.
- List/filter open RFQs with pagination.
- Enforce ownership: only the RFQ owner (buyer) can mutate their RFQs.
- Generate notifications on publish/close events for interested parties.

## Core Models (Schemas)
- **RFQ**
```json
{
  "id": "uuid",
  "buyerId": "uuid",
  "title": "500kg Coffee Beans",
  "description": "Grade 1 Yirgacheffe coffee beans.",
  "category": "Agriculture",
  "subCategory": "Coffee Beans",
  "estimatedBudget": "500000.00",
  "currency": "ETB",
  "quantity": 500,
  "unit": "KG",
  "deadline": "2024-12-31T23:59:59Z",
  "attachments": [{ "fileId": "file1", "url": "https://..." }],
  "status": "DRAFT|PUBLISHED|CLOSED",
  "createdAt": "ISO8601",
  "updatedAt": "ISO8601"
}
```
- **Notification (built-in)**: `{ "id": "uuid", "userId": "uuid", "message": "RFQ published", "type": "INFO|SUCCESS|WARNING|ERROR", "targetUrl": "/rfqs/{id}", "read": false, "createdAt": "ISO8601" }`

## Authentication & Authorization
- JWT required; gateway validates, service enforces ownership.
- Only buyers can create/manage their RFQs.
- Only the RFQ owner can publish, update, delete (in `DRAFT`), or close (in `PUBLISHED`).

## Endpoints (through API Gateway)
- `POST /api/v1/rfqs` — body: RFQ draft; returns `201` with RFQ in `DRAFT`.
- `GET /api/v1/rfqs/open` — query filters: `status`, `category`, `subCategory`, `deadline`, `budgetRange`, `search`, `page`, `size`; returns paginated list.
- `GET /api/v1/rfqs/{id}` — returns RFQ detail.
- `PUT /api/v1/rfqs/{id}` — update RFQ **only in `DRAFT`** and by owner; returns updated RFQ.
- `DELETE /api/v1/rfqs/{id}` — delete RFQ **only in `DRAFT`** and by owner.
- `POST /api/v1/rfqs/{id}/publish` — owner only; transitions `DRAFT → PUBLISHED`; emits notifications.
- `POST /api/v1/rfqs/{id}/close` — owner only; requires `PUBLISHED`; transitions `PUBLISHED → CLOSED`; emits notifications.

## Validation Rules
- `title` required, ≤ 100 chars.
- `description` required, ≤ 1000 chars.
- `estimatedBudget` > 0.
- `deadline` must be in the future on create/update.
- `category`/`subCategory` optional; may be omitted or `null`.
- `attachments`: each entry must include both `fileId` and `url`; allowed types **PDF, DOC, DOCX, XLS, XLSX, PNG, JPG, JPEG**; max size **10 MB** per file (validated by storage policy).
- State guards: updates/deletes only in `DRAFT`; publish only from `DRAFT`; close only from `PUBLISHED`.
- Deadline guard enforced on create/update/publish.

## Interactions
- **Quotation Service**: accepts quotations only when RFQ is `PUBLISHED` and not past deadline; RFQ existence/status checked here.
- **User Service**: buyer identity/role verified via JWT; may enrich notifications to buyer.
- **Notifications (built-in)**: on publish/close, create notification records tied to users.

## Failure Modes & Mitigations
- **Ownership violation** → 403.
- **Invalid state transition** (e.g., publish when already `PUBLISHED`) → 400 with clear message.
- **Deadline passed** when creating/updating/publishing → 400.
- **Attachment policy violation** → 400 with specific errors.

## Observability
- Health at `/actuator/health`.
- Log state transitions and owner IDs for audit.
- Metrics: counts of RFQs per status, publish/close rates, validation failures.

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
2.  **Navigate to the `rfq-service` directory:**
    ```bash
    cd madda-platform/rfq-service
    ```
3.  **Build the project:**
    ```bash
    mvn clean install
    ```
4.  **Run the service:**
    ```bash
    java -jar target/rfq-service-0.0.1-SNAPSHOT.jar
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
