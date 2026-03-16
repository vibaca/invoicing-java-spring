package com.invoicing.domain.invoice;

import com.invoicing.domain.invoice.event.InvoiceCreated;
import com.invoicing.domain.invoice.event.InvoiceItemAdded;
import com.invoicing.domain.invoice.event.InvoiceItemQuantityUpdated;
import com.invoicing.domain.invoice.event.InvoiceItemRemoved;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.valueobject.InvoiceNumber;
import com.invoicing.domain.invoice.valueobject.InvoiceStatus;
import com.invoicing.domain.shared.event.DomainEvent;
import com.invoicing.domain.shared.valueobject.Money;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Invoice {
    private final InvoiceId id;
    private final InvoiceNumber number;
    private final String customerId;
    private InvoiceStatus status;
    private final LocalDate issueDate;
    private final LocalDate dueDate;
    private final List<InvoiceItem> items;
    private Money totalAmount;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<DomainEvent> domainEvents;

    private Invoice(
            InvoiceId id,
            InvoiceNumber number,
            String customerId,
            LocalDate issueDate,
            LocalDate dueDate
    ) {
        this(id, number, customerId, issueDate, dueDate, null, null);
    }

    private Invoice(
            InvoiceId id,
            InvoiceNumber number,
            String customerId,
            LocalDate issueDate,
            LocalDate dueDate,
            Instant createdAt,
            Instant updatedAt
    ) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be null or empty");
        }
        if (issueDate == null) {
            throw new IllegalArgumentException("Issue date cannot be null");
        }
        if (dueDate == null) {
            throw new IllegalArgumentException("Due date cannot be null");
        }
        if (dueDate.isBefore(issueDate)) {
            throw new IllegalArgumentException("Due date cannot be before issue date");
        }

        this.id = id;
        this.number = number;
        this.customerId = customerId;
        this.status = InvoiceStatus.draft();
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.items = new ArrayList<>();
        this.totalAmount = Money.zero();
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.updatedAt = updatedAt != null ? updatedAt : Instant.now();
        this.domainEvents = new ArrayList<>();
    }

    public static Invoice create(
            InvoiceId id,
            InvoiceNumber number,
            String customerId,
            LocalDate issueDate,
            LocalDate dueDate
    ) {
        Invoice invoice = new Invoice(id, number, customerId, issueDate, dueDate);
        invoice.recordEvent(new InvoiceCreated(
                id.value(),
                number.value(),
                customerId
        ));
        return invoice;
    }

    // Public method for reconstruction from persistence (doesn't fire events)
    public static Invoice reconstruct(
            InvoiceId id,
            InvoiceNumber number,
            String customerId,
            InvoiceStatus status,
            LocalDate issueDate,
            LocalDate dueDate,
            List<InvoiceItem> items,
            Money totalAmount,
            Instant createdAt,
            Instant updatedAt
    ) {
        Invoice invoice = new Invoice(id, number, customerId, issueDate, dueDate, createdAt, updatedAt);
        invoice.status = status;
        invoice.items.addAll(items);
        invoice.totalAmount = totalAmount;
        return invoice;
    }

    public void addItem(InvoiceItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null");
        }
        items.add(item);
        recalculateTotal();
        updatedAt = Instant.now();

        recordEvent(new InvoiceItemAdded(
                id.value(),
                item.productId(),
                item.quantity(),
                item.unitPrice().amount()
        ));
    }

    public void removeItem(int index) {
        if (!status.isDraft()) {
            throw new IllegalStateException("Can only remove items from draft invoices");
        }
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Item index out of bounds: " + index);
        }

        InvoiceItem removedItem = items.remove(index);
        recalculateTotal();
        updatedAt = Instant.now();

        recordEvent(new InvoiceItemRemoved(
                id.value(),
                removedItem.productId(),
                removedItem.quantity(),
                removedItem.unitPrice().amount()
        ));
    }

    public void updateItemQuantity(int index, int newQuantity) {
        if (!status.isDraft()) {
            throw new IllegalStateException("Can only update item quantity in draft invoices");
        }
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Item index out of bounds: " + index);
        }
        if (newQuantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }

        InvoiceItem oldItem = items.get(index);
        InvoiceItem updatedItem = new InvoiceItem(
                oldItem.productId(),
                oldItem.description(),
                newQuantity,
                oldItem.unitPrice()
        );
        items.set(index, updatedItem);
        recalculateTotal();
        updatedAt = Instant.now();

        recordEvent(new InvoiceItemQuantityUpdated(
                id.value(),
                oldItem.productId(),
                oldItem.quantity(),
                newQuantity,
                oldItem.unitPrice().amount()
        ));
    }

    public void markAsIssued() {
        if (status.isIssued()) {
            throw new IllegalStateException("Invoice is already issued");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("Cannot issue invoice without items");
        }

        status = InvoiceStatus.issued();
        updatedAt = Instant.now();
    }

    public void markAsPaid() {
        if (!status.isIssued()) {
            throw new IllegalStateException("Invoice must be issued before marking as paid");
        }

        status = InvoiceStatus.paid();
        updatedAt = Instant.now();
    }

    public InvoiceId id() {
        return id;
    }

    public InvoiceNumber number() {
        return number;
    }

    public String customerId() {
        return customerId;
    }

    public InvoiceStatus status() {
        return status;
    }

    public LocalDate issueDate() {
        return issueDate;
    }

    public LocalDate dueDate() {
        return dueDate;
    }

    public List<InvoiceItem> items() {
        return Collections.unmodifiableList(items);
    }

    public Money totalAmount() {
        return totalAmount;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    public List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> events = new ArrayList<>(domainEvents);
        domainEvents.clear();
        return events;
    }

    private void recalculateTotal() {
        Money total = Money.zero();
        for (InvoiceItem item : items) {
            total = total.add(item.totalPrice());
        }
        this.totalAmount = total;
    }

    private void recordEvent(DomainEvent event) {
        domainEvents.add(event);
    }
}
