# Architecture — Enterprise HR Management System

```
Browser (Offline HTML/CSS/JS)
   |  HTTP / JSON (127.0.0.1:6014)
   v
App.java (com.sun.net.httpserver.HttpServer)
   |---> DomainService.java  (Validation, KPIs, Workflow Actions, Auth)
   |---> DataStore.java      (Synchronized TSV Storage + Audit Trail)
   |---> JsonUtil.java       (Zero-dependency JSON Codec)
```

- **Presentation Layer**: Static assets in `src/main/resources/static/` served locally with zero CDN calls.
- **API Layer**: RESTful routes under `/api/*` returning strict JSON payloads and proper HTTP status codes (`200`, `201`, `400`, `401`, `404`, `405`).
- **Service Layer**: Encapsulates Enterprise HR Management System business rules, alert thresholds (`leaveDays>0`), and KPI computation (`Avg Salary (INR)`).
- **Data Layer**: Thread-safe `synchronized` disk commits to `data/records.tsv` and append-only `data/audit.tsv`.
