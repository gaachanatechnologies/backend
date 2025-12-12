# 🔎 Service Discovery (Eureka)

Central registry for all backend services. Provides dynamic service registration, lookup, and health visibility so the API Gateway can route traffic without hardcoded addresses.

## Responsibilities
- Register all service instances (User, Admin, RFQ, Quotation, API Gateway).
- Expose registry for lookups by the gateway and peers.
- Evict unhealthy instances based on heartbeats.

## Runtime & Networking
- Default port: `8761`
- Base path: `/eureka`
- Access scope: internal network only (not exposed to clients).

## Key Behaviors
- **Registration**: services send `POST /eureka/apps/{appName}` with instance metadata (host, port, health URL).
- **Heartbeat**: services send `PUT /eureka/apps/{appName}/{instanceId}` at regular intervals; missed heartbeats trigger eviction.
- **Lookup**: clients (gateway) call `GET /eureka/apps/{appName}` to resolve healthy instances.

## Health & Monitoring
- Health endpoint per service (e.g., `/actuator/health`) is referenced in registration metadata.
- Eureka dashboard shows registered instances and their status.

## Configuration Notes
- Prefer DNS names over raw IPs for portability.
- Set `eureka.instance.preferIpAddress=false` when hostnames are resolvable.
- Tune eviction with `eureka.server.eviction-interval-timer-in-ms` for your environment.

## Failure Modes & Mitigations
- **Registry loss**: restart Eureka; stateless services re-register automatically.
- **Network partitions**: gateway should apply retries and sensible timeouts when resolving instances.
- **Clock skew**: ensure NTP; heartbeat timing depends on accurate clocks.
