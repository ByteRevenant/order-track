# OrderTrack

Real-Time Food Delivery and Order Tracking System — Minor Project, 7th Semester, B.Tech CSE
GITA Autonomous College, Bhubaneswar (Affiliated to BPUT Odisha)

**Team:** [Tanmaya Kumar Swain](https://github.com/ByteRevenant) · [Tania Banerjee](https://github.com/tania11-03)

> All commits in this repository are made from Tanmaya's GitHub account, including work on Tania's modules.
 
---

## Modules

| Package | Module | Managed by |
|---|---|---|
| `module1_auth` | Auth & User Management (including Admin login and permissions) | [Tania Banerjee](https://github.com/tania11-03) |
| `module2_restaurant` | Restaurant & Menu Service (including restaurant approvals) | [Tania Banerjee](https://github.com/tania11-03) |
| `module3_order` | Order & Cart Service (including order and agent analytics) | [Tanmaya Kumar Swain](https://github.com/ByteRevenant) |
| `module4_delivery` | Delivery Assignment & Order Tracking | [Tanmaya Kumar Swain](https://github.com/ByteRevenant) |

Each module is its own Java package under `src/main/java/com/ordertrack/`. This is a single
Spring Boot application, not separate services.

Every protected endpoint depends on the JWT filter in `module1_auth`.
 
---

## Tech Stack

- **Backend:** Java 17, Spring Boot 3.2, Spring Security + JWT (jjwt), Spring Data JPA
- **Database:** MySQL 8
- **Concurrency:** in-memory `LockService` for order claiming
- **Build tool:** Maven

---

## Setup

1. Install **JDK 17** (IntelliJ: File > Project Structure > SDK > Download JDK).
2. Install **MySQL 8** and note your root password.
3. In `src/main/resources/application.properties`, set `spring.datasource.password` to your
   MySQL root password (default in the file is `rootpassword`).
   The database `ordertrack_db` is created automatically on first run.
4. Open the `ordertrack` folder in IntelliJ as a Maven project, wait for dependencies, then
   run `OrderTrackApplication` (or `mvn spring-boot:run`). API: `http://localhost:8080`.

Test the claim lock: `mvn test -Dtest=ConcurrentClaimTest`
 
---

## Design Notes

- **Order claim lock:** ensures exactly one agent wins an order. It works only with a single
  application instance. A multi-instance deployment would need a distributed lock such as Redis.
- **Status updates:** currently logged to the console, not pushed to clients.

---

## API Quick Reference

| Method | Endpoint | Auth | Module |
|---|---|---|---|
| POST | `/api/auth/register` | None | Auth |
| POST | `/api/auth/login` | None | Auth |
| GET | `/api/restaurants` | None | Restaurant |
| POST | `/api/restaurants` | RESTAURANT | Restaurant |
| POST | `/api/restaurants/{id}/menu` | RESTAURANT | Restaurant |
| PATCH | `/api/restaurants/{id}/approve` | ADMIN | Restaurant |
| POST | `/api/orders` | CUSTOMER | Order |
| GET | `/api/orders/{id}` | Any authenticated | Order |
| PATCH | `/api/orders/{id}/status?status=X` | RESTAURANT | Order |
| GET | `/api/delivery/available-orders` | AGENT | Delivery |
| POST | `/api/delivery/claim/{orderId}` | AGENT | Delivery |
| PATCH | `/api/delivery/{orderId}/delivered` | AGENT | Delivery |
 
---

## Current Status

**Implemented:**
- Registration, login, JWT and security configuration
- Restaurant and menu management, public browsing, approval queue
- Order placement, status state machine, analytics endpoints
- Delivery claim and delivery flow, concurrency test

**Future work:**
- React frontend
- Real-time status updates to the browser (WebSocket or SSE)
- Redis distributed locking and pub/sub for multi-instance deployment
- Additional request validation beyond `@Valid`
- Deployment configuration
 
