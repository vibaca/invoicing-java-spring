package com.invoicing.presentation.controller;

import com.invoicing.application.command.RemoveInvoiceItemCommand;
import com.invoicing.application.command.handler.RemoveInvoiceItemCommandHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoices", description = "Invoice management API")
public class RemoveInvoiceItemController {
    
    private final RemoveInvoiceItemCommandHandler removeInvoiceItemCommandHandler;

    public RemoveInvoiceItemController(RemoveInvoiceItemCommandHandler removeInvoiceItemCommandHandler) {
        this.removeInvoiceItemCommandHandler = removeInvoiceItemCommandHandler;
    }

    @DeleteMapping("/{id}/items/{itemIndex}")
    @Operation(summary = "Remove item from invoice", description = "Removes an item from a draft invoice by index")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Item removed successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request - invoice must be in draft status or item index invalid"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<Map<String, Object>> removeItem(
            @Parameter(description = "Invoice ID", required = true)
            @PathVariable String id,
            @Parameter(description = "Item index (0-based)", required = true, example = "0")
            @PathVariable Integer itemIndex
    ) {
        removeInvoiceItemCommandHandler.handle(new RemoveInvoiceItemCommand(id, itemIndex));

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Item removed successfully");
        return ResponseEntity.ok(response);
    }
}
