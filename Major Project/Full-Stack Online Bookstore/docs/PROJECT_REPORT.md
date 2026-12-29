# Project Report — Full-Stack Online Bookstore

## 1. Abstract
Full-Stack Online Bookstore is a major-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (E-Commerce track). Production-style e-commerce bookstore with promo pricing, order counters, rating analytics, and admin RBAC. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Order Fulfillment Pipeline, Dynamic Promo Engine, Demand & Stock Alerts, Admin RBAC Security, Full REST + SPA Stack.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6015`.

## 4. Data Model (`StoreProduct`)
| Field Key | Label | Type |
|---|---|---|
| `sku` | SKU | `text` |
| `title` | Book Title | `text` |
| `author` | Author | `text` |
| `category` | Category | `select:Engineering,Architecture,Business,Fiction,Data` |
| `price` | Price (INR) | `number` |
| `stock` | Stock | `number` |
| `orders` | Total Orders | `number` |
| `status` | Status | `select:Active,Low Stock,Out of Stock` |

## 5. Domain Actions
- **`place_order` (Simulate Order)**: Decrements stock, increments orders, logs event
- **`discount_10` (Apply 10% Promo)**: Applies promotional discount to book price

## 6. Security & Persistence
Major projects enforce SHA-256 salted credential verification (`admin`/`admin123`, `operator`/`ops123`) and issue in-memory session tokens passed via `X-Auth-Token`. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
