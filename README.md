<div align="center">

# 🌌 NEXUS // Subscription Center

### Privacy-Friendly Subscription Management with Anonymous Identity, Analytics & Renewal Tracking

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=22&pause=1000&center=true&vCenter=true&width=1050&lines=Track+Subscriptions.+Control+Renewals.+Understand+Spending.;Anonymous+UUID+Identity+Without+Mandatory+Login;Spring+Boot+%2B+PostgreSQL+%2B+React+%2B+Vite;Analytics+%2B+Search+%2B+Filters+%2B+CSV+Export" alt="Typing SVG" />

<br/>

<img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" />
<img src="https://img.shields.io/badge/Spring_Boot-3.3.0-6DB33F?logo=springboot&logoColor=white" />
<img src="https://img.shields.io/badge/PostgreSQL-15-4169E1?logo=postgresql&logoColor=white" />
<img src="https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black" />
<img src="https://img.shields.io/badge/Vite-5-646CFF?logo=vite&logoColor=white" />
<img src="https://img.shields.io/badge/Docker-Ready-2496ED?logo=docker&logoColor=white" />

<br/><br/>

<a href="https://github.com/ashrithBalaji456/Nexus_Subscription_Center_Backend">Backend Repository</a>
&nbsp; • &nbsp;
<a href="https://github.com/ashrithBalaji456/Nexus_Subscription_Center_frontend">Frontend Repository</a>

</div>

---

## 📌 Overview

**NEXUS Subscription Center** is a full-stack application for tracking recurring subscriptions, renewal dates, plan costs, status and spending analytics.

Its key architectural feature is a privacy-friendly anonymous identity flow. A user can begin using the application without registration. The backend creates a persistent UUID-based `clientId` cookie, places the active identity in a request-scoped `ThreadLocal` context, and scopes database operations to that client.

> Browser → React → Credentialed Request → MVC Interceptor → ClientContext → Controller → Service → JPA → PostgreSQL

The frontend also documents a **LOCAL_MOCK_DRIVE** fallback that keeps the interface demonstrable when the backend is unavailable.

---

## ✨ Features

- Anonymous UUID identity without mandatory login
- Persistent browser cookie for returning users
- Per-client data isolation
- Create, read and update subscriptions
- Soft cancellation and permanent deletion
- Monthly and yearly plan support
- Manual renewal workflow
- Active/expired/renewing-soon analytics
- Monthly and yearly cost metrics
- Highest, lowest and average cost statistics
- Search, filters, sorting and pagination
- CSV export
- Cyberpunk glassmorphic UI
- Dark/light theme support
- Animated scanline effects
- Local mock fallback mode
- Dockerized backend and PostgreSQL

---

## 🏗️ Architecture

```mermaid
flowchart LR
    U[User] --> UI[React + Vite]
    UI -->|credentials: include| INT[ClientIdentifierInterceptor]
    UI -. backend unavailable .-> MOCK[LOCAL_MOCK_DRIVE]

    INT -->|read/create UUID| CTX[ClientContext ThreadLocal]
    INT --> API[REST Controllers]
    API --> SVC[Service Layer]
    SVC --> REPO[Spring Data JPA]
    REPO --> DB[(PostgreSQL)]

    DB --> REPO
    REPO --> SVC
    SVC --> API
    API --> UI

    INT -->|afterCompletion| CLEAR[ClientContext.clear]
```

---

## 🔄 Full Workflow

```mermaid
flowchart TD
    A[Open NEXUS] --> B[React Requests Dashboard]
    B --> C{Backend Reachable?}
    C -->|No| D[Enable LOCAL_MOCK_DRIVE]
    D --> E[Simulate Data + CRUD + Stats]

    C -->|Yes| F[Send Request with Credentials]
    F --> G[ClientIdentifierInterceptor]
    G --> H{clientId Cookie?}
    H -->|No| I[Generate UUID]
    I --> J[Set Persistent Cookie]
    H -->|Yes| K[Reuse Existing UUID]
    J --> L[ClientContext.set]
    K --> L
    L --> M[Controller]
    M --> N[Service]
    N --> O[Client-Scoped Repository Query]
    O --> P[(PostgreSQL)]
    P --> Q[Response]
    Q --> R[Update React State]
    R --> S[Render Dashboard]
    S --> T[ClientContext.clear]
```

---

## 🔐 Anonymous Identity Flow

```mermaid
sequenceDiagram
    actor User
    participant React
    participant Interceptor
    participant Context
    participant API
    participant DB

    User->>React: Open application
    React->>Interceptor: Request + credentials
    Interceptor->>Interceptor: Search clientId cookie

    alt Cookie missing
        Interceptor->>Interceptor: Generate UUID
        Interceptor-->>React: Set persistent cookie
    else Cookie exists
        Interceptor->>Interceptor: Reuse UUID
    end

    Interceptor->>Context: set(clientId)
    Interceptor->>API: Continue request
    API->>DB: Query WHERE client_id = current client
    DB-->>API: Owned records only
    API-->>React: JSON response
    Interceptor->>Context: clear()
```

### Why `ThreadLocal`?

The active anonymous identity is made available through the request processing chain without repeatedly passing the ID through every method. Cleanup in `afterCompletion()` is essential because server worker threads are reused.

```text
Request Thread
   ↓
Interceptor
   ↓
ClientContext.set(clientId)
   ↓
Controller → Service → Repository
   ↓
afterCompletion()
   ↓
ClientContext.clear()
```

> Anonymous identity provides data partitioning, not strong authentication. A production version should add account migration or authenticated identity for sensitive use cases.

---

## 🎨 Frontend Architecture

```mermaid
flowchart TD
    APP[App.jsx] --> API[fetchWithCreds]
    APP --> THEME[Theme Context]
    APP --> STATS[DashboardStats]
    APP --> LIST[SubscriptionList]
    APP --> MODAL[SubscriptionModal]
    APP --> ICONS[BrandIcons]

    API -->|Success| BACKEND[Spring Boot API]
    API -->|Connection Failure| MOCK[Local Mock Drive]

    LIST --> SEARCH[Search]
    LIST --> FILTER[Plan + Status Filters]
    LIST --> SORT[Sorting]
    LIST --> PAGE[Pagination]
    LIST --> ACTION[Renew / Cancel / Delete]
```

The UI uses a cyberpunk glassmorphic design with neon accents, animated scanline effects, responsive cards, custom brand SVGs, analytics blocks and theme switching.

### Credentialed Requests

```javascript
const fetchWithCreds = (url, options = {}) => {
  return fetch(url, {
    ...options,
    credentials: "include"
  });
};
```

This allows the browser to store the backend-issued `clientId` cookie and replay it on future requests.

---

## 📊 Dashboard Workflow

```mermaid
sequenceDiagram
    actor User
    participant UI as Dashboard
    participant API
    participant Service
    participant Repo
    participant DB

    User->>UI: Open dashboard
    UI->>API: GET /api/dashboard
    API->>Service: Build dashboard
    Service->>Repo: Client-scoped aggregate queries
    Repo->>DB: Counts + costs + renewals
    DB-->>Repo: Aggregates
    Repo-->>Service: Metrics
    Service-->>API: Dashboard DTO
    API-->>UI: JSON
    UI->>UI: Render analytics
```

Example response:

```json
{
  "activeSubscriptions": 2,
  "expiredSubscriptions": 0,
  "renewingThisWeek": 1,
  "monthlyCost": 1450.00,
  "yearlyCost": 17400.00
}
```

---

## ➕ Create Subscription

```mermaid
sequenceDiagram
    actor User
    participant Modal
    participant API
    participant Context
    participant Service
    participant DB

    User->>Modal: Enter subscription
    Modal->>API: POST /api/subscriptions
    API->>Context: Get clientId
    API->>Service: Create
    Service->>DB: INSERT with client_id
    DB-->>Service: Saved entity
    Service-->>Modal: Created response
    Modal->>Modal: Refresh list + analytics
```

Example payload:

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

---

## 🔁 Renewal Flow

```mermaid
flowchart LR
    A[POST /api/subscriptions/id/renew] --> B[Verify Client Ownership]
    B --> C{Plan Type}
    C -->|MONTHLY| D[Add 1 Month]
    C -->|YEARLY| E[Add 1 Year]
    D --> F[Save]
    E --> F
    F --> G[(PostgreSQL)]
    G --> H[Refresh Dashboard]
```

---

## 🗑️ Cancellation vs Permanent Deletion

```mermaid
flowchart TD
    A[Delete Action] --> B{Type}
    B -->|Cancel| C[Soft Delete]
    C --> D[status = CANCELLED]
    D --> E[Keep Historical Record]

    B -->|Permanent| F[Verify Ownership]
    F --> G[Hard Delete]
    G --> H[Remove Row]
```

---

## 🔍 Search, Filter, Sort & Pagination

```text
GET /api/subscriptions
    ?page=0
    &size=6
    &sort=price
    &name=net
    &plan=MONTHLY
    &status=ACTIVE
```

```mermaid
flowchart LR
    INPUT[UI Controls] --> SEARCH[Name Search]
    INPUT --> PLAN[Plan Filter]
    INPUT --> STATUS[Status Filter]
    INPUT --> SORT[Sort]
    INPUT --> PAGE[Page + Size]

    SEARCH --> API[Query API]
    PLAN --> API
    STATUS --> API
    SORT --> API
    PAGE --> API

    API --> SCOPE[Apply clientId Scope]
    SCOPE --> DB[(PostgreSQL)]
    DB --> RESULT[Paginated Response]
```

---

## 📡 API Reference

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/subscriptions` | Paginated and filtered subscriptions |
| `POST` | `/api/subscriptions` | Create subscription |
| `GET` | `/api/subscriptions/{id}` | Get owned subscription |
| `PUT` | `/api/subscriptions/{id}` | Update owned subscription |
| `DELETE` | `/api/subscriptions/{id}` | Soft cancel |
| `DELETE` | `/api/subscriptions/{id}/hard` | Permanent delete |
| `POST` | `/api/subscriptions/{id}/renew` | Extend renewal date |
| `GET` | `/api/dashboard` | Dashboard analytics |
| `GET` | `/api/statistics/highest` | Highest active subscription cost |
| `GET` | `/api/statistics/lowest` | Lowest active subscription cost |
| `GET` | `/api/statistics/average` | Average monthly-equivalent cost |
| `GET` | `/api/subscriptions/renewing-this-week` | Next seven-day renewals |
| `GET` | `/api/subscriptions/export/csv` | Export owned records |

---

## 🗄️ Data Model

```mermaid
erDiagram
    ANONYMOUS_CLIENT ||--o{ SUBSCRIPTION : owns

    ANONYMOUS_CLIENT {
        string clientId
    }

    SUBSCRIPTION {
        long id PK
        string client_id
        string service_name
        string provider
        enum plan_type
        double price
        string currency
        date purchase_date
        date renewal_date
        enum status
        boolean auto_renew
        string notes
        datetime created_at
        datetime updated_at
    }
```

---

## 📴 Local Mock Drive

If the frontend cannot connect to the backend dashboard API, its documented fallback can switch the interface to a self-contained demo mode.

```mermaid
stateDiagram-v2
    [*] --> APIProbe
    APIProbe --> Connected: backend available
    APIProbe --> LocalMockDrive: connection failure
    Connected --> ServerData
    LocalMockDrive --> DemoData
    DemoData --> SimulatedCRUD
    SimulatedCRUD --> SimulatedStats
```

The frontend documentation describes mock examples including Netflix, Spotify, Prime and ChatGPT Plus and simulation of pagination, search, sorting, statistics, cancellation, permanent deletion and renewal extension.

---

## 🐳 Docker Architecture

```mermaid
flowchart LR
    SRC[Spring Source] --> BUILD[Maven Build Stage]
    BUILD --> JAR[Application JAR]
    JAR --> JRE[Temurin 17 JRE]

    COMPOSE[Docker Compose] --> APP[Backend :8080]
    COMPOSE --> DB[(PostgreSQL 15 :5432)]
    APP --> DB
    DB --> VOL[(postgres_data)]
```

The backend uses a multi-stage image: Maven builds the application, then a smaller Java 17 runtime image executes only the packaged JAR.

---

## 🛠️ Tech Stack

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 3.3.0, Spring Web, Spring Data JPA, Bean Validation |
| Database | PostgreSQL |
| Frontend | React 19, React DOM, Vite 5, Lucide React |
| Identity | Persistent UUID Cookie, MVC Interceptor, ThreadLocal ClientContext |
| Build | Maven, npm |
| Infrastructure | Docker, Docker Compose |
| UI | CSS, Glassmorphism, Theme Context, Animated Effects |

---

## 📂 Repository Structure

```text
NEXUS Ecosystem
│
├── Nexus_Subscription_Center_Backend/
│   ├── config/
│   ├── context/
│   ├── controller/
│   ├── entity/
│   ├── interceptor/
│   ├── repository/
│   ├── service/
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
│
└── Nexus_Subscription_Center_frontend/
    ├── src/
    │   ├── components/
    │   ├── App.jsx
    │   └── main.jsx
    ├── package.json
    └── vite.config
```

---

## 🚀 Local Setup

### Backend

```bash
git clone https://github.com/ashrithBalaji456/Nexus_Subscription_Center_Backend.git
cd Nexus_Subscription_Center_Backend
```

Create the database:

```sql
CREATE DATABASE subscription_db;
```

Run:

```bash
mvn spring-boot:run
```

Backend runs on:

```text
http://localhost:8080
```

### Frontend

```bash
git clone https://github.com/ashrithBalaji456/Nexus_Subscription_Center_frontend.git
cd Nexus_Subscription_Center_frontend

npm install
npm run dev
```

Frontend runs on:

```text
http://localhost:5173
```

### Docker

```bash
docker compose up --build
```

---

## 🧪 End-to-End Testing

1. Start PostgreSQL and the backend.
2. Start the Vite frontend.
3. Open the application and inspect browser cookies.
4. Confirm `clientId` is created or reused.
5. Create a subscription.
6. Refresh and verify persistence.
7. Test search, filters, sorting and pagination.
8. Renew monthly and yearly plans.
9. Verify analytics update.
10. Test cancellation and permanent deletion.
11. Export CSV.
12. Stop the backend and verify frontend fallback behavior.

---

## 🔐 Production Security Roadmap

The anonymous UUID model is useful for frictionless onboarding but should not be confused with authenticated identity. Recommended improvements:

- `HttpOnly` identity cookie when JavaScript access is unnecessary
- `Secure` cookies under HTTPS
- appropriate `SameSite` policy
- anonymous-to-authenticated account migration
- OAuth2/OIDC or session authentication
- rate limiting
- strict validation
- centralized exception handling
- secret management
- audit logging for destructive operations

Recommended externalized configuration:

```properties
spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${DB_NAME}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

---

## 🧠 Engineering Concepts Demonstrated

- Full-stack REST architecture
- Anonymous browser identity
- Persistent cookie lifecycle
- MVC request interception
- ThreadLocal request context
- Request completion cleanup
- Multi-tenant-style data scoping
- Ownership validation
- Layered Spring Boot architecture
- Soft delete vs hard delete
- Aggregate analytics
- Pagination and filtering
- CSV export
- Graceful frontend degradation
- Multi-stage Docker builds
- Docker Compose orchestration

---

## 🗺️ Future Enhancements

- [ ] Authentication and user accounts
- [ ] Google OAuth2
- [ ] Anonymous-to-account migration
- [ ] Email renewal reminders
- [ ] Daily scheduled renewal scans
- [ ] Notification preferences
- [ ] Multi-currency conversion
- [ ] Spending history charts
- [ ] Category analytics
- [ ] Budget alerts
- [ ] Receipt object storage
- [ ] Redis caching
- [ ] Flyway migrations
- [ ] OpenAPI / Swagger
- [ ] Spring Boot Actuator
- [ ] Prometheus + Grafana
- [ ] Testcontainers
- [ ] GitHub Actions CI/CD
- [ ] Cloud deployment
- [ ] PWA mode

---

## 📦 Repositories

| Component | Repository |
|---|---|
| ⚙️ Backend | [Nexus_Subscription_Center_Backend](https://github.com/ashrithBalaji456/Nexus_Subscription_Center_Backend) |
| 🎨 Frontend | [Nexus_Subscription_Center_frontend](https://github.com/ashrithBalaji456/Nexus_Subscription_Center_frontend) |

> The separately provided `Email-Google-Extention` repository belongs to the AI email-reply project and is not presented as part of the NEXUS runtime architecture because no integration with the subscription platform is demonstrated.

---

## 👨‍💻 Author

**Ashrith Balaji Gudla**

Java Backend • Spring Boot • REST APIs • PostgreSQL • Full-Stack Development

GitHub: https://github.com/ashrithBalaji456  
LinkedIn: https://www.linkedin.com/in/ashrith-balaji-gudla-5768302a8/

---

<div align="center">

### Built with ☕ Java • 🌱 Spring Boot • 🐘 PostgreSQL • ⚛️ React • ⚡ Vite • 🐳 Docker

**Track smarter. Renew on time. Understand every recurring cost.**

⭐ Star the repositories if you find the project useful.

</div>
