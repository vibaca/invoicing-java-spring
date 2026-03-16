package com.invoicing.application.query;

public record GetInvoiceListQuery(int page, int limit) {
    public GetInvoiceListQuery {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be greater than 0");
        }
        if (limit < 1) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }
    }
}
