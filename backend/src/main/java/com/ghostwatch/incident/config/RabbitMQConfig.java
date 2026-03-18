package com.ghostwatch.incident.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "incident.exchange";
    public static final String QUEUE_NOTIFICATIONS = "incident.notifications";
    public static final String QUEUE_AUDIT = "incident.audit";
    public static final String ROUTING_KEY_STATUS = "incident.status.*";
    public static final String ROUTING_KEY_CREATED = "incident.created";
    public static final String ROUTING_KEY_ASSIGNED = "incident.assigned";

    @Bean
    public TopicExchange incidentExchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(QUEUE_NOTIFICATIONS).build();
    }

    @Bean
    public Queue auditQueue() {
        return QueueBuilder.durable(QUEUE_AUDIT).build();
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange incidentExchange) {
        return BindingBuilder.bind(notificationQueue).to(incidentExchange).with("incident.#");
    }

    @Bean
    public Binding auditBinding(Queue auditQueue, TopicExchange incidentExchange) {
        return BindingBuilder.bind(auditQueue).to(incidentExchange).with("incident.#");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }
}
