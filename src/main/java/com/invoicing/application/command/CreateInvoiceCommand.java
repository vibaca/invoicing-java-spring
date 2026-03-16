package com.invoicing.application.command;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateInvoiceCommand(
        @NotBlank(message = "Invoice number is required")
        String invoiceNumber,
        @NotBlank(message = "Customer ID is required")
        String customerId,
        @NotNull(message = "Issue date is required")
        LocalDate issueDate,
        @NotNull(message = "Due date is required")
        LocalDate dueDate
) {
}
