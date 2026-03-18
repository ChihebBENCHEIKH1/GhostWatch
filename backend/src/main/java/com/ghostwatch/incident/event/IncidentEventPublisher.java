package com.ghostwatch.incident.event;

import com.ghostwatch.incident.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class IncidentEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishStatusChange(IncidentEventMessage message) {
        String routingKey = "incident.status." + message.getNewValue().toLowerCase();
        publish(routingKey, message);
    }

    public void publishCreated(IncidentEventMessage message) {
        publish(RabbitMQConfig.ROUTING_KEY_CREATED, message);
    }

    public void publishAssigned(IncidentEventMessage message) {
        publish(RabbitMQConfig.ROUTING_KEY_ASSIGNED, message);
    }

    private void publish(String routingKey, IncidentEventMessage message) {
        log.info("Publishing event [{}]: incident={}, type={}", routingKey, message.getIncidentId(), message.getEventType());
        rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, message);
    }
}
