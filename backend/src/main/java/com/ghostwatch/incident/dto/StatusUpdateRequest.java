package com.ghostwatch.incident.dto;

import com.ghostwatch.incident.model.IncidentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {
    @NotNull
    private IncidentStatus status;
    private String comment;
}
