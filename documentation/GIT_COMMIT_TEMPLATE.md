# Commit Message Template for Controller Refactoring

## Template de Commit Completo

```
refactor(presentation): implement controller-per-use-case pattern

Refactored the presentation layer from a single monolithic InvoiceController
to individual controllers following the controller-per-use-case pattern,
improving adherence to SOLID principles and maintainability.

## Changes

### New Controllers (7)
- CreateInvoiceController: POST /api/invoices
- GetInvoiceController: GET /api/invoices/{id}
- GetInvoiceListController: GET /api/invoices
- AddInvoiceItemController: POST /api/invoices/{id}/items
- UpdateInvoiceItemQuantityController: PATCH /api/invoices/{id}/items/{itemIndex}
- RemoveInvoiceItemController: DELETE /api/invoices/{id}/items/{itemIndex}
- IssueInvoiceController: POST /api/invoices/{id}/issue

### Exception Handling
- GlobalExceptionHandler: Centralized error handling with @RestControllerAdvice

### Documentation
- All documentation now in documentation/ folder
- Updated ARCHITECTURE.md
- Created comprehensive refactoring documentation

## Benefits

✅ Single Responsibility Principle
✅ Better testability
✅ Improved maintainability
✅ Cleaner code
✅ Microservices-ready

## Breaking Changes

NONE - All API endpoints remain unchanged.

Run tests: `make test`
```

## Comandos Git

```bash
# Stage controllers
git add src/main/java/com/invoicing/presentation/controller/*.java

# Stage documentation
git add documentation/

# Stage updates
git add README.md

# Commit
git commit -m "refactor: implement controller-per-use-case pattern"
```
