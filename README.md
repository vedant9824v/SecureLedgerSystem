# High-Throughput Event-Driven Banking Ledger System

An enterprise-grade transactional core banking backend architecture engineered in Java to preserve financial ledger data integrity under heavy multi-threaded stress.

## 🛠️ Architectural Engineering Highlights

* **Concurrency & Race Condition Defense:** Implemented explicit manual database transaction boundaries (`connection.setAutoCommit(false)`) coupled with pessimistic row-level database locking using SQL `FOR UPDATE` mechanics inside JDBC routines.
* **Structural Deadlock Mitigation:** Designed and enforced a rigid mathematical lock-ordering policy across concurrent server worker processing threads, ensuring resource contention pathways remain acyclic under load.
* **Idempotency Execution Guard:** Developed a custom operational deduplication protocol leveraging client-side unique `UUID` operational tracking tokens to eliminate identical transaction replays and accidental double-charging.
* **Asynchronous Logging Pipeline:** Decoupled execution tracks by implementing an internal thread pool that processes high-volume log inputs off the primary thread using a synchronized `BlockingQueue`.

## 💻 Technical Stack & Environment

* **Core Systems Platform:** Standard Java Networking (`java.net`), Java Advanced Concurrency (`java.util.concurrent`)
* **Persistence & Transaction Engine:** Relational Database Control (`JDBC`), MySQL Server Instance
* **Web Infrastructure Layer:** Java Servlets, JavaServer Pages (`JSP`), Apache Tomcat Web Container
* **Build Automation Tools:** Apache Maven Project Environment Management

## 📊 Empirical Concurrency Benchmarks

When subjected to a multi-threaded automated stress test simulating synchronized terminal inputs, the transaction coordination engine demonstrated the following isolation metrics:

| Operational Test Profile | Observed Network Latency | Database Integrity Status |
| :--- | :--- | :--- |
| First Thread (Lock Acquisition) | ~212 ms | SUCCESS (Account Balanced) |
| Subsequent Contending Threads | Scaling 214ms - 219ms | SUCCESS (Thread Queue Processed) |
| Token Replay Retry (Idempotency) | ~23 ms | BLOCKED (Duplicate Dropped) |