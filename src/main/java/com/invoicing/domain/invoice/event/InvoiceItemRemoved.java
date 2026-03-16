package com.invoicing.domain.invoice.event;

import com.invoicing.domain.shared.event.DomainEvent;
import java.math.BigDecimal;
import java.time.Instant;

public record InvoiceItemRemoved(
        String invoiceId,
        String productId,
        int quantity,
        BigDecimal unitPrice,
        Instant occurredOn
) implements DomainEvent {
    public InvoiceItemRemoved(String invoiceId, String productId, int quantity, BigDecimal unitPrice) {
        this(invoiceId, productId, quantity, unitPrice, Instant.now());
    }

    @Override
    public String eventName() {
        return "invoice.item.removed";
    }
}
