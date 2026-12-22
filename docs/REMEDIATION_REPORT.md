# Remediation Report — TraceChain (I06) — Product Genealogy & Recall Traceability

## Defects Addressed
- **DEF-TC-01 (P1):** Duplicate lot_code threw unhandled DataIntegrityViolationException (HTTP 500) -> **FIXED**: Added pre-check returning 409 CONFLICT and 400 for empty required fields.
- **DEF-TC-02 (P1):** Recall endpoint was non-transactional and returned 200 for nonexistent lots -> **FIXED**: Added @Transactional and 404 NOT_FOUND on missing lotCode.
- **DEF-TC-03 (P2):** AuditEvent.payloadSummary defaulted to VARCHAR(255) risking truncation crash on recalls -> **FIXED**: Expanded column length to 2000.
- **DEF-TC-04 (P2):** Tablet and mobile horizontal overflow in Next.js UI; wildcard CORS -> **FIXED**: Used auto-fit responsive grid and restricted CORS origins.

## Regression Verification
- Spring Boot JUnit: 2/2 passed; next build: passed; Playwright E2E: passed (0 console errors, 0 failed requests, 0 overflow).
