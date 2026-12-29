# Library Management System

**Tier:** Mini Project | **Track:** EdTech | **Default Port:** `6003` | **Stack:** Pure Java (JDK 17+/23), Embedded HTTP REST API, File-Backed TSV Persistence, Offline Responsive HTML/CSS/JS

> Track book inventory, ISBN catalog, issue/return cycles, and automatic late fines.

## Key Concepts Demonstrated
- ISBN Catalog Management
- Issue/Return Workflow
- Overdue Fine Calculation
- Availability State Control
- Search & Category Filtering

## Quick Start (Windows — Zero External Downloads)
1. Double-click **`run.bat`** — compiles into `out/`, starts the server on `http://127.0.0.1:6003`, and opens your browser automatically.
2. Run **`test.bat`** anytime to execute the automated Java end-to-end smoke test (`SmokeTest.java`).

## Project Structure
```
src/main/java/com/mavrista/library/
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
