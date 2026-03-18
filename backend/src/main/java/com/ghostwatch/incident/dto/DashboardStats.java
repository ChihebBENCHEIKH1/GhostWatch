package com.ghostwatch.incident.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Data
@Builder
public class DashboardStats {
    private long totalIncidents;
    private Map<String, Long> byStatus;
    private Map<String, Long> byPriority;
    private long slaBreaches;
    private double avgResolutionHours;
}
