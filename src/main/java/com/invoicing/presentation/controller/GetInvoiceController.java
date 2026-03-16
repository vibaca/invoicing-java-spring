package com.invoicing.presentation.controller;

import com.invoicing.application.query.GetInvoiceQuery;
import com.invoicing.application.query.handler.GetInvoiceQueryHandler;
import com.invoicing.application.query.viewmodel.InvoiceViewModel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoices", description = "Invoice management API")
public class GetInvoiceController {
    
    private final GetInvoiceQueryHandler getInvoiceQueryHandler;

    public GetInvoiceController(GetInvoiceQueryHandler getInvoiceQueryHandler) {
        this.getInvoiceQueryHandler = getInvoiceQueryHandler;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get invoice by ID", description = "Retrieves an invoice by its ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice found",
                    content = @Content(schema = @Schema(implementation = InvoiceViewModel.class))),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<?> get(
            @Parameter(description = "Invoice ID", required = true)
            @PathVariable String id
    ) {
        InvoiceViewModel invoice = getInvoiceQueryHandler.handle(new GetInvoiceQuery(id));

        if (invoice == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "Invoice not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }

        return ResponseEntity.ok(invoice);
    }
}
