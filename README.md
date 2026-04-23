# Midas Core — Transaction Processing System

A backend service built during the **JPMorgan Chase Software Engineering Virtual Experience** on Forage. Midas Core receives, validates, and records high-volume financial transactions using a microservice architecture.

---

## Architecture

```
Kafka Topic (trader-updates)
        │
        ▼
TransactionListener        ← consumes messages from Kafka
        │
        ▼
TransactionService         ← validates transaction, calls Incentive API
        │         │
        │         ▼
        │    IncentiveService  ← POST to external Incentive REST API
        │
        ▼
H2 Database (JPA)          ← persists TransactionRecord, updates balances
        │
        ▼
BalanceController          ← GET /balance?userId={id} on port 33400
```

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Core language |
| Spring Boot 3.2.5 | Application framework |
| Apache Kafka | Async message ingestion |
| Spring Data JPA | Database ORM |
| H2 | In-memory SQL database |
| RestTemplate | External REST API client |
| JUnit 5 + EmbeddedKafka | Integration testing |

---

## Features

- **Kafka Consumer** — listens to the `trader-updates` topic and deserializes incoming `Transaction` messages
- **Transaction Validation** — rejects transactions where the sender doesn't exist, recipient doesn't exist, or sender has insufficient balance
- **Incentive Integration** — posts each valid transaction to an external Incentive API and credits the bonus amount to the recipient (not deducted from sender)
- **Balance API** — exposes `GET /balance?userId={id}` returning a JSON `Balance` object
- **JPA Persistence** — stores validated transactions with a many-to-one relationship to sender and recipient users

---

## Project Structure

```
src/
├── main/java/com/jpmc/midascore/
│   ├── MidasCoreApplication.java       # Spring Boot entry point
│   ├── config/
│   │   └── KafkaConfig.java            # Kafka consumer & producer beans
│   ├── controller/
│   │   └── BalanceController.java      # GET /balance endpoint
│   ├── component/
│   │   ├── TransactionListener.java    # Kafka @KafkaListener
│   │   ├── TransactionService.java     # Validation + persistence logic
│   │   ├── IncentiveService.java       # Incentive API REST client
│   │   └── DatabaseConduit.java        # User persistence helper
│   ├── entity/
│   │   ├── UserRecord.java             # JPA entity: users table
│   │   └── TransactionRecord.java      # JPA entity: transaction_records table
│   ├── repository/
│   │   ├── UserRepository.java         # CRUD for UserRecord
│   │   └── TransactionRepository.java  # CRUD for TransactionRecord
│   └── foundation/
│       ├── Transaction.java            # Kafka message DTO
│       ├── Balance.java                # API response DTO
│       └── Incentive.java              # Incentive API response DTO
└── test/java/com/jpmc/midascore/
    ├── TaskOneTests.java               # Context load verification
    ├── TaskTwoTests.java               # Kafka listener verification
    ├── TaskThreeTests.java             # DB validation + persistence
    ├── TaskFourTests.java              # Incentive API integration
    └── TaskFiveTests.java              # Balance REST endpoint
```

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.6+

### Run the application

```bash
# Start the Incentive API (required for Task 4 & 5)
java -jar services/transaction-incentive-api.jar

# In a separate terminal, start Midas Core
mvn spring-boot:run
```

The service starts on **port 33400**.

### Query a user balance

```bash
curl http://localhost:33400/balance?userId=1
# Response: {"amount": 1200.23}
```

---

## Running Tests

Each test uses an embedded Kafka instance — no external Kafka setup needed.

```bash
# Run all tests
mvn test

# Run a specific task test
mvn -Dtest=TaskOneTests test
mvn -Dtest=TaskFiveTests test
```

> **Note:** TaskFourTests and TaskFiveTests require the Incentive API JAR to be running on port 8080.

---

## Configuration

`application.yml`:

```yaml
general:
  kafka-topic: trader-updates   # Kafka topic name

server:
  port: 33400                   # REST API port

spring:
  jpa:
    hibernate:
      ddl-auto: create-drop     # Schema recreated on each start (dev mode)
    defer-datasource-initialization: true
```

---

## Transaction Validation Rules

A transaction is accepted only when all three conditions are met:

1. `senderId` maps to an existing user
2. `recipientId` maps to an existing user
3. Sender's balance ≥ transaction amount

On success, the sender's balance is debited and the recipient receives the transaction amount plus any incentive bonus.

---

## Key Design Decisions

- **Separate DTO and Entity** — `Transaction` (Kafka DTO) and `TransactionRecord` (JPA entity) are kept separate to avoid coupling the messaging layer to the persistence layer
- **Incentive fail-safe** — if the Incentive API is unreachable, the transaction still processes with a zero incentive rather than failing
- **Stateless REST** — the `/balance` endpoint reads directly from the database with no caching, ensuring accuracy after every transaction

---

## Acknowledgements

Built as part of the [JPMorgan Chase Software Engineering Virtual Experience](https://www.theforage.com/simulations/jpmorgan/software-engineering-virtual-experience) on Forage.
