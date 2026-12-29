# Project Report — Employee Management System

## 1. Abstract
Employee Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (HR Tech track). Employee directory with salary calculation, department tracking, and status updates. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Payroll & Appraisal Logic, Department Aggregation, Java Streams Grouping, Input Validation, CSV Workforce Export.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6004`.

## 4. Data Model (`Employee`)
| Field Key | Label | Type |
|---|---|---|
| `empCode` | Employee Code | `text` |
| `name` | Full Name | `text` |
| `department` | Department | `select:Engineering,Sales,HR,Finance,Operations` |
| `role` | Designation | `text` |
| `salary` | Monthly Salary (INR) | `number` |
| `experienceYrs` | Experience (Yrs) | `number` |
| `status` | Status | `select:Active,On Leave,Resigned` |

## 5. Domain Actions
- **`give_raise` (+10% Appraisal)**: Applies a 10% merit hike to monthly salary
- **`toggle_leave` (Toggle Leave)**: Toggles employee between Active and On Leave

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
