package com.invoicing.infrastructure.persistence.jpa.entity;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "invoice_items")
public class InvoiceItemEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private InvoiceEntity invoice;

    @Column(nullable = false)
    private String productId;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private BigDecimal totalPrice;

    @Column(nullable = false)
    private String currency;

    public InvoiceItemEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP", justification = "InvoiceEntity is a JPA entity and needs to maintain bidirectional relationship")
    public InvoiceEntity getInvoice() {
        // InvoiceEntity is a JPA entity and needs to maintain bidirectional relationship
        // Suppressing warning as this is required for JPA entity relationships
        return invoice;
    }

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "InvoiceEntity is a JPA entity and needs to maintain bidirectional relationship")
    public void setInvoice(InvoiceEntity invoice) {
        // InvoiceEntity is a JPA entity and needs to maintain bidirectional relationship
        // Suppressing warning as this is required for JPA entity relationships
        this.invoice = invoice;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
