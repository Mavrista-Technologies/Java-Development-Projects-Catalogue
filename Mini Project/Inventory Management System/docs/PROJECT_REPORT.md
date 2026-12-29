# Project Report — Inventory Management System

## 1. Abstract
Inventory Management System is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (Supply Chain track). SKU stock tracking, stock-in/stock-out operations, reorder alerts, and valuation. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Stock Movement Ledger, Reorder Threshold Alerts, Inventory Valuation, Automated Status Updates, Thread-Safe Stock Counters.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6008`.

## 4. Data Model (`Item`)
| Field Key | Label | Type |
|---|---|---|
| `sku` | SKU | `text` |
| `name` | Item Name | `text` |
| `category` | Category | `select:Electronics,Hardware,Packaging,Raw Material,Consumables` |
| `quantity` | Quantity | `number` |
| `reorderLevel` | Reorder Level | `number` |
| `unitPrice` | Unit Price (INR) | `number` |
| `status` | Status | `select:Healthy,Reorder Needed,Out of Stock` |

## 5. Domain Actions
- **`stock_in` (+ Stock In (+10))**: Adds 10 units and refreshes reorder status
- **`stock_out` (- Stock Out (-5))**: Removes 5 units with zero-floor guard

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
