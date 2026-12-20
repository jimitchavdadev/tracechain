# System Architecture — TraceChain: Product Traceability System (I06)

**Verification Status:** `IMPLEMENTED AND VERIFIED`

## 1. Architectural Style
TraceChain: Product Traceability System follows a decoupled client-server architecture with a dedicated API backend, persistent datastore(s), and an interactive frontend client.

## 2. High-Level Architecture Diagram
```mermaid
flowchart LR
    User["User / Operator"] --> UI["Frontend Client (@playwright/test, @types/node, @types/react)"]
    UI -->|HTTP / JSON| API["Backend Service (spring-boot/java)"]
    API --> DB["Data Store (postgres:16-alpine)"]
```

## 3. Component Responsibilities
- **Frontend:** Located in `frontend/src/app/page.tsx`, handles user workflows, forms, and live API state rendering.
- **Backend API:** Exposes REST/HTTP endpoints (5 detected) and executes domain logic.
- **Database & Infrastructure:** Provisioned via `docker-compose.yml` (postgres:16-alpine).

## 4. Error Handling & Recovery
- Input validation errors return HTTP `400` / `422` JSON responses.
- Database schema initialization is idempotent on startup or migration execution.
