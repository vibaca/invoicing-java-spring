package com.invoicing.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;

public record RemoveInvoiceItemCommand(
        @NotBlank(message = "Invoice ID is required")
        String invoiceId,
        @Min(value = 0, message = "Item index must be greater than or equal to zero")
        Integer itemIndex
) {
}
