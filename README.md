# 🌌 Nexus Subscription Center // Spring Boot Backend API

This directory contains the Spring Boot + PostgreSQL REST API backend for the Nexus Subscription Management System, featuring a secure anonymous user identification layer.

---

## 🔒 Anonymous Identification Architecture

The backend implements a lightweight anonymous session-partitioning system without using JWT, Spring Security, or session states.

```
Incoming Request
       │
       ▼
ClientIdentifierInterceptor ──► No "clientId" Cookie? ──► Generate UUID & add Persistent Cookie (1 year)
       │
       ▼
Store UUID in ClientContext (ThreadLocal)
       │
       ▼
Controller / Service Layer ──► Scope DB Queries by ClientContext.getClientId()
       │
       ▼
Clear ClientContext in afterCompletion()
```

### Key Classes & Code Workflow:

1. **[Subscription.java](file:///c:/Users/ashri/SpringNew/Subscription_Management_System/Subscription_Management_Backend/src/main/java/com/example/subscription/entity/Subscription.java)**: Adds a non-nullable `client_id` database column representing the owner of each subscription record.
2. **[ClientContext.java](file:///c:/Users/ashri/SpringNew/Subscription_Management_System/Subscription_Management_Backend/src/main/java/com/example/subscription/context/ClientContext.java)**: Encapsulates a thread-local static `ThreadLocal<String>` that holds the active clientId for the request processing thread. This ensures thread-safety under concurrent HTTP requests.
3. **[ClientIdentifierInterceptor.java](file:///c:/Users/ashri/SpringNew/Subscription_Management_System/Subscription_Management_Backend/src/main/java/com/example/subscription/interceptor/ClientIdentifierInterceptor.java)**:
   * **`preHandle`**: Scans servlet request cookies. If `clientId` is missing, generates a unique UUID string, sets it to a persistent cookie (path: `/`, max-age: 1 year), and stores it in the `ClientContext`.
   * **`afterCompletion`**: Triggers `ClientContext.clear()` to remove thread-local entries, preventing memory leaks inside Tomcat's recycled thread-pool.
4. **[WebConfig.java](file:///c:/Users/ashri/SpringNew/Subscription_Management_System/Subscription_Management_Backend/src/main/java/com/example/subscription/config/WebConfig.java)**: Registers the interceptor. Updates CORS to specify origin `http://localhost:5173` and calls `.allowCredentials(true)` to support cookie transmissions in fetch requests.

---

## 📡 API Endpoints

### 1. Subscription CRUD Operations
* **`GET /api/subscriptions`**: Paginated, sorted, and filtered search (automatically scoped to the active client's ID via cookie).
  * **Query Parameters**:
    * `page` (int, default `0`): Page offset.
    * `size` (int, default `6`): Items per page.
    * `sort` (string, default `id`): Sort field (e.g. `price`, `renewalDate`, `serviceName`).
    * `name` (string, optional): Filters service name (case-insensitive substring match).
    * `plan` (enum, optional): `MONTHLY` or `YEARLY`.
    * `status` (enum, optional): `ACTIVE`, `EXPIRED`, or `CANCELLED`.
* **`POST /api/subscriptions`**: Adds a new subscription linked to the active `clientId`.
  * **Payload Schema**:
    ```json
    {
      "serviceName": "Netflix",
      "provider": "Visa 1122",
      "planType": "MONTHLY",
      "price": 649.00,
      "currency": "INR",
      "purchaseDate": "2026-06-01",
      "renewalDate": "2026-07-01",
      "autoRenew": true,
      "notes": "Premium UHD Plan"
    }
    ```
* **`GET /api/subscriptions/{id}`**: Returns subscription details by ID (verifies client ownership).
* **`PUT /api/subscriptions/{id}`**: Updates subscription details (verifies client ownership).
* **`DELETE /api/subscriptions/{id}`**: Soft-deletes (cancels) the subscription, changing its status to `CANCELLED` (verifies client ownership).
* **`DELETE /api/subscriptions/{id}/hard`**: Hard-deletes (purges) the subscription permanently from the database (verifies client ownership).
* **`POST /api/subscriptions/{id}/renew`**: Marks the subscription as paid and extends the `renewalDate` by 1 month (monthly) or 1 year (yearly) based on the plan type (verifies client ownership).

### 2. Stats & Analytics Dashboard
* **`GET /api/dashboard`**: Returns summary counts and cost metrics for the active client:
  * **Response Schema**:
    ```json
    {
      "activeSubscriptions": 2,
      "expiredSubscriptions": 0,
      "renewingThisWeek": 1,
      "monthlyCost": 1450.00,
      "yearlyCost": 17400.00
    }
    ```
* **`GET /api/statistics/highest`**: Returns the highest priced active subscription for the active client.
* **`GET /api/statistics/lowest`**: Returns the lowest priced active subscription for the active client.
* **`GET /api/statistics/average`**: Returns the average equivalent monthly cost of all active subscriptions for the active client.
* **`GET /api/subscriptions/renewing-this-week`**: List active subscriptions renewing in the next 7 days for the active client.
* **`GET /api/subscriptions/export/csv`**: Export all client records as a CSV download file.

---

## 🗄️ Database Design

### Subscription Entity (`subscription`)
| Column | Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | `Long` | Primary Key, Identity | Unique Identifier |
| `client_id` | `String` | Non-Null | Anonymous user identifier cookie value |
| `service_name` | `String` | Non-Null | Name of service (e.g. Netflix) |
| `provider` | `String` | Non-Null | Card/Provider (e.g. Visa 2234) |
| `plan_type` | `Enum` | Non-Null | `MONTHLY` or `YEARLY` |
| `price` | `Double` | Non-Null | Cost amount |
| `currency` | `String` | Non-Null | Defaults to `INR` |
| `purchase_date` | `LocalDate` | Non-Null | Start date of subscription |
| `renewal_date` | `LocalDate` | Non-Null | Next renewal billing date |
| `status` | `Enum` | Non-Null | `ACTIVE`, `EXPIRED`, `CANCELLED` |
| `auto_renew` | `Boolean` | Non-Null | Whether auto-payment is enabled |
| `notes` | `String` | Nullable | Custom details or receipts |
| `created_at` | `LocalDateTime` | Non-Null | Audit creation timestamp |
| `updated_at` | `LocalDateTime` | Nullable | Audit edit timestamp |

---

## 🛠️ How to Run the Backend

### Prerequisites
* **Java SDK**: Version 17
* **PostgreSQL Server**: Active on port `5432`

### Step 1: Create Database
Run the following SQL statement in your database CLI or PgAdmin client:
```sql
CREATE DATABASE subscription_db;
```

### Step 2: Configure Properties
Open `src/main/resources/application.properties` and verify your credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/subscription_db
spring.datasource.username=postgres
spring.datasource.password=1234
spring.datasource.driver-class-name=org.postgresql.Driver
```

### Step 3: Run maven
In this directory, run:
```bash
mvn spring-boot:run
```
The server will boot up and start listening on **`http://localhost:8080`**.
The database tables will be auto-generated by Hibernate.
