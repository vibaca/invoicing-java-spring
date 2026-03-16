package com.invoicing.presentation.controller;

import com.invoicing.application.command.AddInvoiceItemCommand;
import com.invoicing.application.command.handler.AddInvoiceItemCommandHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoices", description = "Invoice management API")
public class AddInvoiceItemController {
    
    private final AddInvoiceItemCommandHandler addInvoiceItemCommandHandler;

    public AddInvoiceItemController(AddInvoiceItemCommandHandler addInvoiceItemCommandHandler) {
        this.addInvoiceItemCommandHandler = addInvoiceItemCommandHandler;
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Add item to invoice", description = "Adds an item to an existing invoice")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item added successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<Map<String, Object>> addItem(
            @Parameter(description = "Invoice ID", required = true)
            @PathVariable String id,
            @Valid @RequestBody AddInvoiceItemCommand command
    ) {
        AddInvoiceItemCommand commandWithId = new AddInvoiceItemCommand(
                id,
                command.productId(),
                command.description(),
                command.quantity(),
                command.unitPrice()
        );
        addInvoiceItemCommandHandler.handle(commandWithId);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Item added successfully");
        return ResponseEntity.ok(response);
    }
}
