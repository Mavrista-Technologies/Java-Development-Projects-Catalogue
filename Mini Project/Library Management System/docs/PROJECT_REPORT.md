# Project Report — Library Management System

## 1. Abstract
Library Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech track). Track book inventory, ISBN catalog, issue/return cycles, and automatic late fines. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: ISBN Catalog Management, Issue/Return Workflow, Overdue Fine Calculation, Availability State Control, Search & Category Filtering.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6003`.

## 4. Data Model (`Book`)
| Field Key | Label | Type |
|---|---|---|
| `isbn` | ISBN | `text` |
| `title` | Book Title | `text` |
| `author` | Author | `text` |
| `category` | Category | `select:CS,Mathematics,Fiction,Management,Science` |
| `copies` | Available Copies | `number` |
| `daysOverdue` | Days Overdue | `number` |
| `status` | Status | `select:Available,Issued,Reserved` |

## 5. Domain Actions
- **`issue_book` (Issue Copy)**: Decrements available copy and marks Issued
- **`return_book` (Return Copy)**: Increments available copy and clears overdue days

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
