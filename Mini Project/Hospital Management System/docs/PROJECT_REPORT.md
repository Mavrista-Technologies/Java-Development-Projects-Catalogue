# Project Report — Hospital Management System

## 1. Abstract
Hospital Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (Healthcare track). Patient admissions, doctor assignment, triage priority, and ward bed management. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Patient Triage Priority, Doctor-Ward Allocation, Admission Lifecycle State, Healthcare Data Privacy Basics, Real-Time Queue Filtering.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6006`.

## 4. Data Model (`Patient`)
| Field Key | Label | Type |
|---|---|---|
| `patientId` | Patient ID | `text` |
| `name` | Patient Name | `text` |
| `age` | Age | `number` |
| `department` | Department | `select:Cardiology,Neurology,Orthopedics,Pediatrics,General` |
| `doctor` | Assigned Doctor | `text` |
| `wardNo` | Ward/Bed | `text` |
| `priority` | Priority | `select:Normal,Urgent,Critical` |
| `status` | Status | `select:Admitted,OPD,Discharged` |

## 5. Domain Actions
- **`discharge` (Discharge Patient)**: Marks patient Discharged and lowers priority
- **`escalate` (Escalate Triage)**: Escalates priority to Critical

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
