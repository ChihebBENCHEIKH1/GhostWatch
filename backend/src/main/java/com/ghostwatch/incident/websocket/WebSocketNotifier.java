package com.ghostwatch.incident.websocket;

import com.ghostwatch.incident.event.IncidentEventMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketNotifier {

    private final SimpMessagingTemplate messagingTemplate;

    public void broadcastIncidentUpdate(IncidentEventMessage message) {
        log.debug("Broadcasting incident update via WebSocket: {}", message.getIncidentId());
        messagingTemplate.convertAndSend("/topic/incidents", message);
    }

    public void notifyUser(String userEmail, IncidentEventMessage message) {
        log.debug("Sending notification to user {}: incident {}", userEmail, message.getIncidentId());
        messagingTemplate.convertAndSendToUser(userEmail, "/queue/notifications", message);
    }
}
