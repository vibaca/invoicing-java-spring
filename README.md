# Invoicing System - Java Spring Boot Implementation

A comprehensive invoicing system built with **Java 21** and **Spring Boot 3.3**, implementing **Domain-Driven Design (DDD)**, **Hexagonal Architecture**, **CQRS**, and **Event-Driven Architecture**.

> **📢 Recent Update (March 4, 2026)**: The presentation layer has been refactored to follow the **controller-per-use-case pattern** for better maintainability and SOLID principles adherence. See [REFACTORING_SUMMARY.md](documentation/REFACTORING_SUMMARY.md) and [Documentation Index](documentation/DOCUMENTATION_INDEX.md) for details.

## Table of Contents

- [Overview](#overview)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Project Structure](#project-structure)
- [API Documentation](#api-documentation)
- [Testing](#testing)
- [Code Quality](#code-quality)
- [Docker](#docker)
- [Makefile Commands](#makefile-commands)
- [Documentation](#documentation)

## Overview

This project is a **learning and reference implementation** of an invoicing system that demonstrates:

- **Domain-Driven Design (DDD)**: Rich domain models with aggregates, value objects, and domain events
- **Hexagonal Architecture**: Clear separation between domain, application, infrastructure, and presentation layers
- **CQRS**: Separate command and query models for write and read operations
- **Event-Driven Architecture**: Asynchronous event processing with RabbitMQ
- **SOLID Principles**: Applied throughout all layers

## Architecture

The system follows a **Hexagonal Architecture** (Ports & Adapters) with the following layers:

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│    (REST Controllers, OpenAPI)          │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Application Layer               │
│    (Commands, Queries, Handlers)        │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Domain Layer                    │
│    (Aggregates, Value Objects, Events)  │
└─────────────────────────────────────────┘
                    ↓
┌─────────────────────────────────────────┐
│         Infrastructure Layer            │
│    (JPA, Repositories, RabbitMQ)        │
└─────────────────────────────────────────┘
```

### Domain Layer

- **Aggregates**: `Invoice` (aggregate root)
- **Value Objects**: `InvoiceId`, `InvoiceNumber`, `InvoiceStatus`, `Money`, `Uuid`
- **Domain Events**: `InvoiceCreated`, `InvoiceItemAdded`, `InvoiceItemQuantityUpdated`, `InvoiceItemRemoved`
- **Repository Interfaces**: `InvoiceRepository`

### Application Layer

- **Commands**: `CreateInvoiceCommand`, `AddInvoiceItemCommand`, `RemoveInvoiceItemCommand`, `IssueInvoiceCommand`
- **Queries**: `GetInvoiceQuery`, `GetInvoiceListQuery`
- **Handlers**: Command handlers and query handlers
- **ViewModels**: `InvoiceViewModel`, `InvoiceListViewModel`

### Infrastructure Layer

- **JPA Entities**: `InvoiceEntity`, `InvoiceItemEntity`
- **Repositories**: `JpaInvoiceRepositoryAdapter` (JPA implementation)
- **Event Bus**: `RabbitMQEventBus`
- **Database**: PostgreSQL 16
- **Message Broker**: RabbitMQ 3

### Presentation Layer

- **REST Controllers**: Following **controller-per-use-case pattern**
  - `CreateInvoiceController`
  - `GetInvoiceController`
  - `GetInvoiceListController`
  - `AddInvoiceItemController`
  - `UpdateInvoiceItemQuantityController`
  - `RemoveInvoiceItemController`
  - `IssueInvoiceController`
- **Exception Handling**: `GlobalExceptionHandler` with `@RestControllerAdvice`
- **OpenAPI/Swagger**: Auto-generated API documentation

> **Note**: The presentation layer follows the **Single Responsibility Principle** where each controller handles exactly one use case (one command or query handler). See [REFACTORING_SUMMARY.md](documentation/REFACTORING_SUMMARY.md) for details.

## Technologies

- **Java**: 21 (LTS)
- **Spring Boot**: 3.3.5
- **Spring Data JPA**: For persistence
- **PostgreSQL**: 16 (Database)
- **RabbitMQ**: 3 (Message Broker)
- **Flyway**: Database migrations
- **OpenAPI/Swagger**: API documentation
- **JUnit 5**: Unit testing
- **Cucumber**: BDD acceptance testing
- **Checkstyle**: Code style checking
- **SpotBugs**: Static analysis
- **JaCoCo**: Code coverage
- **Maven**: Build tool
- **Docker & Docker Compose**: Containerization

## Prerequisites

- **Docker** and **Docker Compose** installed
- **Java 21** (if running locally without Docker)
- **Maven 3.9+** (if running locally without Docker)

## Getting Started

### 1. Clone and Navigate

```bash
cd invoicing-java-spring
```

### 2. Complete Setup

Run the complete setup command:

```bash
make setup
```

This will:
- Build Docker images
- Install dependencies
- Run database migrations
- Start all containers

### 3. Verify Installation (Optional)

After setup, run the complete verification suite to ensure everything works:

```bash
make verify
```

This will:
- Run code quality checks (Checkstyle, SpotBugs, Code Coverage)
- Run all tests (unit + Integration + acceptance)

This runs setup followed by full verification in a single step.

### 4. Access the Application

- **API**: http://localhost:8081/api/invoices
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8081/api-docs
- **RabbitMQ Management**: http://localhost:15673 (user: `rabbitmq_user`, pass: `rabbitmq_pass`)

### 5. Check Services Status

```bash
make check
```

## Project Structure

```
invoicing-java-spring/
├── src/
│   ├── main/
│   │   ├── java/com/invoicing/
│   │   │   ├── domain/              # Domain Layer (DDD)
│   │   │   │   ├── invoice/         # Invoice aggregate
│   │   │   │   │   ├── Invoice.java
│   │   │   │   │   ├── InvoiceItem.java
│   │   │   │   │   ├── valueobject/
│   │   │   │   │   ├── event/
│   │   │   │   │   └── repository/
│   │   │   │   └── shared/          # Shared domain concepts
│   │   │   ├── application/         # Application Layer (CQRS)
│   │   │   │   ├── command/
│   │   │   │   ├── query/
│   │   │   │   └── query/viewmodel/
│   │   │   ├── infrastructure/      # Infrastructure Layer
│   │   │   │   ├── persistence/
│   │   │   │   ├── eventbus/
│   │   │   │   └── config/
│   │   │   └── presentation/        # Presentation Layer
│   │   │       └── controller/
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/        # Flyway migrations
│   └── test/
│       ├── java/com/invoicing/
│       └── resources/
│           └── features/            # Cucumber features
├── docker/
│   └── Dockerfile
├── docker-compose.yml
├── pom.xml
├── Makefile
├── checkstyle.xml
├── spotbugs-exclude.xml
└── README.md
```

## API Documentation

### Available Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/invoices` | Create a new invoice |
| `GET` | `/api/invoices/{id}` | Get invoice by ID |
| `GET` | `/api/invoices` | List invoices (paginated) |
| `POST` | `/api/invoices/{id}/items` | Add item to invoice |
| `PATCH` | `/api/invoices/{id}/items/{itemIndex}` | Update item quantity in draft invoice |
| `DELETE` | `/api/invoices/{id}/items/{itemIndex}` | Remove item from draft invoice |
| `POST` | `/api/invoices/{id}/issue` | Issue invoice |

### Create Invoice

```bash
POST /api/invoices
Content-Type: application/json

{
  "invoiceNumber": "INV-2025-001",
  "customerId": "550e8400-e29b-41d4-a716-446655440000",
  "issueDate": "2025-01-25",
  "dueDate": "2025-02-25"
}
```

### Get Invoice

```bash
GET /api/invoices/{id}
```

### List Invoices

```bash
GET /api/invoices?page=1&limit=10
```

### Add Item to Invoice

```bash
POST /api/invoices/{id}/items
Content-Type: application/json

{
  "productId": "550e8400-e29b-41d4-a716-446655440000",
  "description": "Product description",
  "quantity": 2,
  "unitPrice": 99.99
}
```

### Update Item Quantity

```bash
PATCH /api/invoices/{id}/items/{itemIndex}
Content-Type: application/json

{
  "quantity": 5
}
```

**Note:** Item quantity can only be updated in invoices in `draft` status. The total amount is recalculated automatically.

**Example:**
```bash
PATCH /api/invoices/abc-123/items/0
Content-Type: application/json

{"quantity": 5}
```

### Remove Item from Invoice

```bash
DELETE /api/invoices/{id}/items/{itemIndex}
```

**Note:** Items can only be removed from invoices in `draft` status.

**Example:**
```bash
DELETE /api/invoices/abc-123/items/0
```

### Issue Invoice

```bash
POST /api/invoices/{id}/issue
```

For complete API documentation, visit: **http://localhost:8081/swagger-ui.html**

## Invoice Status and Business Rules

### Invoice Statuses

The system supports four invoice statuses:

- **`draft`**: Initial status when an invoice is created. Items can be added or removed.
- **`issued`**: Invoice has been sent to the customer. Items cannot be modified. Can be marked as paid or cancelled.
- **`paid`**: Invoice has been paid by the customer. No further modifications allowed.
- **`cancelled`**: Invoice has been cancelled. No further modifications allowed.

### Status Transitions

```
DRAFT → ISSUED → PAID
  ↓         ↓
CANCELLED  CANCELLED
```

### Business Rules

1. **Item Management**:
   - Items can only be added, removed, or have their quantity updated when the invoice is in `draft` status
   - Once issued, items are locked and cannot be modified

2. **Invoice Issuance**:
   - An invoice must have at least one item before it can be issued
   - An invoice cannot be issued twice

3. **Payment**:
   - An invoice must be in `issued` status before it can be marked as `paid`
   - Once paid, no further changes are allowed

4. **Cancellation**:
   - Invoices can be cancelled from `draft` or `issued` status
   - Paid invoices cannot be cancelled

## Testing

The project uses a **separate test database** (`invoicing_test_db`) for acceptance tests. It is **created at the start** and **dropped at the end** of Cucumber runs. Development data (`invoicing_db`) is never mixed with test data. See [TESTING.md](documentation/TESTING.md) for details.

### Test Database Isolation

- **Development**: `invoicing_db` (migrations, app runtime)
- **Tests**: `invoicing_test_db` (Cucumber only; created before runs, dropped after)
- **Unit tests**: No database

### Unit Tests

```bash
make test-unit
```

Runs JUnit 5 unit tests for domain logic. No database. Excludes Cucumber.

### Acceptance Tests (Cucumber)

```bash
make test-cucumber
```

Runs Cucumber BDD acceptance tests. **Automatically**:

1. Creates `invoicing_test_db` (or recreates it)
2. Runs Cucumber against the test database
3. Drops `invoicing_test_db` when finished

Requires PostgreSQL and RabbitMQ to be running (`make up` or `docker-compose up -d`).

Tests use **only** the test database (`invoicing_test_db`). The Makefile overrides `SPRING_DATASOURCE_URL` and `SPRING_PROFILES_ACTIVE` via `-e` when running Cucumber, so the app (which uses `invoicing_db`) never sees test data.

### Reinitialize development database

To **reset** the development database (`invoicing_db`): terminate connections, drop it, create it, and run migrations:

```bash
make db-reset
```

Use this when you need a clean development database (e.g. after schema changes or to wipe data). Requires PostgreSQL to be running. The test database (`invoicing_test_db`) is not affected.

### All Tests

```bash
make test
```

Runs unit tests, then Cucumber (with test DB create → run → drop).

## Code Quality

The project includes comprehensive code quality tools:

### Checkstyle

```bash
make checkstyle
```

Validates code style according to `checkstyle.xml` configuration. Uses Checkstyle 10.15.0.

### SpotBugs

```bash
make spotbugs
```

Performs static analysis to detect potential bugs. Uses SpotBugs 4.9.8.2. Some warnings are excluded in `spotbugs-exclude.xml` for justified cases (e.g., JPA entity relationships, Spring bean dependencies).

### Code Coverage

```bash
make coverage
```

Generates JaCoCo coverage report in `target/site/jacoco/`.

## Docker

### Start Services

```bash
make up
```

### Stop Services

```bash
make down
```

### View Logs

```bash
make logs
```

### Container Status

```bash
make status
```

## Makefile Commands

| Command | Description |
|---------|-------------|
| `make help` | Show all available commands |
| `make setup` | Complete setup (build, install, migrate, start) |
| `make setup-verify` | Setup followed by full verification (quality + tests) |
| `make verify` | Run full verification (quality first, then tests) |
| `make quality` | Run code quality checks (checkstyle, spotbugs, coverage) |
| `make install` | Install Maven dependencies |
| `make build` | Build Docker images |
| `make up` | Start all containers |
| `make down` | Stop all containers |
| `make test` | Run all tests (unit + Cucumber with test DB lifecycle) |
| `make test-unit` | Run unit tests only (no database) |
| `make test-cucumber` | Run Cucumber (create test DB → run → drop test DB) |
| `make test-db-create` | Create test database `invoicing_test_db` |
| `make test-db-drop` | Drop test database |
| `make migrate` | Run database migrations (development DB) |
| `make migrate-test` | Run migrations on test database |
| `make db-reset` | Reinitialize development DB (drop, create, migrate) |
| `make checkstyle` | Run Checkstyle |
| `make spotbugs` | Run SpotBugs |
| `make coverage` | Generate coverage report |
| `make clean` | Clean build artifacts |
| `make logs` | Show container logs |
| `make status` | Show container status |
| `make check` | Check if services are running |
| `make reset` | Complete reset (remove containers, images, volumes) |

## Documentation

Detailed documentation is available in the `documentation/` folder:

- **ARCHITECTURE.md**: Detailed architecture documentation
- **API_SPECIFICATION.md**: Complete API specification
- **TESTING.md**: Test database isolation, create/drop lifecycle, and running tests

## Port Configuration

This implementation uses **port 8081** to avoid conflicts with the Symfony implementation (port 8080):

- **Application**: http://localhost:8081
- **PostgreSQL**: localhost:5433
- **RabbitMQ**: localhost:5673
- **RabbitMQ Management**: http://localhost:15673

## Development

### Running Locally (without Docker)

1. Start PostgreSQL and RabbitMQ:
   ```bash
   docker-compose up -d postgres rabbitmq
   ```

2. Run the application:
   ```bash
   mvn spring-boot:run
   ```

### Database Migrations

Migrations are managed by Flyway and run automatically on startup. To manually run migrations:

```bash
make migrate
```

## License

MIT License

## Contributing

This is a learning project. Feel free to study, modify, and use it as a reference for your own implementations.
