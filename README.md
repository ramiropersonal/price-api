# Prices API

A Spring Boot REST service that answers one simple question: *given a brand, a product, and a moment in time, what price applies?*

---

## The Problem

An e-commerce company stores prices in a table called `PRICES`. A product can have multiple overlapping price windows, each with a priority. The rule is simple: when two windows overlap, the one with the higher priority wins.

---

## Decisions Made

### Why Spring Boot + H2?

Spring Boot was the obvious choice because the requirement asked for a REST endpoint backed by an in-memory database. H2 fits perfectly — it spins up with the app, gets seeded by `data.sql`, and disappears on shutdown. No external setup needed.

### Why the Strategy Pattern for price selection?

When the repository returns multiple candidate prices for a given date, something has to decide which one wins. The naive approach is an `if/else` inside `PriceService`. That works until the business rule changes — and price rules change.

By putting the selection logic behind a `PriceSelectionStrategy` interface, swapping the algorithm means writing a new class and wiring it in, with zero changes to the service or controller. The current implementation (`HighestPrioritySelectionStrategy`) picks the candidate with the highest `PRIORITY` value. If tomorrow the rule becomes *lowest price wins*, or *newest start date wins*, the service never needs to know.

### Why Java Records for the response DTO?

A regular class would need a constructor, getters, `equals`, `hashCode`, and `toString` — none of which carry any logic, they just exist to satisfy Java's ceremony. A record declares all of that in one line.

Beyond boilerplate, immutability matters here: a response object is created once, serialized, and forgotten. There is no reason for it to be mutable, and mutable DTOs have a habit of accumulating accidental setters that get called from unexpected places. With a record, that class of bug is impossible.

### Why constructor injection everywhere?

Field injection (`@Autowired` on a private field) hides dependencies — you cannot tell what a class needs without reading its full body. It also makes the class untestable without a Spring context, because there is no way to pass a mock from outside.

Constructor injection flips both of those: the constructor signature is the contract, and you can instantiate the class in a plain unit test by passing whatever you need. If a constructor grows to six parameters, that is a signal the class is doing too much — a useful design pressure that field injection silently absorbs.

### Explicit constructor in `Price` instead of reflection

`Price` exposes a public constructor that takes all eight business fields. The JPA requirement for a no-arg constructor is satisfied with a `protected Price()` that Hibernate uses internally but is invisible to application code.

The alternative — leaving only the default no-arg constructor and populating fields via reflection in tests — works but is fragile: rename a field and the test breaks at runtime, not at compile time. With the explicit constructor, the compiler catches any mismatch immediately.

### No custom exception handler (yet)

When no price is found, the controller returns a plain `404`. That's clean enough for this scope. A global `@ControllerAdvice` would be the next step if the API grew to need consistent error bodies.

---

## Project Structure

```
src/
├── main/
│   ├── java/com/prices/
│   │   ├── PricesApplication.java
│   │   ├── controller/PriceController.java
│   │   ├── dto/PriceResponse.java
│   │   ├── model/Price.java
│   │   ├── repository/PriceRepository.java
│   │   └── service/
│   │       ├── PriceService.java
│   │       └── strategy/
│   │           ├── PriceSelectionStrategy.java          ← interface
│   │           └── HighestPrioritySelectionStrategy.java ← implementation
│   └── resources/
│       ├── application.properties
│       └── data.sql
└── test/
    └── java/com/prices/
        ├── PriceControllerIntegrationTest.java  ← 6 scenarios (5 happy path + 404)
        └── strategy/
            └── HighestPrioritySelectionStrategyTest.java ← unit tests
```

---

## Running the app

```bash
mvn spring-boot:run
```

The H2 console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:pricesdb`).

---

## API

```
GET /prices?brandId={brandId}&productId={productId}&date={ISO datetime}
```

**Example:**

```bash
curl "http://localhost:8080/prices?brandId=1&productId=35455&date=2020-06-14T16:00:00"
```

**Response:**

```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00",
  "endDate": "2020-06-14T18:30:00",
  "price": 25.45,
  "currency": "EUR"
}
```

Returns `404` if no price is applicable for the given parameters.

---

## Running the tests

```bash
mvn test
```

The test suite covers:

| Test | Date/Time          | Expected price list | Expected price | Expected status |
|------|--------------------|---------------------|----------------|-----------------|
| 1    | 2020-06-14 10:00   | 1                   | 35.50          | 200             |
| 2    | 2020-06-14 16:00   | 2                   | 25.45          | 200             |
| 3    | 2020-06-14 21:00   | 1                   | 35.50          | 200             |
| 4    | 2020-06-15 10:00   | 3                   | 30.50          | 200             |
| 5    | 2020-06-16 21:00   | 4                   | 38.95          | 200             |
| 6    | 2019-01-01 00:00   | —                   | —              | 404             |

Plus three unit tests for the selection strategy in isolation (multiple candidates, single candidate, empty list). **9 tests total, all green.**
