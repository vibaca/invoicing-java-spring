package com.invoicing.infrastructure.config;

import com.invoicing.domain.shared.event.EventBus;
import com.invoicing.infrastructure.eventbus.RabbitMQEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBusConfig {
    @Bean
    public EventBus eventBus(RabbitMQEventBus rabbitMQEventBus) {
        return rabbitMQEventBus;
    }
}
