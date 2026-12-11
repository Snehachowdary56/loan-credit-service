# Loan & Credit-Decisioning Service

A **Spring Boot microservice** for digital lending: it accepts **loan applications** over a **versioned REST API**, runs each one through a **transparent, rules-based credit-decisioning engine**, and persists the outcome (JPA — H2 for local dev, **MSSQL** for production).

> Portfolio project built to practise backend engineering and clear business logic. All data is demo/simulated. AI-assisted during development, then structured and tested by me.

---

## What it does

Submit an applicant's profile (amount, term, income, credit score, existing debt, employment history) and the service returns an automated decision — **APPROVE**, **REFER** (manual review) or **DECLINE** — with:

- the **reasons** behind the decision,
- a **risk-based APR** (better scores get a lower rate),
- the **estimated monthly payment** (standard amortization),
- the applicant's **debt-to-income ratio**.

The decision rules (minimum score, max debt-to-income, loan-to-income cap, review bands) live in one small, fully unit-tested class — so the logic is transparent and easy to audit, which matters in a regulated domain like lending.

## Tech stack

| Area | Technology |
|------|------------|
| Language | Java 21 |
| Framework | Spring Boot 3.3 |
| API | REST (Spring Web), versioned under `/api/v1` |
| Persistence | Spring Data JPA / Hibernate |
| Databases | H2 (dev/test), Microsoft SQL Server (prod profile) |
| Docs | OpenAPI / Swagger UI |
| Testing | JUnit 5, Spring Boot integration tests (MockMvc) |
| Build / CI | Maven, GitHub Actions |
| Container | Docker (multi-stage build) |

## Running locally

Requires JDK 21.

```bash
mvn spring-boot:run
```

Starts on `http://localhost:8080` with an in-memory H2 database.

- Swagger UI: `http://localhost:8080/swagger-ui.html`

### Submit an application

```bash
curl -s -X POST http://localhost:8080/api/v1/loan-applications \
  -H "Content-Type: application/json" \
  -d '{
    "applicantName": "Grace Hopper",
    "amount": 20000.00,
    "termMonths": 60,
    "annualIncome": 90000.00,
    "creditScore": 780,
    "existingMonthlyDebt": 300.00,
    "employmentYears": 5
  }'
```

Response (shape):

```json
{
  "id": 1,
  "applicantName": "Grace Hopper",
  "amount": 20000.00,
  "termMonths": 60,
  "decision": "APPROVE",
  "apr": 0.0599,
  "estimatedMonthlyPayment": 386.66,
  "debtToIncomeRatio": 0.0916,
  "reasons": ["Meets all automated approval criteria"],
  "createdAt": "..."
}
```

## REST API

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/v1/loan-applications` | Submit an application, get an automated decision |
| GET | `/api/v1/loan-applications` | List applications |
| GET | `/api/v1/loan-applications/{id}` | Get one application and its decision |

## Decision rules (summary)

| Rule | Threshold |
|------|-----------|
| Minimum credit score | 600 (below → DECLINE) |
| Manual-review score band | 600–659 → REFER |
| Maximum debt-to-income | 0.43 (above → DECLINE) |
| Review debt-to-income band | above 0.36 → REFER |
| Maximum loan-to-income | 5× annual income |
| Minimum employment | under 1 year → REFER |

## Tests

```bash
mvn test
```

- `DecisionEngineTest` — unit tests covering approve / decline (low score) / decline (high DTI) / refer, plus the amortization math.
- `LoanControllerIntegrationTest` — boots the app and drives the REST API end to end (decision returned + persisted, and validation rejects bad input).

CI runs `mvn verify` on every push (`.github/workflows/ci.yml`).

## Production database (MSSQL)

```bash
export DB_URL="jdbc:sqlserver://<host>:1433;databaseName=loans;encrypt=true;trustServerCertificate=true"
export DB_USERNAME="<user>"
export DB_PASSWORD="<password>"
java -jar target/loan-credit-service-1.0.0.jar --spring.profiles.active=prod
```

## Docker

```bash
docker build -t loan-credit-service .
docker run -p 8080:8080 loan-credit-service
```
