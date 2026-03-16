package com.invoicing.application.command.handler;

import com.invoicing.application.command.RemoveInvoiceItemCommand;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.shared.event.DomainEvent;
import com.invoicing.domain.shared.event.EventBus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RemoveInvoiceItemCommandHandler {
    private final InvoiceRepository invoiceRepository;
    private final EventBus eventBus;

    public RemoveInvoiceItemCommandHandler(InvoiceRepository invoiceRepository, EventBus eventBus) {
        this.invoiceRepository = invoiceRepository;
        this.eventBus = eventBus;
    }

    @Transactional
    public void handle(RemoveInvoiceItemCommand command) {
        InvoiceId invoiceId = InvoiceId.fromString(command.invoiceId());
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + command.invoiceId()));

        invoice.removeItem(command.itemIndex());
        invoiceRepository.save(invoice);

        // Publish domain events
        for (DomainEvent event : invoice.pullDomainEvents()) {
            eventBus.publish(event);
        }
    }
}
