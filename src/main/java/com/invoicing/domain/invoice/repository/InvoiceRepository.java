package com.invoicing.domain.invoice.repository;

import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.valueobject.InvoiceNumber;

import java.util.List;
import java.util.Optional;

public interface InvoiceRepository {
    void save(Invoice invoice);
    Optional<Invoice> findById(InvoiceId id);
    Optional<Invoice> findByNumber(InvoiceNumber number);
    List<Invoice> findAll();
    boolean existsByNumber(InvoiceNumber number);
}
