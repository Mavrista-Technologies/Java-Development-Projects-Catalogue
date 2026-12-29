# Project Report — Online Bookstore

## 1. Abstract
Online Bookstore is a mini-level Java engineering deliverable developed under the **Mavrista Technologies** final year project catalogue (E-Commerce track). Digital book storefront with catalog management, pricing, stock, and order actions. Built with zero external runtime dependencies using pure JDK 17+/23, it runs 100% offline with automated smoke tests and persistent disk storage.

## 2. Problem Statement
Traditional student prototypes often fail to run on evaluator machines due to missing MySQL services, broken Maven downloads, or expired CDN links. This project solves portability and engineering rigor by shipping a self-contained Java REST backend, thread-safe disk persistence, and an offline responsive web interface.

## 3. Objectives & Scope
- Deliver clean layered Java OOP architecture (`App`, `DomainService`, `DataStore`, `JsonUtil`).
- Implement real domain workflows: Catalog & Inventory Sync, Checkout Stock Decrement, Rating & Price Analytics, Automatic Status Transitions, Clean REST Storefront API.
- Provide automated end-to-end verification via `SmokeTest.java`.
- Support CSV reporting and instant local launch via `run.bat` on port `6005`.

## 4. Data Model (`BookItem`)
| Field Key | Label | Type |
|---|---|---|
| `sku` | SKU | `text` |
| `title` | Book Title | `text` |
| `author` | Author | `text` |
| `genre` | Genre | `select:Technology,Business,Fiction,Self-Help,Academic` |
| `price` | Price (INR) | `number` |
| `stock` | Stock Qty | `number` |
| `rating` | Rating (1-5) | `number` |
| `status` | Status | `select:In Stock,Low Stock,Out of Stock` |

## 5. Domain Actions
- **`sell_one` (Purchase 1 Copy)**: Decrements stock by 1 and updates status
- **`restock_five` (+ Restock 5)**: Adds 5 units to inventory and marks In Stock

## 6. Security & Persistence
Mini projects run in frictionless single-user demo mode suitable for live viva demonstrations. All records persist across restarts in `data/records.tsv`, and state-changing events are recorded in `data/audit.tsv`.
