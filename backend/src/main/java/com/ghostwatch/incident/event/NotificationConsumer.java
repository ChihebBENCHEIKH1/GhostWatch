package com.ghostwatch.incident.event;

import com.ghostwatch.incident.config.RabbitMQConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationConsumer {

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NOTIFICATIONS)
    public void handleNotification(IncidentEventMessage message) {
        log.info("Notification — [{}] incident #{}: {} → {}",
                message.getEventType(),
                message.getIncidentId(),
                message.getOldValue(),
                message.getNewValue());

        // In production: send email, Slack webhook, push notification, etc.
        switch (message.getEventType()) {
            case "STATUS_CHANGED" -> log.info("Status changed to {} for incident '{}' by {}",
                    message.getNewValue(), message.getTitle(), message.getTriggeredBy());
            case "CREATED" -> log.info("New incident '{}' created by {}",
                    message.getTitle(), message.getTriggeredBy());
            case "ASSIGNED" -> log.info("Incident '{}' assigned to {}",
                    message.getTitle(), message.getAssignedTo());
        }
    }
}
