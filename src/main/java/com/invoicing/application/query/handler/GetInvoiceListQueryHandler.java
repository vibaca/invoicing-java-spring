package com.invoicing.application.query.handler;

import com.invoicing.application.query.GetInvoiceListQuery;
import com.invoicing.application.query.viewmodel.InvoiceItemViewModel;
import com.invoicing.application.query.viewmodel.InvoiceListViewModel;
import com.invoicing.application.query.viewmodel.InvoiceViewModel;
import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.InvoiceItem;
import com.invoicing.infrastructure.persistence.JpaInvoiceRepositoryAdapter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetInvoiceListQueryHandler {
    private final JpaInvoiceRepositoryAdapter invoiceRepository;

    public GetInvoiceListQueryHandler(JpaInvoiceRepositoryAdapter invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public InvoiceListViewModel handle(GetInvoiceListQuery query) {
        Pageable pageable = PageRequest.of(query.page() - 1, query.limit());
        Page<Invoice> invoicePage = invoiceRepository.findAll(pageable);

        List<InvoiceViewModel> invoices = invoicePage.getContent().stream()
                .map(this::toViewModel)
                .toList();

        int totalPages = invoicePage.getTotalPages();

        return new InvoiceListViewModel(
                invoices,
                (int) invoicePage.getTotalElements(),
                query.page(),
                query.limit(),
                totalPages
        );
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
