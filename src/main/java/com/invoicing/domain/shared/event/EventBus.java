package com.invoicing.domain.shared.event;

public interface EventBus {
    void publish(DomainEvent event);
}
