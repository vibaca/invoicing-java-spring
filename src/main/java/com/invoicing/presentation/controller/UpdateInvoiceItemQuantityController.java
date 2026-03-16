package com.invoicing.presentation.controller;

import com.invoicing.application.command.UpdateInvoiceItemQuantityCommand;
import com.invoicing.application.command.UpdateInvoiceItemQuantityRequest;
import com.invoicing.application.command.handler.UpdateInvoiceItemQuantityCommandHandler;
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
public class UpdateInvoiceItemQuantityController {
    
    private final UpdateInvoiceItemQuantityCommandHandler updateInvoiceItemQuantityCommandHandler;

    public UpdateInvoiceItemQuantityController(
            UpdateInvoiceItemQuantityCommandHandler updateInvoiceItemQuantityCommandHandler
    ) {
        this.updateInvoiceItemQuantityCommandHandler = updateInvoiceItemQuantityCommandHandler;
    }

    @PatchMapping("/{id}/items/{itemIndex}")
    @Operation(summary = "Update item quantity", description = "Updates the quantity of an item in a draft invoice")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item quantity updated successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request - invoice must be in draft status, invalid quantity or item index"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<Map<String, Object>> updateItemQuantity(
            @Parameter(description = "Invoice ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Item index (0-based)", required = true, example = "0")
            @PathVariable Integer itemIndex,
            @Valid @RequestBody UpdateInvoiceItemQuantityRequest request
    ) {
        updateInvoiceItemQuantityCommandHandler.handle(
                new UpdateInvoiceItemQuantityCommand(id, itemIndex, request.quantity())
        );

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Item quantity updated successfully");
        return ResponseEntity.ok(response);
    }
}
