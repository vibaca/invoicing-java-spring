package com.invoicing.presentation.controller;

import com.invoicing.application.command.IssueInvoiceCommand;
import com.invoicing.application.command.handler.IssueInvoiceCommandHandler;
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
public class IssueInvoiceController {
    
    private final IssueInvoiceCommandHandler issueInvoiceCommandHandler;

    public IssueInvoiceController(IssueInvoiceCommandHandler issueInvoiceCommandHandler) {
        this.issueInvoiceCommandHandler = issueInvoiceCommandHandler;
    }

    @PostMapping("/{id}/issue")
    @Operation(summary = "Issue invoice", description = "Marks an invoice as issued")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice issued successfully"),
            @ApiResponse(responseCode = "400", description = "Bad request"),
            @ApiResponse(responseCode = "404", description = "Invoice not found")
    })
    public ResponseEntity<Map<String, Object>> issue(
            @Parameter(description = "Invoice ID", required = true)
            @PathVariable String id
    ) {
        issueInvoiceCommandHandler.handle(new IssueInvoiceCommand(id));

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Invoice issued successfully");
        return ResponseEntity.ok(response);
    }
}
