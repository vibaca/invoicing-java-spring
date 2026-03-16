package com.invoicing.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record AddInvoiceItemCommand(
        @NotBlank(message = "Invoice ID is required")
        String invoiceId,
        @NotBlank(message = "Product ID is required")
        String productId,
        @NotBlank(message = "Description is required")
        String description,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity,
        @NotNull(message = "Unit price is required")
        @Positive(message = "Unit price must be greater than zero")
        BigDecimal unitPrice
) {
}
