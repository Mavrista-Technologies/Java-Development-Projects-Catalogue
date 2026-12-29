# Project Report — Bank Management System

## 1. Abstract
Bank Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (FinTech track). Core banking ledger with account CRUD, deposit, withdrawal, and balance validation. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Transactional Validation, Overdraft Protection Logic, Account State Machine, Java BigDecimal/Double Precision, RESTful Ledger API.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6002`.

## 4. Data Model (`Account`)
| Field Key | Label | Type |
|---|---|---|
| `accountNo` | Account No | `text` |
| `holderName` | Account Holder | `text` |
| `accountType` | Type | `select:Savings,Current,Fixed Deposit` |
| `branch` | Branch | `text` |
| `balance` | Balance (INR) | `number` |
| `phone` | Phone | `text` |
| `status` | Status | `select:Active,Frozen,Closed` |

## 5. Domain Actions
- **`deposit_5000` (+ Deposit ₹5,000)**: Credits ₹5,000 to account balance
- **`withdraw_2000` (- Withdraw ₹2,000)**: Debits ₹2,000 with overdraft protection

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
