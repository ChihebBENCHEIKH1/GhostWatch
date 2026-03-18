package com.ghostwatch.incident.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentEventMessage implements Serializable {
    private Long incidentId;
    private String title;
    private String eventType;
    private String oldValue;
    private String newValue;
    private String triggeredBy;
    private String assignedTo;
    private LocalDateTime timestamp;
}
