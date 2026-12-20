# Codebase Guide — TraceChain: Product Traceability System (I06)

**Verification Status:** `IMPLEMENTED AND VERIFIED`

## 1. Directory & File Inventory
Total tracked source/config files (excluding `node_modules`, `.next`, `.git`, build caches): **29**

```text
.env
.env.example
.gitignore
CHANGELOG.md
PROJECT_STATUS.md
README.md
TESTING.md
docker-compose.host.yml
docker-compose.yml
backend/mvnw
backend/pom.xml
backend/.mvn/wrapper/maven-wrapper.properties
backend/src/main/java/com/allstack/tracechain/AuditEvent.java
backend/src/main/java/com/allstack/tracechain/AuditEventRepository.java
backend/src/main/java/com/allstack/tracechain/LotRepository.java
backend/src/main/java/com/allstack/tracechain/MaterialLot.java
backend/src/main/java/com/allstack/tracechain/TraceChainApplication.java
backend/src/main/java/com/allstack/tracechain/TraceChainController.java
backend/src/main/resources/application.properties
backend/src/test/java/com/allstack/tracechain/TraceChainApplicationTests.java
frontend/next-env.d.ts
frontend/next.config.ts
frontend/package-lock.json
frontend/package.json
frontend/playwright.config.ts
frontend/tsconfig.json
frontend/e2e/tracechain.spec.ts
frontend/src/app/layout.tsx
frontend/src/app/page.tsx
```

## 2. Entry Points & Key Files
- **Frontend entry/pages:**
- `frontend/src/app/page.tsx`
- **Test suites:**
- `frontend/e2e/tracechain.spec.ts`

## 3. Dependency Management
- **Backend packages:** spring-boot/java
- **Frontend packages:** @playwright/test, @types/node, @types/react, @types/react-dom, next, react, react-dom, typescript
