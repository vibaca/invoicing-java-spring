package com.invoicing.infrastructure.persistence;

import com.invoicing.domain.invoice.Invoice;
import com.invoicing.domain.invoice.InvoiceItem;
import com.invoicing.domain.invoice.valueobject.InvoiceId;
import com.invoicing.domain.invoice.valueobject.InvoiceNumber;
import com.invoicing.domain.invoice.valueobject.InvoiceStatus;
import com.invoicing.domain.invoice.repository.InvoiceRepository;
import com.invoicing.domain.shared.valueobject.Money;
import com.invoicing.infrastructure.persistence.jpa.entity.InvoiceEntity;
import com.invoicing.infrastructure.persistence.jpa.entity.InvoiceItemEntity;
import com.invoicing.infrastructure.persistence.jpa.repository.JpaInvoiceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class JpaInvoiceRepositoryAdapter implements InvoiceRepository {
    private final JpaInvoiceRepository jpaInvoiceRepository;

    public JpaInvoiceRepositoryAdapter(JpaInvoiceRepository jpaInvoiceRepository) {
        this.jpaInvoiceRepository = jpaInvoiceRepository;
    }

    @Override
    public void save(Invoice invoice) {
        InvoiceEntity entity = jpaInvoiceRepository.findById(invoice.id().value())
                .map(existing -> updateEntity(existing, invoice))
                .orElseGet(() -> fromDomain(invoice));

        jpaInvoiceRepository.save(entity);
        jpaInvoiceRepository.flush(); // Ensure changes are persisted before transaction commits
    }

    @Override
    public Optional<Invoice> findById(InvoiceId id) {
        return jpaInvoiceRepository.findById(id.value())
                .map(this::toDomain);
    }

    @Override
    public Optional<Invoice> findByNumber(InvoiceNumber number) {
        return jpaInvoiceRepository.findByNumber(number.value())
                .map(this::toDomain);
    }

    @Override
    public List<Invoice> findAll() {
        return jpaInvoiceRepository.findAll().stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public boolean existsByNumber(InvoiceNumber number) {
        return jpaInvoiceRepository.existsByNumber(number.value());
    }

    public Page<Invoice> findAll(Pageable pageable) {
        return jpaInvoiceRepository.findAll(pageable)
                .map(this::toDomain);
    }

    private InvoiceEntity fromDomain(Invoice invoice) {
        InvoiceEntity entity = new InvoiceEntity();
        entity.setId(invoice.id().value());
        entity.setNumber(invoice.number().value());
        entity.setCustomerId(invoice.customerId());
        entity.setStatus(invoice.status().value());
        entity.setIssueDate(invoice.issueDate());
        entity.setDueDate(invoice.dueDate());
        entity.setTotalAmount(invoice.totalAmount().amount());
        entity.setCurrency(invoice.totalAmount().currency());
        entity.setCreatedAt(invoice.createdAt());
        entity.setUpdatedAt(invoice.updatedAt());

        List<InvoiceItemEntity> itemEntities = new ArrayList<>();
        for (InvoiceItem item : invoice.items()) {
            InvoiceItemEntity itemEntity = new InvoiceItemEntity();
            itemEntity.setInvoice(entity);
            itemEntity.setProductId(item.productId());
            itemEntity.setDescription(item.description());
            itemEntity.setQuantity(item.quantity());
            itemEntity.setUnitPrice(item.unitPrice().amount());
            itemEntity.setTotalPrice(item.totalPrice().amount());
            itemEntity.setCurrency(item.unitPrice().currency());
            itemEntities.add(itemEntity);
        }
        entity.setItems(itemEntities);

        return entity;
    }

    private InvoiceEntity updateEntity(InvoiceEntity entity, Invoice invoice) {
        entity.setStatus(invoice.status().value());
        entity.setTotalAmount(invoice.totalAmount().amount());
        entity.setUpdatedAt(invoice.updatedAt());

        // Update items
        entity.getItems().clear();
        for (InvoiceItem item : invoice.items()) {
            InvoiceItemEntity itemEntity = new InvoiceItemEntity();
            itemEntity.setInvoice(entity);
            itemEntity.setProductId(item.productId());
            itemEntity.setDescription(item.description());
            itemEntity.setQuantity(item.quantity());
            itemEntity.setUnitPrice(item.unitPrice().amount());
            itemEntity.setTotalPrice(item.totalPrice().amount());
            itemEntity.setCurrency(item.unitPrice().currency());
            entity.getItems().add(itemEntity);
        }

        return entity;
    }

    private Invoice toDomain(InvoiceEntity entity) {
        // Reconstruct status
        InvoiceStatus status;
        switch (entity.getStatus()) {
            case "issued" -> status = InvoiceStatus.issued();
            case "paid" -> status = InvoiceStatus.paid();
            case "cancelled" -> status = InvoiceStatus.cancelled();
            default -> status = InvoiceStatus.draft();
        }

        // Reconstruct items
        List<InvoiceItem> items = entity.getItems().stream()
                .map(itemEntity -> new InvoiceItem(
                        itemEntity.getProductId(),
                        itemEntity.getDescription(),
                        itemEntity.getQuantity(),
                        Money.of(itemEntity.getUnitPrice(), itemEntity.getCurrency())
                ))
                .toList();

        // Reconstruct money
        Money totalAmount = Money.of(entity.getTotalAmount(), entity.getCurrency());

        // Reconstruct invoice without firing events
        return Invoice.reconstruct(
                InvoiceId.fromString(entity.getId()),
                InvoiceNumber.fromString(entity.getNumber()),
                entity.getCustomerId(),
                status,
                entity.getIssueDate(),
                entity.getDueDate(),
                items,
                totalAmount,
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
