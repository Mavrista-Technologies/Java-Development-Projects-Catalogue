# Project Report — Student Management System

## 1. Abstract
Student Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech track). Manage student records, GPA calculations, attendance tracking, and CSV exports. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Core Java OOP & Encapsulation, Collections & Stream Filtering, Embedded HTTP REST API, Thread-Safe Disk Persistence, CSV Report Export.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6001`.

## 4. Data Model (`Student`)
| Field Key | Label | Type |
|---|---|---|
| `rollNo` | Roll No | `text` |
| `name` | Full Name | `text` |
| `department` | Department | `select:CSE,ECE,IT,MECH,CIVIL` |
| `semester` | Semester | `number` |
| `attendance` | Attendance (%) | `number` |
| `gpa` | CGPA (0-10) | `number` |
| `email` | Email | `text` |
| `status` | Status | `select:Active,On Probation,Graduated` |

## 5. Domain Actions
- **`promote` (Promote Semester)**: Increments semester by 1 for selected student
- **`mark_probation` (Toggle Probation)**: Switches Active / On Probation status

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
