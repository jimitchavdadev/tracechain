# Development and Setup — TraceChain: Product Traceability System (I06)

**Verification Status:** `IMPLEMENTED AND VERIFIED`

## 1. Environment Variables (`.env.example`)
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `POSTGRES_DB`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `SERVER_PORT`
- `WEB_PORT`
- `NEXT_PUBLIC_API_URL`

## 2. Setup Instructions (from `README.md`)
# TraceChain — Product Traceability System

TraceChain (`I06`) tracks material and batch genealogy from supplier intake through processing and finished goods, with supplier certificate references, checkpoint status, QR/lot lookup, BFS recall simulation, and immutable audit events.

## Technology Stack

- **Frontend**: Next.js 15, React 19, TypeScript, Playwright
- **Backend**: Spring Boot 3.4, Java 17, Spring Data JPA, JUnit 5
- **Database**: PostgreSQL 16

## Quick Start

1. Start PostgreSQL:
   ```bash
   cp .env.example .env
   docker compose -f docker-compose.yml -f docker-compose.host.yml up -d
   ```
2. Build and run Spring Boot backend (`http://127.0.0.1:14306`):
   ```bash
   cd backend
   ./mvnw -Dmaven.repo.local=/tmp/m2-repo test package
   java -jar target/tracechain-1.0.0.jar
   ```
3. Build and run Next.js frontend (`http://127.0.0.1:13306`):
   ```bash
   cd frontend && npm install && npm run build && npm run start
   ```

