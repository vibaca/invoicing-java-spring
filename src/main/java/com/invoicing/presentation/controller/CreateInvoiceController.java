package com.invoicing.presentation.controller;

import com.invoicing.application.command.CreateInvoiceCommand;
import com.invoicing.application.command.handler.CreateInvoiceCommandHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoices", description = "Invoice management API")
public class CreateInvoiceController {
    
    private final CreateInvoiceCommandHandler createInvoiceCommandHandler;

    public CreateInvoiceController(CreateInvoiceCommandHandler createInvoiceCommandHandler) {
        this.createInvoiceCommandHandler = createInvoiceCommandHandler;
    }

    @PostMapping
    @Operation(summary = "Create a new invoice", description = "Creates a new invoice with the provided details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Invoice created successfully",
                    content = @Content(schema = @Schema(implementation = Map.class))),
            @ApiResponse(responseCode = "400", description = "Bad request")
    })
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CreateInvoiceCommand command) {
        String invoiceId = createInvoiceCommandHandler.handle(command);

        Map<String, Object> response = new HashMap<>();
        response.put("id", invoiceId);
        response.put("message", "Invoice created successfully");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
