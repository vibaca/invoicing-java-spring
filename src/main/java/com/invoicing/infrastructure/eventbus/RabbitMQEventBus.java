package com.invoicing.infrastructure.eventbus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.invoicing.domain.shared.event.DomainEvent;
import com.invoicing.domain.shared.event.EventBus;
import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQEventBus implements EventBus {
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @SuppressFBWarnings(value = "EI_EXPOSE_REP2", justification = "RabbitTemplate and ObjectMapper are Spring-managed beans and should not be copied")
    public RabbitMQEventBus(RabbitTemplate rabbitTemplate, ObjectMapper objectMapper) {
        // RabbitTemplate and ObjectMapper are Spring-managed beans and should not be copied
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    @SuppressFBWarnings(value = "THROWS_METHOD_THROWS_RUNTIMEEXCEPTION", justification = "RuntimeException is intentional to propagate event publishing errors")
    public void publish(DomainEvent event) {
        try {
            String routingKey = event.eventName();
            String message = objectMapper.writeValueAsString(event);
            rabbitTemplate.convertAndSend("invoicing.exchange", routingKey, message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to publish event: " + event.eventName(), e);
        }
    }
}
