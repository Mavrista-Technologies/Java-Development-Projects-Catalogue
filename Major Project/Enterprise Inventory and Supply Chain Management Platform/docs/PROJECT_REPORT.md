# Project Report — Enterprise Inventory and Supply Chain Management Platform

## 1. Abstract
Enterprise Inventory and Supply Chain Management Platform is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (Supply Chain track). Multi-warehouse SCM platform with supplier PO workflows, EOQ alerts, valuation KPIs, and RBAC audit trails. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Multi-Warehouse Stocking, Supplier PO Lifecycle, Reorder & Critical Alerts, RBAC Auth & Audit Trail, SCM Valuation Export.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6018`.

## 4. Data Model (`SupplySKU`)
| Field Key | Label | Type |
|---|---|---|
| `sku` | SKU | `text` |
| `itemName` | Item Name | `text` |
| `warehouse` | Warehouse | `select:BLR-North,MUM-West,DEL-Hub,HYD-South` |
| `supplier` | Supplier | `text` |
| `stockQty` | On-Hand Qty | `number` |
| `reorderPt` | Reorder Point | `number` |
| `unitCost` | Unit Cost (INR) | `number` |
| `status` | PO Status | `select:Optimal,PO Pending,In Transit,Critical` |

## 5. Domain Actions
- **`receive_po` (Receive PO (+50))**: Adds 50 units and resets status to Optimal
- **`dispatch_10` (Dispatch (-10))**: Dispatches 10 units and checks reorder alert

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
