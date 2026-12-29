# Java Development College Project Catalog — Master Completion Tracker

All **16 sellable Java projects** (8 Mini Projects + 8 Major Capstone Projects) are implemented using **pure JDK 17+/23** (`com.sun.net.httpserver.HttpServer`, thread-safe TSV persistence, zero-dependency JSON codec, offline responsive HTML/CSS/JS UI), with `pom.xml`, `run.bat`, `test.bat`, `README.md`, automated `SmokeTest.java`, and complete `docs/` packs (`PROJECT_REPORT.md`, `ARCHITECTURE.md`, `PPT_OUTLINE.md`, `VIVA_QA.md`).

## Tech Stack
- **Mini Projects (Ports `6001–6008`)**: Java (JDK 23), embedded HTTP REST API, layered OOP (`App` / `DomainService` / `DataStore` / `JsonUtil`), file-backed persistence (`data/records.tsv`), CSV export, clean offline light-mode web UI.
- **Major Projects (Ports `6011–6018`)**: Java (JDK 23), embedded HTTP REST API, SHA-256 RBAC authentication (`admin` / `admin123`, `operator` / `ops123`), immutable append-only audit trail (`data/audit.tsv`), domain analytics & risk/alert rules, CSV export, sleek offline dark-mode dashboard UI.

## Completion Matrix (16 Projects)

| # | Track | Mini Project | Port | Major Project | Port |
|---|---|---|---|---|---|
| 1 | EdTech | Student Management System | `6001` | Smart College Management System | `6011` |
| 2 | FinTech | Bank Management System | `6002` | Digital Banking Management Platform | `6012` |
| 3 | EdTech | Library Management System | `6003` | Intelligent Library Management System | `6013` |
| 4 | HR Tech | Employee Management System | `6004` | Enterprise HR Management System | `6014` |
| 5 | E-Commerce | Online Bookstore | `6005` | Full-Stack Online Bookstore | `6015` |
| 6 | Healthcare | Hospital Management System | `6006` | Smart Hospital Management Platform | `6016` |
| 7 | EdTech / Security | Online Examination System | `6007` | Secure Online Examination and Assessment Platform | `6017` |
| 8 | Supply Chain | Inventory Management System | `6008` | Enterprise Inventory and Supply Chain Management Platform | `6018` |

## How Any Student Runs a Project
1. Open the project folder.
2. Double-click **`run.bat`** — compiles with JDK into `out/`, starts the server on its assigned port, and opens the browser automatically!
3. Double-click **`test.bat`** anytime to run the automated Java end-to-end smoke test (`SmokeTest.java`).
4. Import `pom.xml` in IntelliJ IDEA / Eclipse if preferred.

*Zero external JAR downloads, zero CDN dependencies, and zero database installation required.*
