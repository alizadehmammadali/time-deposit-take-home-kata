# Solution

[![CI](https://github.com/alizadehmammadali/time-deposit-take-home-kata/actions/workflows/ci.yml/badge.svg)](https://github.com/alizadehmammadali/time-deposit-take-home-kata/actions/workflows/ci.yml)

Java 17+, Spring Boot 4.2, PostgreSQL, Flyway, OpenAPI (contract-first), Testcontainers.
Everything lives in [`java/`](java).

## Run it

Requirements: JDK 17 or newer, Maven 3.9+, Docker running.

```bash
cd java
mvn spring-boot:run
```

Spring Boot starts PostgreSQL from `compose.yaml`, Flyway creates the tables and loads the demo
data from `db/seed`, and the API listens on `http://localhost:8080`.

## Call the endpoints with Swagger

Open **http://localhost:8080/swagger-ui.html**. It shows the contract in
`src/main/resources/static/openapi/time-deposits.yaml`.

1. **Retrieve all time deposits:** open `GET /time-deposits`, click **Try it out**, then
   **Execute**. Each deposit has `id`, `planType`, `balance`, `openedDate`,
   `lastInterestAppliedDate` and `withdrawals`.
2. **Update all balances:** open `POST /time-deposits/balance-updates`, click **Try it out**,
   optionally enter `asOfDate` (for example `2026-12-31`), then **Execute**. Leave `asOfDate`
   empty to use today. The response shows the deposits after the update.

The same calls with curl:

```bash
curl http://localhost:8080/time-deposits
curl -X POST "http://localhost:8080/time-deposits/balance-updates?asOfDate=2026-12-31"
curl -X POST http://localhost:8080/time-deposits/balance-updates
```

Health check (not one of the two endpoints): `http://localhost:8080/actuator/health`.

## Run the tests

```bash
cd java
mvn verify
```

Docker must be running for the integration tests.

| Test | What it proves |
|------|----------------|
| `TimeDepositCalculatorTest` | The calculator's results are unchanged. Written against the original code before any refactoring; every expected balance is a literal. |
| `InterestPlansTest` | Plans are looked up by type, and a new plan can be added without changing the calculator. |
| `TimeDepositServiceTest` | The use cases load, calculate, save and attach withdrawals. |
| `TimeDepositApiIntegrationTest` | Both endpoints end to end against PostgreSQL: persistence, the default date, repeated runs. |
| `ApiSurfaceTest` | The application exposes exactly two endpoints. |
| `HexagonalArchitectureTest` | ArchUnit: dependencies point inwards (adapters → application → domain) and the domain has no framework dependencies. |

## Design

Hexagonal architecture:

```
adapter/in/web          REST controller, implements the interface generated from the OpenAPI contract
application/port/in     use cases: RetrieveTimeDepositsUseCase, UpdateBalancesUseCase
application/service     TimeDepositService, the transaction boundary
application/port/out    TimeDepositRepository, WithdrawalRepository
adapter/out/persistence JDBC implementations of the repositories
domain                  TimeDeposit, Withdrawal, TimeDepositCalculator
domain/interest         InterestPlan strategy, one class per plan, InterestPlans registry
```

- **Contract first.** `openapi-generator-maven-plugin` generates the API interface and DTOs from
  `time-deposits.yaml` at build time; the controller implements that interface, so the code
  cannot drift from the contract.
- **Calculator kept, made extensible.** The if/else chain became one `InterestPlan` per plan
  type. A new plan, or a richer rule (tiers, withdrawal penalties), is a new class registered in
  `InterestPlans`; the calculator does not change. The arithmetic keeps the original order and
  rounding.
- **How the results were protected.** First the placeholder test was replaced by
  characterization tests run against the untouched code. Then the calculator was refactored with
  those tests unchanged. As an extra check, the refactored and the original calculator were run
  on the same 2,000,000 random inputs and gave bit-identical results (a one-off check, not part
  of the test suite).
- **Security fixes:** Tomcat and the PostgreSQL driver are pinned to 11.0.29 and 42.7.15, newer
  than the versions Spring Boot 4.2.0 manages, to pick up fixes for CVE-2026-116561,
  CVE-2026-118028 and CVE-2026-134841/134842. The pins can go once Boot ships these versions.
- **Errors** follow RFC 9457 problem details (`application/problem+json`), documented in the contract.
- **Continuous integration:** GitHub Actions runs `mvn verify` (including Testcontainers) on
  Java 17 and Java 25 on every push.
- **Plain JDBC** with `NamedParameterJdbcTemplate`: two simple tables and quoted camelCase names
  do not need JPA.

See [`ASSUMPTIONS.md`](ASSUMPTIONS.md) for the decisions the brief leaves open and
[`AI_USAGE.md`](AI_USAGE.md) for how AI was used.
