package com.invoicing.application.command;

import jakarta.validation.constraints.NotBlank;

public record IssueInvoiceCommand(
        @NotBlank(message = "Invoice ID is required")
        String invoiceId
) {
}
