# Project Report — Intelligent Library Management System

## 1. Abstract
Intelligent Library Management System is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech track). Smart library platform with popularity analytics, automated reservation queue, overdue fines, and RBAC. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Circulation Demand Analytics, Automated Fine Engine, Genre Popularity Indexing, RBAC Librarian Console, Audit Logging.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6013`.

## 4. Data Model (`CatalogItem`)
| Field Key | Label | Type |
|---|---|---|
| `isbn` | ISBN | `text` |
| `title` | Title | `text` |
| `author` | Author | `text` |
| `genre` | Genre | `select:AI & ML,Java,Cloud,Systems,Science,Literature` |
| `copies` | Copies Free | `number` |
| `borrows` | Total Borrows | `number` |
| `daysOverdue` | Max Overdue Days | `number` |
| `status` | Status | `select:Available,Reserved,Overdue` |

## 5. Domain Actions
- **`borrow_copy` (Issue / Reserve)**: Issues copy and increments circulation counter
- **`return_clear` (Return & Clear Fine)**: Restores copy and resets overdue days

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
