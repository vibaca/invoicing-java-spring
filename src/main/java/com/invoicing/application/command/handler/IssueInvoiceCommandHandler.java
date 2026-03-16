package com.invoicing.application.command.handler;

import com.invoicing.application.command.IssueInvoiceCommand;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IssueInvoiceCommandHandler {
    private final InvoiceRepository invoiceRepository;

    public IssueInvoiceCommandHandler(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional
    public void handle(IssueInvoiceCommand command) {
        InvoiceId invoiceId = InvoiceId.fromString(command.invoiceId());
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + command.invoiceId()));

        invoice.markAsIssued();
        invoiceRepository.save(invoice);
    }
}
