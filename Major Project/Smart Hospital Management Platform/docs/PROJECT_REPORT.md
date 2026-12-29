# Project Report — Smart Hospital Management Platform

## 1. Abstract
Smart Hospital Management Platform is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (Healthcare track). Multi-department hospital platform with triage scoring, billing invoices, bed occupancy tracking, and RBAC. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Severity-Based Triage Queue, Invoice & Billing Ledger, Bed Occupancy Tracking, RBAC Clinical Access, HIPAA-Inspired Audit Log.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6016`.

## 4. Data Model (`ClinicalCase`)
| Field Key | Label | Type |
|---|---|---|
| `caseId` | Case ID | `text` |
| `patientName` | Patient Name | `text` |
| `department` | Department | `select:Cardiology,ICU,Neurology,Orthopedics,Emergency` |
| `doctor` | Attending Doctor | `text` |
| `billAmount` | Invoice (INR) | `number` |
| `severity` | Severity (1-10) | `number` |
| `ward` | Bed / Ward | `text` |
| `status` | Status | `select:Critical,Admitted,Recovery,Discharged` |

## 5. Domain Actions
- **`discharge_case` (Discharge & Close)**: Marks case Discharged and reduces severity
- **`add_charge` (+ Add Lab Charge ₹2,500)**: Appends diagnostic charge to invoice

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
