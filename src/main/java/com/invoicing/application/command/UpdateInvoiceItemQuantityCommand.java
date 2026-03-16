package com.invoicing.application.command;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record UpdateInvoiceItemQuantityCommand(
        @NotBlank(message = "Invoice ID is required")
        String invoiceId,
        @Min(value = 0, message = "Item index must be greater than or equal to zero")
        Integer itemIndex,
        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity
) {
}
