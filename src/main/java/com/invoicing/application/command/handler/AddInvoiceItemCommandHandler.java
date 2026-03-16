package com.invoicing.application.command.handler;

import com.invoicing.application.command.AddInvoiceItemCommand;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.InvoiceItem;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import com.invoicing.domain.shared.event.DomainEvent;
import com.invoicing.domain.shared.event.EventBus;
import com.invoicing.domain.shared.valueobject.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddInvoiceItemCommandHandler {
    private final InvoiceRepository invoiceRepository;
    private final EventBus eventBus;

    public AddInvoiceItemCommandHandler(InvoiceRepository invoiceRepository, EventBus eventBus) {
        this.invoiceRepository = invoiceRepository;
        this.eventBus = eventBus;
    }

    @Transactional
    public void handle(AddInvoiceItemCommand command) {
        InvoiceId invoiceId = InvoiceId.fromString(command.invoiceId());
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + command.invoiceId()));

        InvoiceItem item = new InvoiceItem(
                command.productId(),
                command.description(),
                command.quantity(),
                Money.of(command.unitPrice(), "USD")
        );

        invoice.addItem(item);
        invoiceRepository.save(invoice);

        // Publish domain events
        for (DomainEvent event : invoice.pullDomainEvents()) {
            eventBus.publish(event);
        }
    }
}
