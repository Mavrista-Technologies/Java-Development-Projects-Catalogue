# Digital Banking Management Platform

**Tier:** Major Project | **Track:** FinTech | **Default Port:** `6012` | **Stack:** Pure Java (JDK 17+/23), Embedded HTTP REST API, File-Backed TSV Persistence, Offline Responsive HTML/CSS/JS

> Core digital banking platform featuring fraud scoring, loan risk flags, RBAC auth, and transaction audit trails.

## Key Concepts Demonstrated
- Fraud Risk Rule Engine
- Loan Exposure Monitoring
- SHA-256 Auth & Session Tokens
- Immutable Audit Log
- CSV Compliance Export

- **Demo Login (Major Project RBAC):** `admin` / `admin123` (or `operator` / `ops123`)

## Quick Start (Windows — Zero External Downloads)
1. Double-click **`run.bat`** — compiles into `out/`, starts the server on `http://127.0.0.1:6012`, and opens your browser automatically.
2. Run **`test.bat`** anytime to execute the automated Java end-to-end smoke test (`SmokeTest.java`).

## Project Structure
```
src/main/java/com/mavrista/digitalbank/
  App.java            # Embedded HttpServer & REST API
  DomainService.java  # Business rules, KPIs, actions, RBAC auth
  DataStore.java      # Thread-safe persistence (data/records.tsv, audit.tsv)
  JsonUtil.java       # Zero-dependency JSON serializer/parser
  SmokeTest.java      # Automated end-to-end verification suite
src/main/resources/static/
  index.html / styles.css / app.js   # Offline web dashboard UI
docs/
  PROJECT_REPORT.md | ARCHITECTURE.md | PPT_OUTLINE.md | VIVA_QA.md
pom.xml               # Maven project descriptor (IntelliJ/Eclipse ready)
```

## REST API Endpoints
- `GET /api/health` — Runtime health & JDK version
- `GET /api/summary` — KPI metrics, alert counts & status breakdown
- `GET /api/records?q=` — List or search records
- `POST /api/records` — Create record
- `PUT /api/records/{id}` — Update record
- `DELETE /api/records/{id}` — Delete record
- `POST /api/action` — Execute domain workflow action
- `GET /api/audit` — View immutable audit trail
- `GET /api/export` — Download CSV report
