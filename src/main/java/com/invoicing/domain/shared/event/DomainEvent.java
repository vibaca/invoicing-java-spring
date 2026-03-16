package com.invoicing.domain.shared.event;

import java.time.Instant;

public interface DomainEvent {
    Instant occurredOn();
    String eventName();
}
