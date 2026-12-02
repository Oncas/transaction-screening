# Transaction screening API

A small Spring Boot service that screens incoming payments for signs of
fraud. Payments come in over REST, a set of rules checks each one, and every
suspicious payment opens a case that an investigator works through from
OPEN to CLOSED.

The rules are simple example rules that show the structure. They are not a
real fraud model.

## Running it

Requirements: Java 21. Maven comes with the project (`./mvnw`), and the
database is an in-memory H2, so there is nothing else to install. With
[mise](https://mise.jdx.dev), `mise install` picks up Java 21 from
`mise.toml`.

```bash
./mvnw spring-boot:run   # starts on http://localhost:8080
./mvnw test              # runs the test suite
```

The database starts empty on every run.

## Trying it out

Send a payment that is over the amount limit:

```bash
curl -i -X POST localhost:8080/transactions \
  -H 'Content-Type: application/json' \
  -d '{"accountId": "ACC-1", "amount": 20000.00, "currency": "EUR",
       "country": "LT", "occurredAt": "2026-11-27T10:00:00Z"}'
```

```
HTTP/1.1 201
{"id":1,"accountId":"ACC-1","amount":20000.00,"currency":"EUR","country":"LT","occurredAt":"2026-11-27T10:00:00Z"}
```

The sender is not told whether the payment was flagged. The case is visible
to investigators:

```bash
curl 'localhost:8080/cases?status=OPEN'
```

```json
[{"id":1,"status":"OPEN","transactionId":1,"accountId":"ACC-1",
  "amount":20000.00,"currency":"EUR","country":"LT",
  "occurredAt":"2026-11-27T10:00:00Z",
  "ruleHits":[{"rule":"LARGE_AMOUNT","reason":"Amount 20000.00 EUR is over 10000.00"}]}]
```

Take the case into review, then close it:

```bash
curl -X PATCH localhost:8080/cases/1 \
  -H 'Content-Type: application/json' -d '{"status": "IN_REVIEW"}'
curl -X PATCH localhost:8080/cases/1 \
  -H 'Content-Type: application/json' -d '{"status": "CLOSED"}'
```

A move the flow does not allow is refused:

```bash
curl -X PATCH localhost:8080/cases/1 \
  -H 'Content-Type: application/json' -d '{"status": "OPEN"}'
```

```json
{"detail":"A case cannot move from CLOSED to OPEN","status":409,"title":"Conflict"}
```

## API

| Method | Path | Purpose | Responses |
|---|---|---|---|
| POST | `/transactions` | Submit a payment for screening | 201, 400 |
| GET | `/cases` | List cases, optionally `?status=OPEN` | 200, 400 |
| PATCH | `/cases/{id}` | Move a case to `{"status": "..."}` | 200, 400, 404, 409 |

A payment needs `accountId`, a positive `amount` with at most two decimals,
a `currency` such as `EUR`, a `country` such as `LT`, and an `occurredAt`
time that is not in the future.

Errors use the problem detail format (RFC 9457). Validation errors also list
each rejected field:

```json
{"detail":"Invalid request content.","status":400,"title":"Bad Request",
 "errors":["amount: must not be null"]}
```

## Rules

| Rule | Flags a payment when |
|---|---|
| `LARGE_AMOUNT` | the amount is over 10,000 |
| `VELOCITY` | the account already made 5 payments in the 10 minutes before it |
| `NEW_COUNTRY` | the account has history, but never in this country |

One flagged payment opens one case that lists every rule that matched.

## Case flow

```
OPEN ---> IN_REVIEW ---> CLOSED
```

No skipping, no going back. Any other move returns 409.

## Structure

```
src/main/java/com/example/screening/
  transaction/   POST /transactions: the payment entity, validation, storage
  rule/          FraudRule, the three rules, and the service that runs them
  fraudcase/     cases, their status flow, GET and PATCH /cases
  web/           one handler that turns exceptions into HTTP errors
```

Each feature package has its own controller, service, repository and DTOs.

## Design decisions

- **One class per rule.** Every rule implements `FraudRule` and is a Spring
  bean. The screening service receives all of them as a `List<FraudRule>`,
  so adding a rule means adding one class without touching existing code.
- **Rules run before the payment is saved.** The velocity and new-country
  rules compare a payment with the account's history; screening first
  means that history holds only earlier payments.
- **One database transaction per payment.** Saving the payment and opening
  its case commit together, so a flagged payment never exists without a
  case.
- **The status flow lives in the domain.** `CaseStatus` defines the allowed
  moves and `FraudCase.moveTo` enforces them, so every caller goes through
  the same check. The switch has no default branch, so a new status does
  not compile until its moves are decided.
- **DTOs instead of entities in the API.** Requests contain only what a
  client may set, and the API shape stays stable when the tables change.
- **The sender never sees the rule hits.** Returning them would let a
  sender probe the rules, for example to find the exact amount limit.
- **`BigDecimal` for money.** Floating point cannot store most decimal
  amounts exactly. Amounts are compared with `compareTo`, since `equals`
  treats `10000` and `10000.00` as different.
- **One query for the case list.** An entity graph loads each case with its
  payment and rule hits in a single query instead of one extra query per
  case.
- **Open-in-view is off.** Database access stays inside the service layer
  rather than continuing while the response is written.

## Tests

- Unit tests for each rule and for the status flow. These were written
  first; the history shows each test failing before its implementation.
- `@WebMvcTest` tests for the controllers, including every error response.
- A `@DataJpaTest` for the history queries, including the edges of the
  time window.
- An end-to-end test that sends payments over HTTP and works a case through
  to CLOSED.

## Not handled

- **Authentication.** In a real deployment the case endpoints would sit
  behind single sign-on with an investigator role, and payments would come
  from an authenticated service account.
- **Concurrent payments.** Two payments from the same account at the same
  moment do not see each other, so the velocity rule can miss one. A lock
  per account or a stream processor keyed by account would fix this.
- **Persistence.** H2 keeps everything in memory. A real deployment would
  use PostgreSQL with schema migrations (Flyway).
- **Currency.** The amount limit ignores the currency.
- **Configuration.** Rule limits are constants in the code.
- **Paging and audit.** The case list is not paged, and status changes are
  not recorded with who made them and when.
