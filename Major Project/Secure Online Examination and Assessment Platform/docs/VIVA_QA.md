# Viva Q&A — Secure Online Examination and Assessment Platform

**Q1. Why did you choose pure JDK `HttpServer` instead of Spring Boot?**
A: To ensure zero-dependency, 100% offline compilation and execution on any machine with JDK 17+ without requiring Maven Central downloads or external database servers. The layered architecture (`App` → `DomainService` → `DataStore`) maps directly to Spring MVC (`Controller` → `Service` → `Repository`).

**Q2. How is thread safety ensured during concurrent HTTP requests?**
A: `DataStore` synchronizes all mutating and read snapshot operations (`listAll`, `create`, `update`, `delete`, `logAudit`), and uses `AtomicInteger` for ID generation and `ConcurrentHashMap` for active sessions.

**Q3. What domain-specific rules does this project enforce?**
A: It computes `Avg Score (%)`, flags alerts matching `violations>2` (Integrity Alerts (>2)), and executes atomic workflow actions (`log_violation, verify_attempt`).

**Q4. How do you verify correctness automatically?**
A: Running `test.bat` compiles all sources and executes `SmokeTest.java`, which starts an ephemeral server on port `0` and verifies `/api/health`, `/api/summary`, auth enforcement (Major), create/action/delete CRUD lifecycle, and CSV export.

**Q5. How would you scale this to production?**
A: Replace `DataStore` TSV storage with PostgreSQL via JDBC/HikariCP, add Flyway migrations, externalize secrets to environment variables, and containerize the app with a multi-stage Docker build behind HTTPS.
