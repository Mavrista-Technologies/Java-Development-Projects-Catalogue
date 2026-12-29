# Project Report — Enterprise HR Management System

## 1. Abstract
Enterprise HR Management System is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (HR Tech track). Enterprise HRMS with payroll runs, leave approval workflows, performance scoring, and RBAC audit trails. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Leave Approval State Machine, Performance-Linked Payroll, Workforce Analytics, Role-Based Access Control, Audit Compliance Log.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6014`.

## 4. Data Model (`EmployeeProfile`)
| Field Key | Label | Type |
|---|---|---|
| `empId` | Emp ID | `text` |
| `name` | Full Name | `text` |
| `department` | Department | `select:Platform,AI Lab,Sales,HR,Finance,Security` |
| `role` | Designation | `text` |
| `salary` | CTC / Month (INR) | `number` |
| `perfScore` | Perf Score (1-10) | `number` |
| `leaveDays` | Pending Leave Days | `number` |
| `status` | Status | `select:Active,Leave Pending,On Leave` |

## 5. Domain Actions
- **`approve_leave` (Approve Leave)**: Approves pending leave and logs HR audit
- **`merit_bump` (+8% Merit Hike)**: Applies performance-linked compensation increase

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
