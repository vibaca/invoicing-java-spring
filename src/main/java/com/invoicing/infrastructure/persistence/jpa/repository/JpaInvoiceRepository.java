package com.invoicing.infrastructure.persistence.jpa.repository;

import com.invoicing.infrastructure.persistence.jpa.entity.InvoiceEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaInvoiceRepository extends JpaRepository<InvoiceEntity, String> {
    Optional<InvoiceEntity> findByNumber(String number);
    boolean existsByNumber(String number);
    Page<InvoiceEntity> findAll(Pageable pageable);
}
