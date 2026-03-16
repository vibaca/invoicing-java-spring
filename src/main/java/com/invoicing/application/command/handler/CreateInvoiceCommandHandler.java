package com.invoicing.application.command.handler;

import com.invoicing.application.command.CreateInvoiceCommand;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.valueobject.InvoiceNumber;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import com.invoicing.domain.shared.event.DomainEvent;
import com.invoicing.domain.shared.event.EventBus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreateInvoiceCommandHandler {
    private final InvoiceRepository invoiceRepository;
    private final EventBus eventBus;

    public CreateInvoiceCommandHandler(InvoiceRepository invoiceRepository, EventBus eventBus) {
        this.invoiceRepository = invoiceRepository;
        this.eventBus = eventBus;
    }

    @Transactional
    public String handle(CreateInvoiceCommand command) {
        InvoiceNumber invoiceNumber = InvoiceNumber.fromString(command.invoiceNumber());

        if (invoiceRepository.existsByNumber(invoiceNumber)) {
            throw new IllegalArgumentException("Invoice number already exists: " + command.invoiceNumber());
        }

        InvoiceId invoiceId = InvoiceId.random();
        Invoice invoice = Invoice.create(
                invoiceId,
                invoiceNumber,
                command.customerId(),
                command.issueDate(),
                command.dueDate()
        );

        invoiceRepository.save(invoice);

        // Publish domain events
        for (DomainEvent event : invoice.pullDomainEvents()) {
            eventBus.publish(event);
        }

        return invoiceId.value();
    }
}
