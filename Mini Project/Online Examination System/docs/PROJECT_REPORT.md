# Project Report — Online Examination System

## 1. Abstract
Online Examination System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (EdTech track). Manage exam question bank, difficulty levels, marks weightage, and auto-grading. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Question Bank Management, Auto-Grading Blueprint, Difficulty Tagging, Subject-Wise Marks Aggregation, Assessment Workflow API.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6007`.

## 4. Data Model (`Question`)
| Field Key | Label | Type |
|---|---|---|
| `qCode` | Question Code | `text` |
| `subject` | Subject | `select:Core Java,DSA,DBMS,OS,Networks` |
| `prompt` | Question | `text` |
| `answer` | Correct Answer | `text` |
| `marks` | Marks | `number` |
| `difficulty` | Difficulty | `select:Easy,Medium,Hard` |
| `status` | Status | `select:Published,Draft,Archived` |

## 5. Domain Actions
- **`publish` (Publish Question)**: Moves question to Published bank
- **`add_bonus` (+1 Mark Weight)**: Increases question mark value by 1

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
