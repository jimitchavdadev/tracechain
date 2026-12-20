# TraceChain — Testing Guide

## Backend Integration Tests (JUnit 5)

```bash
cd backend
./mvnw -Dmaven.repo.local=/tmp/m2-repo test
```

## Frontend Build & Playwright E2E

```bash
cd frontend
npm run build
npx playwright test --reporter=list
```

Verified result: `1 passed (1.9s)`.
