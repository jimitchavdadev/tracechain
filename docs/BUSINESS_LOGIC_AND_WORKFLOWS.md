# Business Logic and Workflows — TraceChain: Product Traceability System (I06)

**Verification Status:** `IMPLEMENTED AND VERIFIED`

## 1. Core Domain Workflows
```mermaid
sequenceDiagram
    participant U as User
    participant FE as Frontend
    participant API as Backend API
    participant DB as Database
    U->>FE: Submit domain action / query
    FE->>API: HTTP Request (JSON)
    API->>API: Validate & compute domain rules
    API->>DB: Persist / Query state
    DB-->>API: Rows / Result
    API-->>FE: JSON Response
    FE-->>U: Updated UI state
```

## 2. Implemented Feature Summary
# TraceChain (`I06`) — Project Status

- **Status**: COMPLETED
- **Category**: 4. Industrial & Manufacturing Intelligence
- **Directory**: `I/tracechain`

## Implemented Features

- **Backend (`backend/`)**:
  - JPA entities (`MaterialLot`, `AuditEvent`) with PostgreSQL persistence and deterministic seed genealogy (`RAW-AL-100` -> `SUB-CNC-204` -> `FG-VALVE-900`).
  - REST endpoints (`/api/health`, `/api/trace/overview`, `/api/trace/lots`, `/api/trace/lookup/{lotCode}`, `/api/trace/recall/{lotCode}` with BFS downstream propagation).
- **Frontend (`frontend/`)**:
  - Next.js 15 dashboard (`src/app/page.tsx`) for lot genealogy inspection, QR/lot lookup, lot registration, recall simulation, and audit event logs.

## Verification

- Spring Boot JUnit integration test (`TraceChainApplicationTests`): passed against PostgreSQL (`15706`).
- Next.js production build (`next build`): passed.
- Playwright E2E (`e2e/tracechain.spec.ts`): 1/1 passed against live Spring Boot (`14306`) and Next.js (`13306`).

