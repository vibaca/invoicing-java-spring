package com.invoicing.presentation.controller;

import com.invoicing.application.query.GetInvoiceListQuery;
import com.invoicing.application.query.handler.GetInvoiceListQueryHandler;
import com.invoicing.application.query.viewmodel.InvoiceListViewModel;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/invoices")
@Tag(name = "Invoices", description = "Invoice management API")
public class GetInvoiceListController {
    
    private final GetInvoiceListQueryHandler getInvoiceListQueryHandler;

    public GetInvoiceListController(GetInvoiceListQueryHandler getInvoiceListQueryHandler) {
        this.getInvoiceListQueryHandler = getInvoiceListQueryHandler;
    }

    @GetMapping
    @Operation(summary = "Get invoice list", description = "Retrieves a paginated list of invoices")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invoice list",
                    content = @Content(schema = @Schema(implementation = InvoiceListViewModel.class)))
    })
    public ResponseEntity<InvoiceListViewModel> list(
            @Parameter(description = "Page number", example = "1")
            @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Items per page", example = "10")
            @RequestParam(defaultValue = "10") int limit
    ) {
        InvoiceListViewModel result = getInvoiceListQueryHandler.handle(
                new GetInvoiceListQuery(page, limit)
        );
        return ResponseEntity.ok(result);
    }
}
