# Architecture Documentation

## Overview

This document describes the architecture of the Invoicing System Java Spring Boot implementation, focusing on Domain-Driven Design (DDD), Hexagonal Architecture, CQRS, and Event-Driven Architecture.

## Architectural Layers

### 1. Domain Layer

The **Domain Layer** contains the core business logic and is completely independent of frameworks and infrastructure.

#### Aggregates

- **Invoice**: The main aggregate root representing an invoice in the system.

#### Value Objects

- **InvoiceId**: Unique identifier for an invoice (extends `Uuid`)
- **InvoiceNumber**: Business identifier for an invoice
- **InvoiceStatus**: Status of an invoice (draft, issued, paid, cancelled)
- **Money**: Monetary value with currency
- **Uuid**: Base UUID value object

#### Domain Events

- **InvoiceCreated**: Fired when a new invoice is created
- **InvoiceItemAdded**: Fired when an item is added to an invoice
- **InvoiceItemQuantityUpdated**: Fired when an item's quantity is updated in a draft invoice
- **InvoiceItemRemoved**: Fired when an item is removed from an invoice

#### Repository Interfaces

- **InvoiceRepository**: Interface for persisting and retrieving invoices

### 2. Application Layer

The **Application Layer** implements CQRS (Command Query Responsibility Segregation):

#### Commands (Write Operations)

- **CreateInvoiceCommand**: Creates a new invoice
- **AddInvoiceItemCommand**: Adds an item to an invoice
- **UpdateInvoiceItemQuantityCommand**: Updates the quantity of an item in a draft invoice
- **RemoveInvoiceItemCommand**: Removes an item from a draft invoice
- **IssueInvoiceCommand**: Marks an invoice as issued

#### Queries (Read Operations)

- **GetInvoiceQuery**: Retrieves a single invoice
- **GetInvoiceListQuery**: Retrieves a paginated list of invoices

#### Handlers

- **CreateInvoiceCommandHandler**: Handles invoice creation
- **AddInvoiceItemCommandHandler**: Handles adding items
- **UpdateInvoiceItemQuantityCommandHandler**: Handles updating item quantity in draft invoices
- **RemoveInvoiceItemCommandHandler**: Handles removing items from draft invoices
- **IssueInvoiceCommandHandler**: Handles invoice issuance
- **GetInvoiceQueryHandler**: Handles single invoice retrieval
- **GetInvoiceListQueryHandler**: Handles invoice list retrieval

#### ViewModels

- **InvoiceViewModel**: DTO for invoice data
- **InvoiceListViewModel**: DTO for paginated invoice list
- **InvoiceItemViewModel**: DTO for invoice item data

### 3. Infrastructure Layer

The **Infrastructure Layer** provides implementations for domain interfaces:

#### Persistence

- **InvoiceEntity**: JPA entity for invoices
- **InvoiceItemEntity**: JPA entity for invoice items
- **JpaInvoiceRepository**: Spring Data JPA repository
- **JpaInvoiceRepositoryAdapter**: Adapter implementing `InvoiceRepository`

#### Event Bus

- **RabbitMQEventBus**: RabbitMQ implementation of `EventBus`
- **RabbitMQConfig**: Configuration for RabbitMQ exchanges and queues

#### Configuration

- **RepositoryConfig**: Binds domain repository interfaces to implementations
- **EventBusConfig**: Binds domain event bus interface to implementation

### 4. Presentation Layer

The **Presentation Layer** handles HTTP requests and responses following a **controller-per-use-case** pattern:

#### Controllers (One per Use Case)

- **CreateInvoiceController**: POST `/api/invoices` - Creates new invoices
- **GetInvoiceController**: GET `/api/invoices/{id}` - Retrieves a single invoice
- **GetInvoiceListController**: GET `/api/invoices` - Retrieves paginated invoice list
- **AddInvoiceItemController**: POST `/api/invoices/{id}/items` - Adds items to invoices
- **UpdateInvoiceItemQuantityController**: PATCH `/api/invoices/{id}/items/{itemIndex}` - Updates item quantity
- **RemoveInvoiceItemController**: DELETE `/api/invoices/{id}/items/{itemIndex}` - Removes items
- **IssueInvoiceController**: POST `/api/invoices/{id}/issue` - Issues invoices

#### Exception Handling

- **GlobalExceptionHandler**: Centralized exception handling with `@RestControllerAdvice`

This approach follows the **Single Responsibility Principle** where each controller:
- Has one reason to change
- Handles exactly one use case
- Depends on exactly one handler
- Is easier to test and maintain

## CQRS Pattern

The system implements CQRS by separating:

- **Commands**: Write operations that modify state
- **Queries**: Read operations that retrieve data

Commands are handled by command handlers that:
1. Validate the command
2. Load the aggregate
3. Execute the business logic
4. Save the aggregate
5. Publish domain events

Queries are handled by query handlers that:
1. Load data from the repository
2. Transform to ViewModels
3. Return the result

## Event-Driven Architecture

Domain events are published through the `EventBus` interface:

1. **Domain Events**: Created by aggregates during business operations
2. **Event Bus**: Publishes events to RabbitMQ
3. **Event Listeners**: (Can be added) to handle events asynchronously

## Hexagonal Architecture

The system follows Hexagonal Architecture (Ports & Adapters):

- **Ports**: Interfaces defined in the domain layer (`InvoiceRepository`, `EventBus`)
- **Adapters**: Implementations in the infrastructure layer (`JpaInvoiceRepositoryAdapter`, `RabbitMQEventBus`)

This ensures:
- Domain layer is independent of infrastructure
- Easy to swap implementations (e.g., change database or message broker)
- Testability through dependency injection

## Dependency Flow

```
Presentation → Application → Domain ← Infrastructure
```

- Presentation depends on Application
- Application depends on Domain
- Infrastructure depends on Domain (implements domain interfaces)
- Domain has no dependencies on other layers

## SOLID Principles

### Single Responsibility Principle (SRP)

Each class has a single responsibility:
- **Each controller handles exactly one use case** (one handler dependency)
- Command handlers handle one command type
- Query handlers handle one query type
- Value objects encapsulate one concept

### Open/Closed Principle (OCP)

- Domain interfaces (ports) are open for extension
- Implementations (adapters) can be swapped without changing domain code

### Liskov Substitution Principle (LSP)

- Value objects can be substituted (e.g., `InvoiceId` extends `Uuid`)
- Repository implementations can be substituted

### Interface Segregation Principle (ISP)

- Small, focused interfaces (`InvoiceRepository`, `EventBus`)
- No client is forced to depend on methods it doesn't use

### Dependency Inversion Principle (DIP)

- High-level modules (Application) depend on abstractions (Domain interfaces)
- Low-level modules (Infrastructure) implement these abstractions

## Database Schema

### invoices

- `id`: VARCHAR(36) - Primary key (UUID)
- `number`: VARCHAR(255) - Unique invoice number
- `customer_id`: VARCHAR(255) - Customer identifier
- `status`: VARCHAR(50) - Invoice status
- `issue_date`: DATE - Issue date
- `due_date`: DATE - Due date
- `total_amount`: DECIMAL(19,2) - Total amount
- `currency`: VARCHAR(3) - Currency code
- `created_at`: TIMESTAMP - Creation timestamp
- `updated_at`: TIMESTAMP - Last update timestamp

### invoice_items

- `id`: BIGSERIAL - Primary key
- `invoice_id`: VARCHAR(36) - Foreign key to invoices
- `product_id`: VARCHAR(255) - Product identifier
- `description`: TEXT - Item description
- `quantity`: INTEGER - Quantity
- `unit_price`: DECIMAL(19,2) - Unit price
- `total_price`: DECIMAL(19,2) - Total price
- `currency`: VARCHAR(3) - Currency code

## Message Queue Structure

### Exchange

- **Name**: `invoicing.exchange`
- **Type**: Topic

### Queues

- **invoicing.invoice.created**: Receives `invoice.created` events
- **invoicing.invoice.item.added**: Receives `invoice.item.added` events

### Routing Keys

- `invoice.created`
- `invoice.item.added`

## Testing Strategy

### Unit Tests

- Test domain logic in isolation
- Test value objects
- Test aggregate behavior

### Integration Tests

- Test repository implementations
- Test event bus
- Test end-to-end flows

### Acceptance Tests (Cucumber)

- Test API endpoints
- Test business scenarios
- BDD-style feature specifications

## Future Enhancements

- Event listeners for domain events
- Read models for optimized queries
- Saga pattern for distributed transactions
- Event sourcing (optional)
- Caching layer
- API versioning
