package com.invoicing.application.query.viewmodel;

import java.math.BigDecimal;

public record InvoiceItemViewModel(
        String productId,
        String description,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice,
        String currency
) {
}
