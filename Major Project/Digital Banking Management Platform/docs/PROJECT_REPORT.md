# Project Report — Digital Banking Management Platform

## 1. Abstract
Digital Banking Management Platform is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (FinTech track). Core digital banking platform featuring fraud scoring, loan risk flags, RBAC auth, and transaction audit trails. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Fraud Risk Rule Engine, Loan Exposure Monitoring, SHA-256 Auth & Session Tokens, Immutable Audit Log, CSV Compliance Export.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6012`.

## 4. Data Model (`BankAccount`)
| Field Key | Label | Type |
|---|---|---|
| `accountNo` | Account No | `text` |
| `holderName` | Customer Name | `text` |
| `tier` | Account Tier | `select:Platinum,Gold,Savings,Corporate` |
| `balance` | Balance (INR) | `number` |
| `loanAmount` | Active Loan (INR) | `number` |
| `riskScore` | Fraud Risk (0-100) | `number` |
| `status` | Status | `select:Verified,Review,Frozen` |

## 5. Domain Actions
- **`deposit_10k` (+ Credit ₹10,000)**: Credits ₹10,000 and records audit event
- **`freeze_toggle` (Freeze / Unfreeze)**: Toggles account lock for fraud control

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
