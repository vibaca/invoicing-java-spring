package com.invoicing.domain.invoice.event;

import com.invoicing.domain.shared.event.DomainEvent;
import java.math.BigDecimal;
import java.time.Instant;

public record InvoiceItemQuantityUpdated(
        String invoiceId,
        String productId,
        int oldQuantity,
        int newQuantity,
        BigDecimal unitPrice,
        Instant occurredOn
) implements DomainEvent {
    public InvoiceItemQuantityUpdated(
            String invoiceId,
            String productId,
            int oldQuantity,
            int newQuantity,
            BigDecimal unitPrice
    ) {
        this(invoiceId, productId, oldQuantity, newQuantity, unitPrice, Instant.now());
    }

    @Override
    public String eventName() {
        return "invoice.item.quantity_updated";
    }
}
