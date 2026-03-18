package com.ghostwatch.incident.event;

import com.ghostwatch.incident.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AuditConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_AUDIT)
    public void handleAudit(IncidentEventMessage message) {
        log.info("Audit log — incident={}, type={}, by={}, at={}",
                message.getIncidentId(),
                message.getEventType(),
                message.getTriggeredBy(),
                message.getTimestamp());
    }
}
