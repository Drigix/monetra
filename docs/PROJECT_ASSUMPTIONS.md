# Monetra – Project Assumptions

> Status: draft, no implementation yet.
> Scope: rewrite of the existing NestJS backend to Java + Spring, cleanup of the Angular client.
> The existing server and database design is treated as the reference; detailed schema redesign is **out of scope** for this document.

---

## 1. Goal

Monetra is a personal finance and money analytics application. It lets a user track:

- **incomes**,
- **expenses**,
- **investments** (multiple asset types),

and presents them on charts and in generated reports.

The current application (NestJS + Angular) is functional. This project reorganizes the codebase and rewrites the server side in Java + Spring.

---

## 2. General rules

| Rule | Decision |
|---|---|
| Language of code | English only (class names, variables, endpoints, DB objects) |
| Language of comments | English only (code comments, Javadoc, commit messages) |
| Repository layout | Single repository with `server/` (Spring) and `client/` (Angular) |

---

## 3. Technology stack

| Layer | Technology |
|---|---|
| Backend language | Java 25 |
| Backend framework | Spring Boot (Spring Web, Spring Data JPA, Spring Security) |
| Frontend | Angular 20 |
| Database | PostgreSQL |
| DB migrations | Liquibase |
| Authentication | JWT (stateless) |
| External market data | Twelve Data API, Yahoo Finance |
| Report formats | PDF, XLSX, CSV, JSON |

---

## 4. Server architecture

### 4.1 Style

- **Modular monolith**: one deployable Spring Boot application split into independent business modules.
- **DDD (Domain-Driven Design)** inside each module.
- **Hexagonal architecture (ports & adapters)**: domain logic does not depend on frameworks, the database or external APIs.

### 4.2 Layers inside a module

```
<module>/
├── domain/          # domain models, value objects, domain services, domain events
│   └── port/        # ports: interfaces the domain needs (in = use cases, out = repositories, external APIs)
├── application/     # use case implementations (application services), transactions, orchestration
├── infrastructure/  # adapters: JPA entities + repositories, external API clients, file generators
└── api/             # REST controllers, request/response DTOs, mappers
```

Key distinctions:

- **Domain models** – pure Java, carry business rules, no JPA annotations.
- **JPA entities** – persistence representation, live in `infrastructure`, mapped to/from domain models.
- **DTOs** – API contract with the Angular client, live in `api`.
- **Ports** – interfaces defined by the domain/application layer.
- **Adapters** – implementations of ports (database, Twelve Data, Yahoo Finance, PDF/XLSX/CSV/JSON writers).

### 4.3 Module communication

- Modules talk to each other only through their public API (application services / ports) or domain events.
- No direct access to another module's entities or repositories.
- Module boundaries can be enforced with Spring Modulith or ArchUnit tests.

### 4.4 Proposed modules

| Module | Responsibility |
|---|---|
| `auth` / `user` | Registration, login, JWT issuing and validation, user account |
| `income` | Incomes, recurring incomes (date range) |
| `expense` | Expenses, recurring expenses (date range) |
| `investment` | Investments of all types, buy/sell, realized and unrealized profit/loss, interest calculation |
| `instrument` / `market-data` | Manually added instruments (ticker codes), price fetching from external APIs, price updates |
| `analytics` | Aggregation queries for charts (grouping by month, year, type) |
| `report` | Report generation and export to PDF, XLSX, CSV, JSON |
| `shared` | Common value objects (Money, Currency, Period, UserId), errors, utilities |

---

## 5. Database

- PostgreSQL.
- All schema changes delivered as **Liquibase changesets** (no manual DDL, no `ddl-auto` in non-local environments).
- The data model follows the existing design; redesign is planned separately.
- Every business record (income, expense, investment, instrument where applicable) is **owned by a user** (`user_id`), and every query is scoped to the authenticated user.

---

## 6. Authentication and authorization

- Stateless authentication with **JWT** (access token; refresh token recommended).
- Passwords hashed (e.g. BCrypt / Argon2).
- Spring Security filter validates the token on each request.
- The authenticated user id is taken from the token, never from the request body, so a user can only see and modify their own incomes, expenses and investments.

---

## 7. Functional scope

### 7.1 Incomes and expenses

- CRUD for incomes and expenses, each linked to a user.
- An income or expense can be added for a **date range** (from period A to period B), e.g. a monthly salary or a monthly subscription that repeats in each month of that range.
- Categorization of incomes and expenses (based on the existing model).

### 7.2 Investments

Supported investment types:

| Type | Valuation | Notes |
|---|---|---|
| Stocks | Market price from external API | Ticker code required |
| Bonds | Interest rate + capitalization period | Periodic, fixed term |
| Deposits | Interest rate + capitalization period | Periodic, fixed term |
| Gold | Market price from external API | Price per unit (e.g. ounce/gram) |
| Silver | Market price from external API | Price per unit |
| Cryptocurrencies | Market price from external API | Ticker code required |
| No investment (0%) | Nominal value | Cash kept aside, no return |

Rules:

- Every investment is linked to a user.
- **Market-priced assets** (stocks, gold, silver, crypto) store quantity, purchase price and current price.
- **Periodic assets** (bonds, deposits) store an **interest rate** and a **recalculation/capitalization period** (e.g. monthly, quarterly, yearly) plus start and end dates; current value is calculated from these.
- **Selling investments**: an investment (or part of it) can be marked as sold with a sale price and date.
- **Realized profit/loss** is calculated on sale, mainly for stocks, gold, silver and crypto.
- **Unrealized profit/loss** is calculated for open positions from the latest price.

### 7.3 Instruments and price updates

- Users can **add instruments manually** (e.g. a company) by entering its **ticker code**. The code is used by the external API to fetch prices for related investments.
- Prices are fetched **on demand** (user-triggered refresh) from **Twelve Data** and **Yahoo Finance**.
- Architecture:
  - **Port** `MarketPriceProvider` (out port) in the domain.
  - **Adapters**: `TwelveDataPriceAdapter`, `YahooFinancePriceAdapter`.
  - **Application service** (e.g. `PriceUpdateService`) that fetches prices through the port and updates investment valuations according to business rules.
- Fallback between providers and handling of API rate limits should be handled in the adapter/service layer.

### 7.4 Charts (data for the Angular client)

The server exposes aggregated data that the client maps to chart models. Many queries use **grouping** (by month, year, type, instrument), so they should be implemented as dedicated read queries (projections / native SQL / JPQL with `GROUP BY`), not by loading full entities.

Required charts:

1. Incomes and expenses for **each month of a selected year**.
2. **Year-over-year comparison** of incomes and expenses.
3. All investments in **stocks**.
4. All investments in **bonds**.
5. All investments in **deposits**.
6. All investments in **silver**.
7. All investments in **gold**.
8. All investments in **cryptocurrencies**.

### 7.5 Reports

Export formats: **PDF, XLSX, CSV, JSON**.

Report types (current scope):

1. **Annual balance of incomes and expenses**.
2. **Annual balance of investments**.

Architecture:

- A report is built once as a format-independent model (report data).
- A **port** `ReportWriter` with one **adapter per format** (PDF, XLSX, CSV, JSON).
- New report types and formats can be added without changing existing ones.

---

## 8. Non-functional assumptions

- Monetary values stored with exact precision (`BigDecimal` / `NUMERIC`), never floating point.
- Currency stored alongside amounts.
- Validation on API input (Bean Validation).
- Consistent error responses from the API.
- Tests: unit tests for domain logic, integration tests for adapters (e.g. Testcontainers for PostgreSQL).

---

## 9. Out of scope (for now)

- Detailed database schema redesign.
- Implementation of any module.
- Scheduled (automatic) price updates; prices are fetched on demand.

---

## 10. Open questions

1. **Yahoo Finance in Java**: `yahoo-finance2` is a Node.js library and cannot be used directly from Spring. Options: call Yahoo endpoints over HTTP in our own adapter, use a Java library, or keep Twelve Data as the main provider.
2. Which provider is primary and which is the fallback?
3. Base currency of the user and handling of multi-currency investments (e.g. USD stocks, PLN deposits)?
4. Should recurring incomes/expenses be stored as one record with a range, or expanded into one record per month?
5. Partial sales: should selling part of a position be supported, and which cost method (FIFO / average price)?
6. Refresh tokens: required from the start or later?
