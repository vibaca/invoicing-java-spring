# Ejemplos de Uso - Controllers por Caso de Uso

## Crear Factura

```bash
curl -X POST http://localhost:8080/api/invoices \
  -H "Content-Type: application/json" \
  -d '{
    "number": "INV-2026-001",
    "customerId": "CUST-001",
    "issueDate": "2026-03-04",
    "dueDate": "2026-04-04"
  }'
```

**Controller**: `CreateInvoiceController`
**Handler**: `CreateInvoiceCommandHandler`

---

## Obtener Factura por ID

```bash
curl -X GET http://localhost:8080/api/invoices/{invoiceId}
```

**Controller**: `GetInvoiceController`
**Handler**: `GetInvoiceQueryHandler`

---

## Listar Facturas

```bash
curl -X GET "http://localhost:8080/api/invoices?page=1&limit=10"
```

**Controller**: `GetInvoiceListController`
**Handler**: `GetInvoiceListQueryHandler`

---

## Agregar Ítem a Factura

```bash
curl -X POST http://localhost:8080/api/invoices/{invoiceId}/items \
  -H "Content-Type: application/json" \
  -d '{
    "productId": "PROD-001",
    "description": "Laptop Dell XPS 15",
    "quantity": 2,
    "unitPrice": 1299.99
  }'
```

**Controller**: `AddInvoiceItemController`
**Handler**: `AddInvoiceItemCommandHandler`

---

## Actualizar Cantidad de Ítem

```bash
curl -X PATCH http://localhost:8080/api/invoices/{invoiceId}/items/0 \
  -H "Content-Type: application/json" \
  -d '{
    "quantity": 5
  }'
```

**Controller**: `UpdateInvoiceItemQuantityController`
**Handler**: `UpdateInvoiceItemQuantityCommandHandler`

**Nota**: Solo funciona en facturas con estado `DRAFT`

---

## Remover Ítem de Factura

```bash
curl -X DELETE http://localhost:8080/api/invoices/{invoiceId}/items/0
```

**Controller**: `RemoveInvoiceItemController`
**Handler**: `RemoveInvoiceItemCommandHandler`

**Nota**: Solo funciona en facturas con estado `DRAFT`

---

## Emitir Factura

```bash
curl -X POST http://localhost:8080/api/invoices/{invoiceId}/issue
```

**Controller**: `IssueInvoiceController`
**Handler**: `IssueInvoiceCommandHandler`

**Nota**: La factura debe tener al menos un ítem

---

## Manejo de Errores

Todos los errores son manejados por `GlobalExceptionHandler`:

### Error de Validación (400)

```json
{
  "error": "Validation failed",
  "fields": {
    "number": "must not be blank",
    "customerId": "must not be blank"
  }
}
```

### Error de Negocio (400)

```json
{
  "error": "Can only remove items from draft invoices"
}
```

### No Encontrado (404)

```json
{
  "error": "Invoice not found"
}
```

---

## Documentación OpenAPI

Una vez que la aplicación esté corriendo, visita:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/v3/api-docs

---

## Testing

### Unit Test (ejemplo)

```java
@Test
void shouldCreateInvoice() {
    // Arrange
    CreateInvoiceCommand command = new CreateInvoiceCommand(
        "INV-2026-001", 
        "CUST-001", 
        LocalDate.now(), 
        LocalDate.now().plusDays(30)
    );
    
    when(handler.handle(command)).thenReturn("invoice-id-123");
    
    // Act
    ResponseEntity<?> response = controller.create(command);
    
    // Assert
    assertEquals(HttpStatus.CREATED, response.getStatusCode());
    verify(handler).handle(command);
}
```

### Integration Test (ejemplo con Cucumber)

```gherkin
Scenario: Create and issue an invoice
  Given I have created an invoice with number "INV-2026-001"
  When I add an item with quantity 2 and price 99.99
  And I issue the invoice
  Then the invoice should have status "ISSUED"
```

---

## Estructura de Dependencias

Cada controller sigue este patrón:

```
Controller → Handler → Domain Aggregate → Repository → Database
   ↓
GlobalExceptionHandler (maneja errores)
```

**Ventajas**:
- ✅ Una sola dependencia por controller
- ✅ Fácil de mockear en tests
- ✅ Clara separación de responsabilidades
- ✅ Código limpio y mantenible
