Feature: Invoice Management
  As a user
  I want to manage invoices
  So that I can track billing

  Scenario: Create a new invoice
    Given I have created an invoice with number "INV-2025-001"
    Then the invoice should exist
    And the invoice should have number "INV-2025-001"

  Scenario: Add item to invoice
    Given I have created an invoice with number "INV-2025-002"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product",
        "quantity": 2,
        "unitPrice": 99.99
      }
      """
    Then the invoice should exist

  Scenario: Issue invoice
    Given I have created an invoice with number "INV-2025-003"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product",
        "quantity": 1,
        "unitPrice": 100.0
      }
      """
    When I send a POST request to "/api/invoices/:invoiceId/issue" with body:
      """
      {}
      """
    Then the invoice should be issued

  Scenario: Remove item from draft invoice
    Given I have created an invoice with number "INV-2025-004"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product 1",
        "quantity": 2,
        "unitPrice": 99.99
      }
      """
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440002",
        "description": "Test Product 2",
        "quantity": 1,
        "unitPrice": 50.0
      }
      """
    When I send a DELETE request to "/api/invoices/:invoiceId/items/0"
    Then the invoice should exist
    And the invoice should have 1 item

  Scenario: Cannot remove item from issued invoice
    Given I have created an invoice with number "INV-2025-005"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product",
        "quantity": 1,
        "unitPrice": 100.0
      }
      """
    When I send a POST request to "/api/invoices/:invoiceId/issue" with body:
      """
      {}
      """
    When I try to send a DELETE request to "/api/invoices/:invoiceId/items/0"
    Then the request should fail with error "Can only remove items from draft invoices"

  Scenario: Update item quantity in draft invoice
    Given I have created an invoice with number "INV-2025-006"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product",
        "quantity": 2,
        "unitPrice": 99.99
      }
      """
    When I send a PATCH request to "/api/invoices/:invoiceId/items/0" with body:
      """
      {
        "quantity": 5
      }
      """
    Then the invoice should exist
    And the invoice should have 1 item
    And the invoice item at index 0 should have quantity 5
    And the invoice total amount should be 499.95

  Scenario: Cannot update item quantity in issued invoice
    Given I have created an invoice with number "INV-2025-007"
    When I send a POST request to "/api/invoices/:invoiceId/items" with body:
      """
      {
        "productId": "550e8400-e29b-41d4-a716-446655440001",
        "description": "Test Product",
        "quantity": 1,
        "unitPrice": 100.0
      }
      """
    When I send a POST request to "/api/invoices/:invoiceId/issue" with body:
      """
      {}
      """
    When I try to send a PATCH request to "/api/invoices/:invoiceId/items/0" with body:
      """
      {
        "quantity": 3
      }
      """
    Then the request should fail with error "Can only update item quantity in draft invoices"
