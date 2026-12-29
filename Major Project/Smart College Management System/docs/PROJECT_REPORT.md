# Project Report — Smart College Management System

## 1. Abstract
Smart College Management System is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech track). Enterprise campus ERP with RBAC authentication, analytics, attendance risk alerts, and immutable audit logs. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: RBAC Auth & SHA-256 Hashing, Campus Fee & Risk Engine, Immutable Audit Trail, REST API + Dark Dashboard, Thread-Safe Persistence.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6011`.

## 4. Data Model (`CampusRecord`)
| Field Key | Label | Type |
|---|---|---|
| `recordCode` | Code | `text` |
| `name` | Student / Faculty Name | `text` |
| `department` | Department | `select:CSE,ECE,AI&DS,IT,MECH,MBA` |
| `roleType` | Role | `select:Student,Faculty,HOD,Mentor` |
| `attendance` | Attendance (%) | `number` |
| `score` | CGPA / Rating | `number` |
| `feeDue` | Fee Due (INR) | `number` |
| `status` | Status | `select:Active,At Risk,Graduated,On Leave` |

## 5. Domain Actions
- **`clear_fee` (Mark Fee Paid)**: Clears pending fee balance and logs audit entry
- **`flag_risk` (Flag At Risk)**: Flags record for mentor intervention

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
