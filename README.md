# Prices API

A Spring Boot REST service that answers one simple question: *given a brand, a product, and a moment in time, what price applies?*

---

## The Problem

An e-commerce company stores prices in a table called `PRICES`. A product can have multiple overlapping price windows, each with a priority. The rule is simple: when two windows overlap, the one with the higher priority wins.

---

## Decisions Made

### Why Spring Boot + H2?

Spring Boot was the obvious choice because the requirement asked for a REST endpoint backed by an in-memory database. H2 fits perfectly — it spins up with the app, gets seeded by `data.sql`, and disappears on shutdown. No external setup needed.

### The Strategy Pattern for price selection

When the repository returns multiple candidate prices for a given date, something has to decide which one wins. That logic lives behind a `PriceSelectionStrategy` interface. The current implementation (`HighestPrioritySelectionStrategy`) just picks the candidate with the highest `PRIORITY` value.

Why a Strategy? The business rule today is *highest priority wins*, but that could change — maybe tomorrow it's lowest price, or newest start date. By isolating the selection logic behind an interface, swapping the algorithm means writing a new class and wiring it in, with zero changes to the service or controller.

### Java Records for the response DTO

`PriceResponse` is a Java record. Records are immutable by design, which is exactly what you want for a response object that gets serialized and sent over the wire. No setters, no accidental mutation, and a lot less boilerplate.

### Constructor injection everywhere

All dependencies are injected through constructors, never through field injection. This makes the classes easier to test (you can hand them whatever mock you need) and makes dependencies explicit — you can see everything a class needs just by looking at its constructor.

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
        ├── PriceControllerIntegrationTest.java  ← 5 required scenarios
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

| Test | Date/Time          | Expected price list | Expected price |
|------|--------------------|---------------------|----------------|
| 1    | 2020-06-14 10:00   | 1                   | 35.50          |
| 2    | 2020-06-14 16:00   | 2                   | 25.45          |
| 3    | 2020-06-14 21:00   | 1                   | 35.50          |
| 4    | 2020-06-15 10:00   | 3                   | 30.50          |
| 5    | 2020-06-16 21:00   | 4                   | 38.95          |

Plus three unit tests for the selection strategy in isolation (multiple candidates, single candidate, empty list).
