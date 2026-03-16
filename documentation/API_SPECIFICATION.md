# API Specification

## Base URL

```
http://localhost:8081/api
```

## Authentication

Currently, the API does not require authentication. In production, implement proper authentication and authorization.

## Endpoints

### Endpoint Summary

| Method | Endpoint | Description | Status Restriction |
|--------|----------|-------------|-------------------|
| `POST` | `/invoices` | Create a new invoice | - |
| `GET` | `/invoices/{id}` | Get invoice by ID | - |
| `GET` | `/invoices` | List invoices (paginated) | - |
| `POST` | `/invoices/{id}/items` | Add item to invoice | `draft` only |
| `PATCH` | `/invoices/{id}/items/{itemIndex}` | Update item quantity | `draft` only |
| `DELETE` | `/invoices/{id}/items/{itemIndex}` | Remove item from invoice | `draft` only |
| `POST` | `/invoices/{id}/issue` | Issue invoice | `draft` only |

### Create Invoice

**POST** `/invoices`

Creates a new invoice.

**Request Body:**

```json
{
  "invoiceNumber": "INV-2025-001",
  "customerId": "550e8400-e29b-41d4-a716-446655440000",
  "issueDate": "2025-01-25",
  "dueDate": "2025-02-25"
}
```

**Response:** `201 Created`

```json
{
  "id": "ac1a5519-4a7d-450b-b53d-328b28a6d65b",
  "message": "Invoice created successfully"
}
```

**Error Response:** `400 Bad Request`

```json
{
  "error": "Invoice number already exists: INV-2025-001"
}
```

### Get Invoice

**GET** `/invoices/{id}`

Retrieves an invoice by ID.

**Path Parameters:**

- `id` (string, required): Invoice UUID

**Response:** `200 OK`

```json
{
  "id": "ac1a5519-4a7d-450b-b53d-328b28a6d65b",
  "number": "INV-2025-001",
  "customerId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "draft",
  "issueDate": "2025-01-25",
  "dueDate": "2025-02-25",
  "totalAmount": 199.98,
  "currency": "USD",
  "items": [
    {
      "productId": "550e8400-e29b-41d4-a716-446655440001",
      "description": "Product description",
      "quantity": 2,
      "unitPrice": 99.99,
      "totalPrice": 199.98,
      "currency": "USD"
    }
  ],
  "createdAt": "2025-01-25T10:00:00Z",
  "updatedAt": "2025-01-25T10:05:00Z"
}
```

**Error Response:** `404 Not Found`

```json
{
  "error": "Invoice not found"
}
```

### List Invoices

**GET** `/invoices`

Retrieves a paginated list of invoices.

**Query Parameters:**

- `page` (integer, optional, default: 1): Page number
- `limit` (integer, optional, default: 10): Items per page

**Response:** `200 OK`

```json
{
  "invoices": [
    {
      "id": "ac1a5519-4a7d-450b-b53d-328b28a6d65b",
      "number": "INV-2025-001",
      "customerId": "550e8400-e29b-41d4-a716-446655440000",
      "status": "draft",
      "issueDate": "2025-01-25",
      "dueDate": "2025-02-25",
      "totalAmount": 199.98,
      "currency": "USD",
      "items": [],
      "createdAt": "2025-01-25T10:00:00Z",
      "updatedAt": "2025-01-25T10:00:00Z"
    }
  ],
  "total": 1,
  "page": 1,
  "limit": 10,
  "totalPages": 1
}
```

### Add Item to Invoice

**POST** `/invoices/{id}/items`

Adds an item to an existing invoice.

**Path Parameters:**

- `id` (string, required): Invoice UUID

**Request Body:**

```json
{
  "productId": "550e8400-e29b-41d4-a716-446655440001",
  "description": "Product description",
  "quantity": 2,
  "unitPrice": 99.99
}
```

**Response:** `200 OK`

```json
{
  "message": "Item added successfully"
}
```

**Error Response:** `400 Bad Request`

```json
{
  "error": "Invoice not found: ac1a5519-4a7d-450b-b53d-328b28a6d65b"
}
```

### Update Item Quantity

**PATCH** `/invoices/{id}/items/{itemIndex}`

Updates the quantity of an item in a draft invoice.

**Path Parameters:**

- `id` (string, required): Invoice UUID
- `itemIndex` (integer, required): Zero-based index of the item to update

**Request Body:**

```json
{
  "quantity": 5
}
```

**Response:** `200 OK`

```json
{
  "message": "Item quantity updated successfully"
}
```

**Error Response:** `400 Bad Request`

```json
{
  "error": "Can only update item quantity in draft invoices"
}
```

**Error Response:** `400 Bad Request` (invalid index)

```json
{
  "error": "Item index out of bounds: 5"
}
```

**Error Response:** `400 Bad Request` (invalid quantity)

```json
{
  "error": "Quantity must be greater than zero"
}
```

**Error Response:** `404 Not Found`

```json
{
  "error": "Invoice not found: ac1a5519-4a7d-450b-b53d-328b28a6d65b"
}
```

**Note:** Item quantity can only be updated in invoices with `draft` status. The total amount is recalculated automatically.

### Remove Item from Invoice

**DELETE** `/invoices/{id}/items/{itemIndex}`

Removes an item from a draft invoice by index.

**Path Parameters:**

- `id` (string, required): Invoice UUID
- `itemIndex` (integer, required): Zero-based index of the item to remove

**Response:** `200 OK`

```json
{
  "message": "Item removed successfully"
}
```

**Error Response:** `400 Bad Request`

```json
{
  "error": "Can only remove items from draft invoices"
}
```

**Error Response:** `400 Bad Request` (invalid index)

```json
{
  "error": "Item index out of bounds: 5"
}
```

**Error Response:** `404 Not Found`

```json
{
  "error": "Invoice not found: ac1a5519-4a7d-450b-b53d-328b28a6d65b"
}
```

**Note:** Items can only be removed from invoices in `draft` status. Once an invoice is `issued` or `paid`, items cannot be removed.

### Issue Invoice

**POST** `/invoices/{id}/issue`

Marks an invoice as issued.

**Path Parameters:**

- `id` (string, required): Invoice UUID

**Response:** `200 OK`

```json
{
  "message": "Invoice issued successfully"
}
```

**Error Response:** `400 Bad Request`

```json
{
  "error": "Cannot issue invoice without items"
}
```

## Invoice Status

Invoices can have one of four statuses:

- **`draft`**: Initial status. Items can be added or removed. Invoice can be issued.
- **`issued`**: Invoice has been sent to customer. Items are locked. Can be marked as paid or cancelled.
- **`paid`**: Invoice has been paid. No modifications allowed.
- **`cancelled`**: Invoice has been cancelled. No modifications allowed.

## Data Models

### Invoice

| Field | Type | Description |
|-------|------|-------------|
| `id` | string (UUID) | Unique identifier |
| `number` | string | Invoice number |
| `customerId` | string (UUID) | Customer identifier |
| `status` | string | Status: `draft`, `issued`, `paid`, `cancelled` |
| `issueDate` | string (date) | Issue date (YYYY-MM-DD) |
| `dueDate` | string (date) | Due date (YYYY-MM-DD) |
| `totalAmount` | number | Total amount |
| `currency` | string | Currency code (e.g., "USD") |
| `items` | array | List of invoice items |
| `createdAt` | string (ISO 8601) | Creation timestamp |
| `updatedAt` | string (ISO 8601) | Last update timestamp |

### Invoice Item

| Field | Type | Description |
|-------|------|-------------|
| `productId` | string (UUID) | Product identifier |
| `description` | string | Item description |
| `quantity` | integer | Quantity |
| `unitPrice` | number | Unit price |
| `totalPrice` | number | Total price (quantity × unitPrice) |
| `currency` | string | Currency code |

## Error Responses

All error responses follow this format:

```json
{
  "error": "Error message"
}
```

### HTTP Status Codes

- `200 OK`: Successful request
- `201 Created`: Resource created successfully
- `400 Bad Request`: Invalid request data
- `404 Not Found`: Resource not found
- `500 Internal Server Error`: Server error

## Validation Rules

### Create Invoice

- `invoiceNumber`: Required, non-empty string
- `customerId`: Required, non-empty string (should be valid UUID)
- `issueDate`: Required, valid date
- `dueDate`: Required, valid date, must be after `issueDate`

### Add Item

- `productId`: Required, non-empty string
- `description`: Required, non-empty string
- `quantity`: Required, positive integer
- `unitPrice`: Required, positive number

### Update Item Quantity

- `quantity`: Required, positive integer
- Invoice must be in `draft` status
- `itemIndex` must be within the bounds of the items list

### Remove Item

- `itemIndex`: Required, non-negative integer (0-based index)
- Invoice must be in `draft` status
- `itemIndex` must be within the bounds of the items list

### Issue Invoice

- Invoice must have at least one item
- Invoice must be in `draft` status

## OpenAPI Documentation

Interactive API documentation is available at:

**http://localhost:8081/swagger-ui.html**

The OpenAPI specification (JSON) is available at:

**http://localhost:8081/api-docs**
