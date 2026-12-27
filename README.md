# EventStorming DDD Platform

A distributed, domain-driven design (DDD) event-storming workspace for teams. Participants can create boards, add **actors**, **commands**, and **events**, link the elements, validate the resulting model, and generate a Mermaid diagram.

The project is also a practical reference implementation of a microservice architecture using Spring Boot, Kafka, CQRS, the transactional outbox pattern, a saga, resilience patterns, and end-to-end observability.

## Architecture

```mermaid
flowchart LR
    Client[Client]
    Gateway[API Gateway]
    Board[Board Service<br/>write model]
    Modeling[Modeling Service<br/>read model + linter]
    Export[Export Service<br/>Mermaid renderer]
    Kafka[(Apache Kafka)]
    H2B[(Board H2)]
    H2M[(Modeling H2)]
    H2E[(Export H2)]

    Client --> Gateway
    Gateway -->|boards / sagas| Board
    Gateway -->|lint| Modeling
    Gateway -->|export| Export

    Board <-->|commands and replies| Kafka
    Modeling <-->|board events / saga replies| Kafka
    Export <-->|saga commands / replies| Kafka

    Board --- H2B
    Modeling --- H2M
    Export --- H2E
```

### Microservices

| Service          | Port | Responsibility                                                                           |
| ---------------- | ---: | ---------------------------------------------------------------------------------------- |
| API Gateway      | 8080 | Routes REST traffic, exposes Swagger/OpenAPI, applies circuit breakers and 503 fallbacks |
| Board Service    | 8081 | Owns boards, notes, links, and the board finalization saga                               |
| Modeling Service | 8082 | Builds a CQRS read projection and validates event-storming rules                         |
| Export Service   | 8083 | Persists and serves generated Mermaid diagrams                                           |
| Kafka            | 9092 | Transports event, command, and saga messages                                             |
| Prometheus       | 9090 | Scrapes Spring Boot metrics                                                              |
| Tempo            | 3200 | Stores distributed traces                                                                |
| Grafana          | 3000 | Displays metrics and traces; login: `admin` / `admin`                                    |

## Domain-Driven Design

### Bounded contexts

- **Board** owns the aggregate root, every change to the board goes through it.
- **Modeling** rebuilds and in-memory snapshot from events and apply linting rules to the model.
- **Export** translates a board snapshot into Mermaid syntax.

### Ubiquitous language

The board aggregate recognizes these domain concepts:

- **Board**: an event-storming session with `OPEN`, `LOCKED`, and `FINALIZED` states.
- **Note**: an actor, command, or event.
- **Link**: a domain relationship between notes.
- **Domain event**: a record of something that happened, such as `NoteAdded`, `BoardLocked`, or `BoardFinalized`.
- **Saga**: the distributed `FinalizeBoard` process.

The aggregate enforces key invariants:

- Board names must not be blank.
- Note text must contain 1 to 140 characters.
- A note cannot link to itself.
- Links are limited to `ACTOR -> COMMAND` and `COMMAND -> EVENT`.
- A board can only be edited while it is open.
- A locked board is unlocked by saga compensation or finalized after a successful export.

## Clean Architecture

The services organize code around dependency direction rather than database or framework classes:

```text
domain/       Pure business rules and aggregate state
application/  Use cases, application handlers, ports, and orchestration
adapter/      REST, JPA, Kafka, and renderer implementations
bootstrap/    Spring Boot startup and infrastructure wiring
```

## CQRS

The board platform separates command and read responsibilities:

- **Write side**: Board Service accepts commands and changes the `Board` aggregate.
- **Domain events**: Board changes emit `board.events`.
- **Read side**: Modeling Service consumes those events and creates note/link projection entities.
- **Queries**:
  - `GET /boards/{id}/lint` reads the modeling projection.
  - `GET /boards/{id}/export` reads the export projection.

The modeling projection is rebuilt only from board events; it is separate from the board aggregate's relational model.

## Kafka message flow

Kafka topics separate domain notifications from saga command and reply traffic:

| Topic                 | Producer         | Consumer         | Purpose                        |
| --------------------- | ---------------- | ---------------- | ------------------------------ |
| `board.events`        | Board Service    | Modeling Service | Board domain-event projection  |
| `saga.validate.cmd`   | Board Service    | Modeling Service | Request model validation       |
| `saga.validate.reply` | Modeling Service | Board Service    | Validation success or findings |
| `saga.export.cmd`     | Board Service    | Export Service   | Generate a Mermaid snapshot    |
| `saga.export.reply`   | Export Service   | Board Service    | Export success or failure      |

Messages use a shared `MessageEnvelope` containing:

- `messageId`
- `type`
- `aggregateId`
- `payload`

Payload values are JSON contracts from the `contracts` module. Kafka keys use the saga or board ID where correlation is needed.

## Transactional Outbox

Board Service uses the transactional outbox pattern before publishing integration messages:

1. A transaction changes the board or saga.
2. The application records a serialized `MessageEnvelope` in the outbox table.
3. A scheduled dispatcher claims due rows.
4. Kafka delivery is attempted.
5. The row is marked published or scheduled for retry.

The dispatcher uses leases, batch sizes, exponential backoff with jitter, and bounded backoff. This prevents a database commit and Kafka delivery from becoming an unsafe single distributed transaction.

## Finalization Saga

`POST /boards/{id}/finalize` starts the `FinalizeBoard` saga. The board is locked first and the saga moves through a persistent state machine:

```mermaid
stateDiagram-v2
    [*] --> VALIDATING: Saga starts
    VALIDATING --> EXPORTING: ModelValidated
    VALIDATING --> FAILED: ModelRejected
    EXPORTING --> COMPLETED: ExportGenerated
    EXPORTING --> FAILED: ExportFailed
    FAILED --> [*]: Board unlocked
    COMPLETED --> [*]: Board finalized
```

1. Board Service locks the board.
2. Board Service publishes `ValidateModel`.
3. Modeling Service consumes board events and lints the projection.
4. If valid, it replies `ModelValidated`.
5. Board Service creates a `BoardSnapshot` and publishes `GenerateExport`.
6. Export Service renders and stores Mermaid output.
7. A success replies `ExportGenerated`; a failure replies `ExportFailed`.
8. Board Service completes the board or compensates by unlocking it.

## Resilience patterns

The project demonstrates several resilience mechanisms:

- **Circuit breaker** on Gateway routes for board, modeling, and export calls.
- **Retry** in the export renderer.
- **Circuit breaker** in the export renderer.
- **Transactional inbox** to deduplicate Kafka replays.
- **Outbox leases and retries** to tolerate Kafka outages.
- **Kafka send timeouts** to avoid waiting indefinitely.
- **Backend compensation** that unlocks a board when finalization fails.

## Technology stack

- Java 21
- Spring Boot 3.3.5
- Spring Cloud Gateway
- Spring Data JPA
- H2 in-memory databases
- Apache Kafka
- Resilience4j
- Springdoc OpenAPI / Swagger UI
- Micrometer and Prometheus
- OpenTelemetry tracing
- Grafana Tempo
- Grafana
- Maven

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker with Docker Compose

For local dependency-free Java builds, Maven resolves packages from Maven Central.

## Quick start

### 1. Start infrastructure

From the repository root:

```bash
docker compose up -d
```

This starts Kafka, the OpenTelemetry Collector, Tempo, Prometheus, and Grafana.

### 2. Build all modules

```bash
mvn clean package
```

### 3. Start the services

Run each service in a separate terminal:

```bash
mvn spring-boot:run -pl board-service
mvn spring-boot:run -pl modeling-service
mvn spring-boot:run -pl export-service
mvn spring-boot:run -pl gateway
```

### 4. Open the APIs

| Tool               | URL                                   |
| ------------------ | ------------------------------------- |
| Gateway Swagger UI | http://localhost:8080/swagger-ui.html |
| Board OpenAPI      | http://localhost:8081/v3/api-docs     |
| Modeling OpenAPI   | http://localhost:8082/v3/api-docs     |
| Export OpenAPI     | http://localhost:8083/v3/api-docs     |
| Prometheus         | http://localhost:9090                 |
| Grafana            | http://localhost:3000                 |

## Observability

Every Spring service exposes:

- `/actuator/health`
- `/actuator/info`
- `/actuator/prometheus`

### Metrics

Prometheus scrapes all four applications every five seconds. Grafana is preconfigured with Prometheus and Tempo data sources and a services dashboard.

### Distributed tracing

Services export OTLP traces to `localhost:4318/v1/traces`. The OpenTelemetry Collector forwards those traces to Tempo. Kafka producer and listener observation is enabled in Board, Modeling, and Export.

Open Grafana at http://localhost:3000, then explore traces through the Tempo data source.

## Project structure

```text
DDD-project/
├── contracts/             Shared Kafka envelopes and saga contracts
├── board-service/         Board aggregate, outbox, inbox, and finalization saga
├── modeling-service/      CQRS projection and model linter
├── export-service/        Mermaid export application and adapter
├── gateway/               Spring Cloud Gateway and circuit-breaker fallbacks
├── observability/         Prometheus, Tempo, OTEL, and Grafana configuration
├── docker-compose.yml     Local infrastructure
└── pom.xml                Maven reactor build
```

## Repository status notes

- Databases are in-memory H2 instances and reset when services restart.
- Kafka infrastructure is local and has a single broker.
- There is no authentication or authorization layer yet.
- Mermaid rendering is an in-process adapter, not a call to an external Mermaid engine.
- Exported diagrams are available only after a successful finalization saga.
