package com.invoicing.application.query.handler;

import com.invoicing.application.query.GetInvoiceQuery;
import com.invoicing.application.query.viewmodel.InvoiceItemViewModel;
import com.invoicing.application.query.viewmodel.InvoiceViewModel;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.InvoiceItem;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetInvoiceQueryHandler {
    private final InvoiceRepository invoiceRepository;

    public GetInvoiceQueryHandler(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceViewModel handle(GetInvoiceQuery query) {
        InvoiceId invoiceId = InvoiceId.fromString(query.invoiceId());
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElse(null);

        if (invoice == null) {
            return null;
        }

        return toViewModel(invoice);
    }

    private InvoiceViewModel toViewModel(Invoice invoice) {
        List<InvoiceItemViewModel> items = invoice.items().stream()
                .map(this::toItemViewModel)
                .toList();

        return new InvoiceViewModel(
                invoice.id().value(),
                invoice.number().value(),
                invoice.customerId(),
                invoice.status().value(),
                invoice.issueDate(),
                invoice.dueDate(),
                invoice.totalAmount().amount(),
                invoice.totalAmount().currency(),
                items,
                invoice.createdAt(),
                invoice.updatedAt()
        );
    }

    private InvoiceItemViewModel toItemViewModel(InvoiceItem item) {
        return new InvoiceItemViewModel(
                item.productId(),
                item.description(),
                item.quantity(),
                item.unitPrice().amount(),
                item.totalPrice().amount(),
                item.unitPrice().currency()
        );
    }
}
