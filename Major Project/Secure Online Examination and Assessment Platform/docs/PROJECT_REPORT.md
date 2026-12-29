# Project Report — Secure Online Examination and Assessment Platform

## 1. Abstract
Secure Online Examination and Assessment Platform is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech / Security track). Secure assessment platform with integrity flags, tab-switch violation counters, percentile scoring, and RBAC. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Proctoring Violation Rules, SHA-256 Session Security, Assessment Integrity Audit, Percentile Analytics, Automated Grading Engine.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6017`.

## 4. Data Model (`ExamAttempt`)
| Field Key | Label | Type |
|---|---|---|
| `attemptId` | Attempt ID | `text` |
| `candidate` | Candidate Name | `text` |
| `examTitle` | Assessment | `select:Core Java Pro,System Design,DBMS Mastery,Cybersecurity,DSA` |
| `score` | Score (%) | `number` |
| `violations` | Tab Violations | `number` |
| `durationMin` | Time (min) | `number` |
| `status` | Integrity Status | `select:Verified,Flagged,Disqualified` |

## 5. Domain Actions
- **`log_violation` (+ Log Tab Switch)**: Increments violation count & auto-flags >2
- **`verify_attempt` (Mark Verified)**: Clears proctor review and verifies score

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
