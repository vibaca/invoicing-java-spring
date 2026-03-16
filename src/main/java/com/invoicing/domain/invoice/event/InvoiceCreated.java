package com.invoicing.domain.invoice.event;

import com.invoicing.domain.shared.event.DomainEvent;
import java.time.Instant;

public record InvoiceCreated(
        String invoiceId,
        String invoiceNumber,
        String customerId,
        Instant occurredOn
) implements DomainEvent {
    public InvoiceCreated(String invoiceId, String invoiceNumber, String customerId) {
        this(invoiceId, invoiceNumber, customerId, Instant.now());
    }

    @Override
    public String eventName() {
        return "invoice.created";
    }
}
