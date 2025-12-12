# 🚪 API Gateway

Single entry point for all client traffic. Validates JWTs, enforces coarse-grained access, and routes requests to downstream services registered in Service Discovery.

## Responsibilities
- **Auth enforcement**: Validate `Authorization: Bearer <jwt>` before routing protected routes.
- **Routing**: Forward requests to User, Admin, RFQ, Quotation services using Eureka lookups.
- **Cross-cutting filters**: Standard error envelope, request logging, CORS, rate limiting (if enabled).
- **Security headers**: Apply sensible defaults (HSTS, X-Content-Type-Options, X-Frame-Options).

## Runtime & Networking
- Suggested port: `8080` (public-facing).
- Resolves backends via Service Discovery; no hardcoded service hosts.
- TLS termination recommended at the gateway or an upstream load balancer.

## Routing Map (Examples)
- `POST /api/v1/users/**` → **User Service**
- `POST /api/v1/admin/**` → **Admin Service**
- `POST|GET|PUT|DELETE /api/v1/rfqs/**` → **RFQ Service**
- `POST|GET|PUT /api/v1/quotations/**` → **Quotation Service**

## Authentication & Authorization
- JWT validation occurs here; invalid/missing tokens are rejected with `401`.
- Basic role hints can be enforced at the gateway (optional); fine-grained checks happen in downstream services.
- Propagates the original `Authorization` header to services for ownership/role checks.

## Failure Modes & Mitigations
- **Eureka unreachable**: use retries/backoff; serve friendly `503`.
- **Downstream timeout**: apply per-route timeouts and circuit breaking; surface consistent error envelope.
- **JWT skew**: ensure clock sync (NTP) across services.

## Observability
- Request/response logging with correlation IDs.
- Metrics per route: latency, 4xx/5xx rates.
- Health: `/actuator/health` (if Spring Cloud Gateway) for probes.
