# Testing Strategy

## Overview

This document describes the testing strategy for the Invoicing System (Java Spring), including **test database isolation**: tests use a **separate database** (`invoicing_test_db`) that is **created at the start** of acceptance tests and **dropped at the end**. Development data (`invoicing_db`) is never mixed with test data.

## Test Database vs Development Database

| Database            | Purpose        | When used                    |
|---------------------|----------------|------------------------------|
| `invoicing_db`      | Development    | `make up`, `make migrate`, app runtime |
| `invoicing_test_db` | Tests only     | `make test-cucumber`, `make test` (Cucumber phase) |

- **Development**: Uses `invoicing_db`. Migrations, local runs, and Docker app service all use this database.
- **Tests**: Acceptance tests (Cucumber) use `invoicing_test_db`. Unit tests do not use any database.

## Test Database Lifecycle

### Create at Start, Drop at End

When you run **Cucumber** (acceptance) tests:

1. **Before tests**: The test database is **created** (or dropped and recreated if it already exists).
2. **During tests**: Cucumber runs with `@ActiveProfiles("test")` and `SPRING_DATASOURCE_URL` pointing to `invoicing_test_db`. Flyway runs migrations on this database when the Spring context starts.
3. **After tests**: The test database is **dropped**, so no test data remains.

```
make test-cucumber
    │
    ├─ test-db-create  (create invoicing_test_db)
    ├─ mvn test -Dtest=CucumberTest  (run Cucumber against test DB)
    └─ test-db-drop    (drop invoicing_test_db)
```

### Unit Tests (No Database)

Unit tests (`InvoiceTest`, `InvoiceIdTest`, etc.) **do not use the database**. They exercise domain logic only. Running `make test-unit` does **not** create or drop any database.

### All Tests (`make test`)

```bash
make test
```

Runs:

1. **Unit tests** (`make test-unit`) – no DB.
2. **Cucumber tests** (`make test-cucumber`) – create test DB → run Cucumber → drop test DB.

## Configuration

### Application Test Profile

- **`application-test.yml`** (main and test resources): Uses `invoicing_test_db` by default.
- **Environment override**: When running via Docker, `SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/invoicing_test_db` is set for Cucumber so the app container connects to the test database.

### Makefile Targets

| Target           | Description                                                                 |
|------------------|-----------------------------------------------------------------------------|
| `test-db-create` | Create `invoicing_test_db` (terminates connections, drops if exists, creates). |
| `test-db-drop`   | Terminate connections to test DB and drop it.                              |
| `migrate-test`   | Run Flyway migrations on `invoicing_test_db` only.                         |
| `db-reset`       | Reinitialize dev DB `invoicing_db` (terminate, drop, create, migrate).     |
| `test-cucumber`  | Create test DB → run Cucumber → drop test DB.                              |
| `test-unit`      | Run unit tests only (no DB).                                               |
| `test`           | Run unit tests, then Cucumber (with create/drop lifecycle).                |

## Prerequisites

- **Docker Compose**: PostgreSQL and RabbitMQ must be running (e.g. `make up` or `docker-compose up -d`).
- **Test DB lifecycle**: `test-db-create` and `test-db-drop` use `docker-compose exec postgres`, so the Postgres container must be up.

## Guarantee: Tests Never Touch Development Data

When you run `make test-cucumber` (or `make test`), we **override** the container environment so tests use **only** the test database:

- `docker-compose run -e SPRING_DATASOURCE_URL=...invoicing_test_db -e SPRING_PROFILES_ACTIVE=test app mvn test -Dtest=CucumberTest`

The app container normally uses `invoicing_db` (dev). The **test** run uses a new container with explicit `-e` overrides, so it connects to `invoicing_test_db`. The running application (e.g. `make up`) keeps using `invoicing_db`; you will **never** see test data in the app.

## Running Tests

### Unit Tests Only (No Database)

```bash
make test-unit
# or
docker-compose run --rm app mvn test
```

### Acceptance Tests (Cucumber) – With Test DB Create/Drop

```bash
make test-cucumber
```

This will:

1. Create `invoicing_test_db` (or recreate it).
2. Run Cucumber with the test profile and test DB URL.
3. Drop `invoicing_test_db` when finished (even if tests fail).

### All Tests

```bash
make test
```

Runs unit tests, then Cucumber with the create → run → drop lifecycle for the test database.

### Manual Test Database Management

```bash
make test-db-create    # Create (or recreate) test database
make migrate-test      # Run migrations on test database
make test-db-drop      # Drop test database
```

Use these when you need to inspect or reset the test database manually.

### Development database reinitialize

To **reset** the development database (`invoicing_db`): terminate connections, drop it, create it, and run migrations:

```bash
make db-reset
```

Use this when you need a clean development database (e.g. after schema changes or to wipe data). Requires PostgreSQL to be running (`make up`). This affects **only** `invoicing_db`; the test database (`invoicing_test_db`) is unchanged.

## Benefits

1. **Isolation**: Test data never mixes with development data.
2. **Reproducibility**: Each Cucumber run starts with a fresh test database.
3. **Cleanup**: No leftover test data; the test DB is removed after runs.
4. **Safety**: Development uses `invoicing_db`; tests use `invoicing_test_db` only.

## Troubleshooting

### "Connection refused" or "database does not exist"

- Ensure Postgres is running: `docker-compose up -d postgres` or `make up`.
- For Cucumber, ensure you use `make test-cucumber` (or `make test`) so the test DB is created before runs.

### Test database already exists / leftover state

```bash
make test-db-drop
make test-db-create
```

Then run `make test-cucumber` again.

### Running Cucumber without create/drop

If you bypass the Makefile and run `mvn test -Dtest=CucumberTest` directly, you must:

- Create `invoicing_test_db` yourself beforehand.
- Configure `SPRING_DATASOURCE_URL` to point to it (e.g. via env or `application-test.yml`).

Using `make test-cucumber` is recommended so create/drop are handled for you.

## Summary

- **Unit tests**: No database; run with `make test-unit`.
- **Cucumber tests**: Use `invoicing_test_db`; `make test-cucumber` creates it before runs and drops it after.
- **Development**: Always uses `invoicing_db`; never use the test database for development.
- **Lifecycle**: Test database is **created at the start** and **dropped at the end** of acceptance test runs.
