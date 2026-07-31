# 💎 FinTrack — Banking & Finance Microservices Platform

> A production-grade, full-stack banking application built with **Java Spring Boot microservices** and a **React 18** dashboard. Demonstrates every skill from the Cognizant Java FSE Deep Skilling program — PL/SQL to Docker.

---

## 📐 Architecture

```
fintrack-ui (React 18 + Vite)
        │
        ▼ HTTP (port 3000)
api-gateway (Spring Cloud Gateway : 9090)
        │  ←── Eureka Service Discovery (8761)
        │  ←── Resilience4j Circuit Breaker
        │
        ├──► auth-service        (8081) — JWT Auth
        ├──► customer-service    (8082) — CRUD, AOP, Pagination
        ├──► account-service     (8083) — Deposits, Withdrawals
        ├──► transaction-service (8084) — Fund Transfer, Audit Log
        └──► loan-service        (8085) — EMI Calculator, Loans
                                    │
                             PostgreSQL 15 (5432)
```

## 🛠 Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 21 |
| Framework | Spring Boot 4.1.0 |
| Microservices | Spring Cloud 2025.0.0 |
| Gateway | Spring Cloud Gateway (Reactive) |
| Discovery | Netflix Eureka |
| Resilience | Resilience4j Circuit Breaker |
| Security | Spring Security + JWT (jjwt 0.12.6) |
| ORM | Spring Data JPA + Hibernate |
| DB (Dev) | H2 in-memory |
| DB (Prod) | PostgreSQL 15 |
| Logging | SLF4J + Logback |
| Boilerplate | Lombok |
| Frontend | React 18 + Vite 5 |
| HTTP Client | Axios (with interceptors) |
| Routing | React Router v6 |
| Containers | Docker + Docker Compose |
| Code Quality | SonarQube |
| Testing | JUnit 5 + Mockito + MockMvc |

---

## 🚀 Quick Start

### Prerequisites
- Java 21+
- Node.js 20+
- Docker & Docker Compose

### Option A — Docker Compose (Recommended)

```bash
cd FinTrack
docker-compose up -d
```

Visit: **http://localhost:3000**

Default credentials:
- `admin` / `admin123`
- `user` / `user123`

### Option B — Local Development

**1. Start Eureka Server**
```bash
cd eureka-server
mvn spring-boot:run
```

**2. Start API Gateway**
```bash
cd api-gateway
mvn spring-boot:run
```

**3. Start all domain services** (each in a separate terminal)
```bash
cd auth-service        && mvn spring-boot:run
cd customer-service    && mvn spring-boot:run
cd account-service     && mvn spring-boot:run
cd transaction-service && mvn spring-boot:run
cd loan-service        && mvn spring-boot:run
```

**4. Start React frontend**
```bash
cd fintrack-ui
npm install
npm run dev
```

---

## 📡 API Reference

All routes go through the API Gateway at `http://localhost:9090`.

### Auth Service (`/auth`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Returns JWT token |
| POST | `/auth/register` | Registers new user |
| GET | `/auth/validate` | Validates Bearer token |

### Customer Service (`/api/customers`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/customers` | List all |
| GET | `/api/customers/{id}` | Get by ID |
| POST | `/api/customers` | Create |
| PUT | `/api/customers/{id}` | Update |
| DELETE | `/api/customers/{id}` | Delete |
| GET | `/api/customers/search?name=` | Search |
| GET | `/api/customers/vip` | VIP customers |

### Account Service (`/api/accounts`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/accounts` | List all |
| POST | `/api/accounts` | Open account |
| POST | `/api/accounts/{id}/deposit` | Deposit |
| POST | `/api/accounts/{id}/withdraw` | Withdraw |
| DELETE | `/api/accounts/{id}` | Close account |

### Transaction Service (`/api/transactions`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/transactions` | List all |
| GET | `/api/transactions/account/{id}` | By account |
| GET | `/api/transactions/account/{id}/statement?year=&month=` | Monthly statement |
| POST | `/api/transactions/transfer` | Fund transfer |

### Loan Service (`/api/loans`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/loans` | List all |
| POST | `/api/loans` | Apply for loan |
| GET | `/api/loans/calculate-emi?amount=&rate=&tenure=` | EMI calculator |
| GET | `/api/loans/due-soon` | Loans due in 30 days |

---

## 🧪 Running Tests

```bash
# Each service
cd customer-service    && mvn test
cd account-service     && mvn test
cd transaction-service && mvn test
cd loan-service        && mvn test
```

Test coverage:
- **CustomerServiceTest** — 8 unit tests (Mockito)
- **CustomerControllerTest** — 6 MockMvc integration tests
- **AccountServiceTest** — 9 unit tests
- **TransactionServiceTest** — 6 unit tests (WebClient mock)
- **LoanServiceTest** — 8 unit tests incl. 5 parameterized EMI tests

---

## 📊 Code Quality

```bash
# Run SonarQube analysis (requires SonarQube server at localhost:9000)
mvn sonar:sonar
```

---

## 🔬 Feature Highlights (Week-by-Week)

| Week | Concept | Implementation |
|------|---------|----------------|
| 1 — PL/SQL | Stored procedures, triggers, cursors | EMI formula mirrors PL/SQL function; audit log mirrors triggers |
| 2 — Spring | JPA auditing, AOP, pagination | `@EntityListeners`, `LoggingAspect`, `Pageable` |
| 3 — REST | JWT Security, WebClient | `JwtUtil`, `SecurityConfig`, `AuthController` |
| 4 — Microservices | Eureka, Gateway, Feign | Service discovery, routing, circuit breaker |
| 5 — React | Vite, Router, Axios | `AuthContext`, interceptors, protected routes |
| 6 — Git | Branching, .gitignore | `.gitignore`, commit-ready structure |
| 7 — Testing & DevOps | JUnit 5, Mockito, Docker, SonarQube | Full test suite, `docker-compose.yml`, `sonar-project.properties` |

---

## 📁 Project Structure

```
FinTrack/
├── eureka-server/          # Service discovery (port 8761)
├── api-gateway/            # Spring Cloud Gateway (port 9090)
├── auth-service/           # JWT auth (port 8081)
├── customer-service/       # Customer CRUD + AOP (port 8082)
├── account-service/        # Account management (port 8083)
├── transaction-service/    # Fund transfers (port 8084)
├── loan-service/           # Loan + EMI calc (port 8085)
├── fintrack-ui/            # React 18 dashboard (port 3000)
├── docker-compose.yml
├── sonar-project.properties
├── .gitignore
└── README.md
```

---

## 👤 Author

Built as a **Cognizant Java FSE Deep Skilling** capstone project.
Demonstrates full-stack development across all 7 weeks: PL/SQL → Spring → REST → Microservices → React → Git → Testing & DevOps.
