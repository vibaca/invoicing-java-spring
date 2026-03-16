package com.invoicing.infrastructure.config;

import com.invoicing.domain.invoice.repository.InvoiceRepository;
import com.invoicing.infrastructure.persistence.JpaInvoiceRepositoryAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RepositoryConfig {
    @Bean
    public InvoiceRepository invoiceRepository(JpaInvoiceRepositoryAdapter jpaInvoiceRepositoryAdapter) {
        return jpaInvoiceRepositoryAdapter;
    }
}
