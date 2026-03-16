package com.invoicing.application.query.viewmodel;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

public record InvoiceViewModel(
        String id,
        String number,
        String customerId,
        String status,
        LocalDate issueDate,
        LocalDate dueDate,
        BigDecimal totalAmount,
        String currency,
        List<InvoiceItemViewModel> items,
        Instant createdAt,
        Instant updatedAt
) {
    public InvoiceViewModel {
        // Defensive copy to prevent exposure of internal representation
        items = items != null ? Collections.unmodifiableList(List.copyOf(items)) : Collections.emptyList();
    }
}
