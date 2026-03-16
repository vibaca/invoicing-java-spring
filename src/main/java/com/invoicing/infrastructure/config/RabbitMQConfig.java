package com.invoicing.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    public static final String EXCHANGE_NAME = "invoicing.exchange";
    public static final String QUEUE_INVOICE_CREATED = "invoicing.invoice.created";
    public static final String QUEUE_INVOICE_ITEM_ADDED = "invoicing.invoice.item.added";

    @Bean
    public TopicExchange invoicingExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    public Queue invoiceCreatedQueue() {
        return QueueBuilder.durable(QUEUE_INVOICE_CREATED).build();
    }

    @Bean
    public Queue invoiceItemAddedQueue() {
        return QueueBuilder.durable(QUEUE_INVOICE_ITEM_ADDED).build();
    }

    @Bean
    public Binding invoiceCreatedBinding() {
        return BindingBuilder
                .bind(invoiceCreatedQueue())
                .to(invoicingExchange())
                .with("invoice.created");
    }

    @Bean
    public Binding invoiceItemAddedBinding() {
        return BindingBuilder
                .bind(invoiceItemAddedQueue())
                .to(invoicingExchange())
                .with("invoice.item.added");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
