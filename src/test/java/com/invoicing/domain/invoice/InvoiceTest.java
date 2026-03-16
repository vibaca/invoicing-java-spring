package com.invoicing.domain.invoice;

import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.valueobject.InvoiceNumber;
import com.invoicing.domain.invoice.valueobject.InvoiceStatus;
import com.invoicing.domain.shared.valueobject.Money;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class InvoiceTest {
    @Test
    void shouldCreateInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        assertNotNull(invoice);
        assertEquals("INV-2025-001", invoice.number().value());
        assertEquals("customer-123", invoice.customerId());
        assertTrue(invoice.status().isDraft());
        assertEquals(0, invoice.items().size());
        assertEquals(Money.zero(), invoice.totalAmount());
    }

    @Test
    void shouldAddItemToInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        InvoiceItem item = new InvoiceItem(
                "product-123",
                "Test Product",
                2,
                Money.of(99.99, "USD")
        );

        invoice.addItem(item);

        assertEquals(1, invoice.items().size());
        assertEquals(Money.of(199.98, "USD"), invoice.totalAmount());
    }

    @Test
    void shouldIssueInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        invoice.markAsIssued();

        assertTrue(invoice.status().isIssued());
    }

    @Test
    void shouldNotIssueInvoiceWithoutItems() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        assertThrows(IllegalStateException.class, invoice::markAsIssued);
    }

    @Test
    void shouldNotIssueInvoiceTwice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        invoice.markAsIssued();
        assertThrows(IllegalStateException.class, invoice::markAsIssued);
    }

    @Test
    void shouldMarkAsPaid() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        invoice.markAsIssued();
        invoice.markAsPaid();

        assertTrue(invoice.status().isPaid());
    }

    @Test
    void shouldNotMarkAsPaidBeforeIssued() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        assertThrows(IllegalStateException.class, invoice::markAsPaid);
    }

    @Test
    void shouldRecordDomainEvents() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        var events = invoice.pullDomainEvents();
        assertEquals(1, events.size());
        assertEquals("invoice.created", events.get(0).eventName());
    }

    @Test
    void shouldRemoveItemFromDraftInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        InvoiceItem item1 = new InvoiceItem(
                "product-123",
                "Test Product 1",
                2,
                Money.of(99.99, "USD")
        );

        InvoiceItem item2 = new InvoiceItem(
                "product-456",
                "Test Product 2",
                1,
                Money.of(50.0, "USD")
        );

        invoice.addItem(item1);
        invoice.addItem(item2);
        invoice.pullDomainEvents(); // Clear events

        assertEquals(2, invoice.items().size());
        assertEquals(Money.of(249.98, "USD"), invoice.totalAmount());

        invoice.removeItem(0);

        assertEquals(1, invoice.items().size());
        assertEquals(Money.of(50.0, "USD"), invoice.totalAmount());
        assertEquals("product-456", invoice.items().get(0).productId());

        var events = invoice.pullDomainEvents();
        assertEquals(1, events.size());
        assertEquals("invoice.item.removed", events.get(0).eventName());
    }

    @Test
    void shouldNotRemoveItemFromIssuedInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        invoice.markAsIssued();

        assertThrows(IllegalStateException.class, () -> invoice.removeItem(0));
    }

    @Test
    void shouldNotRemoveItemFromPaidInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        invoice.markAsIssued();
        invoice.markAsPaid();

        assertThrows(IllegalStateException.class, () -> invoice.removeItem(0));
    }

    @Test
    void shouldThrowExceptionWhenRemovingItemWithInvalidIndex() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        assertThrows(IllegalArgumentException.class, () -> invoice.removeItem(-1));
        assertThrows(IllegalArgumentException.class, () -> invoice.removeItem(1));
        assertThrows(IllegalArgumentException.class, () -> invoice.removeItem(10));
    }

    @Test
    void shouldRecalculateTotalAfterRemovingItem() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem("product-1", "Product 1", 2, Money.of(100.0, "USD")));
        invoice.addItem(new InvoiceItem("product-2", "Product 2", 3, Money.of(50.0, "USD")));

        assertEquals(Money.of(350.0, "USD"), invoice.totalAmount());

        invoice.removeItem(0);

        assertEquals(Money.of(150.0, "USD"), invoice.totalAmount());
    }

    @Test
    void shouldUpdateItemQuantityInDraftInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                2,
                Money.of(99.99, "USD")
        ));
        invoice.pullDomainEvents();

        assertEquals(1, invoice.items().size());
        assertEquals(Money.of(199.98, "USD"), invoice.totalAmount());
        assertEquals(2, invoice.items().get(0).quantity());

        invoice.updateItemQuantity(0, 5);

        assertEquals(1, invoice.items().size());
        assertEquals(5, invoice.items().get(0).quantity());
        assertEquals(Money.of(499.95, "USD"), invoice.totalAmount());

        var events = invoice.pullDomainEvents();
        assertEquals(1, events.size());
        assertEquals("invoice.item.quantity_updated", events.get(0).eventName());
    }

    @Test
    void shouldNotUpdateItemQuantityFromIssuedInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));
        invoice.markAsIssued();

        assertThrows(IllegalStateException.class, () -> invoice.updateItemQuantity(0, 3));
    }

    @Test
    void shouldNotUpdateItemQuantityFromPaidInvoice() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));
        invoice.markAsIssued();
        invoice.markAsPaid();

        assertThrows(IllegalStateException.class, () -> invoice.updateItemQuantity(0, 3));
    }

    @Test
    void shouldThrowWhenUpdateQuantityInvalidIndex() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        assertThrows(IllegalArgumentException.class, () -> invoice.updateItemQuantity(-1, 2));
        assertThrows(IllegalArgumentException.class, () -> invoice.updateItemQuantity(1, 2));
        assertThrows(IllegalArgumentException.class, () -> invoice.updateItemQuantity(10, 2));
    }

    @Test
    void shouldThrowWhenUpdateQuantityInvalidQuantity() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem(
                "product-123",
                "Test Product",
                1,
                Money.of(100.0, "USD")
        ));

        assertThrows(IllegalArgumentException.class, () -> invoice.updateItemQuantity(0, 0));
        assertThrows(IllegalArgumentException.class, () -> invoice.updateItemQuantity(0, -1));
    }

    @Test
    void shouldRecalculateTotalAfterUpdatingItemQuantity() {
        Invoice invoice = Invoice.create(
                InvoiceId.random(),
                InvoiceNumber.fromString("INV-2025-001"),
                "customer-123",
                LocalDate.now(),
                LocalDate.now().plusDays(30)
        );

        invoice.addItem(new InvoiceItem("product-1", "Product 1", 2, Money.of(100.0, "USD")));
        invoice.addItem(new InvoiceItem("product-2", "Product 2", 3, Money.of(50.0, "USD")));

        assertEquals(Money.of(350.0, "USD"), invoice.totalAmount());

        invoice.updateItemQuantity(0, 4);

        assertEquals(Money.of(550.0, "USD"), invoice.totalAmount());
    }
}
