package com.invoicing.application.query.viewmodel;

import java.util.Collections;
import java.util.List;

public record InvoiceListViewModel(
        List<InvoiceViewModel> invoices,
        int total,
        int page,
        int limit,
        int totalPages
) {
    public InvoiceListViewModel {
        // Defensive copy to prevent exposure of internal representation
        invoices = invoices != null ? Collections.unmodifiableList(List.copyOf(invoices)) : Collections.emptyList();
    }
}
