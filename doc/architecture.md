# 🏗️ Madda Platform — Architecture Overview (6-Service Topology)

This document gives developers a **clear, end-to-end map** of how the six services communicate and what each is responsible for. It is optimized for integration: every team can work independently while keeping contracts stable across services.

## 📦 Services in Scope
1. **Service Discovery (Eureka)** — dynamic registration and lookup.
2. **API Gateway** — single entry point, auth enforcement, routing.
3. **User Service** — identity, auth, roles, profiles, verification.
4. **Admin Service** — admin-facing controls, user oversight, platform governance.
5. **RFQ Service** — lifecycle of Requests for Quotation.
6. **Quotation Service** — supplier quotations and buyer decisions.

> Note: **Notifications are built-in** to the relevant services (User/RFQ/Quotation) and surfaced via their own endpoints—there is no standalone notification service.

## 🗺️ Runtime Topology
```mermaid
flowchart TD
    subgraph Client
        FE[Frontend / API Consumers]
    end
    subgraph Edge
        GW[API Gateway]
    end
    subgraph Core
        DISC[Eureka Service Discovery]
        USER[User Service]
        ADMIN[Admin Service]
        RFQ[RFQ Service]
        QUO[Quotation Service]
    end

    FE -- REST --> GW
    GW -- JWT validate & route --> USER
    GW -- JWT validate & route --> ADMIN
    GW -- JWT validate & route --> RFQ
    GW -- JWT validate & route --> QUO
    GW -- lookup --> DISC

    USER --- register/heartbeat --> DISC
    ADMIN --- register/heartbeat --> DISC
    RFQ --- register/heartbeat --> DISC
    QUO --- register/heartbeat --> DISC

    RFQ <--> QUO:::sync
    USER <--> ADMIN:::sync
    USER <--> RFQ:::sync
    USER <--> QUO:::sync

    classDef sync stroke-dasharray: 3 3;
```

## 🔐 Cross-Cutting Concerns
- **Authentication**: JWT checked at the gateway; downstream services trust validated identities (via propagated `Authorization: Bearer <jwt>`).
- **Authorization**: Role- and ownership-based rules enforced inside each service (see individual docs).
- **Service Discovery**: All services register with Eureka; gateway resolves service instances dynamically.
- **Database per Service**: Each service owns its MongoDB schema and does not share databases.
- **Notifications**: Created within User/RFQ/Quotation flows and exposed via their APIs; no separate service.

## 🔄 Communication Patterns
- **Sync HTTP** via the gateway for client traffic and between services when needed.
- **Error Envelope**: Standardized response body `{ status, data, message?, errors? }` across all services.
- **Pagination & Filtering**: `?page=1&size=10` plus domain-specific filters.

## 🧭 Service Contracts at a Glance
- **Service Discovery**: provides registry endpoints for registration/heartbeat/lookup used by gateway and peers.
- **API Gateway**: exposes public routes, validates JWT, forwards to discovered services, applies coarse RBAC.
- **User Service**: user CRUD, auth (login/refresh), profile updates, verification workflow; emits notifications for verification decisions.
- **Admin Service**: admin authentication, user governance (status/verification oversight), platform settings; consumes User Service for subject data.
- **RFQ Service**: create/publish/close RFQs, enforce ownership and file rules; notifies relevant parties on publish/close.
- **Quotation Service**: submit/accept/reject quotations with supplier/buyer constraints; notifies supplier/buyer on status changes.

For endpoint-level detail and validation, see each service document.
