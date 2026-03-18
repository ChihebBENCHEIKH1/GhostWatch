package com.ghostwatch.incident.dto;

import com.ghostwatch.incident.model.Priority;
import com.ghostwatch.incident.model.Severity;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class IncidentRequest {
    @NotBlank
    private String title;
    private String description;
    private Priority priority;
    private Severity severity;
    private Long assignedToId;
    private List<String> tags;
}
