package com.ghostwatch.incident.dto;

import com.ghostwatch.incident.model.EventType;
import com.ghostwatch.incident.model.IncidentEvent;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class IncidentEventResponse {
    private Long id;
    private EventType eventType;
    private String fieldName;
    private String oldValue;
    private String newValue;
    private String comment;
    private String userName;
    private String userAvatarUrl;
    private LocalDateTime createdAt;

    public static IncidentEventResponse from(IncidentEvent event) {
        return IncidentEventResponse.builder()
                .id(event.getId())
                .eventType(event.getEventType())
                .fieldName(event.getFieldName())
                .oldValue(event.getOldValue())
                .newValue(event.getNewValue())
                .comment(event.getComment())
                .userName(event.getUser().getFullName())
                .userAvatarUrl(event.getUser().getAvatarUrl())
                .createdAt(event.getCreatedAt())
                .build();
    }
}
