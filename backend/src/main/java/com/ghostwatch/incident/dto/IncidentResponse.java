package com.ghostwatch.incident.dto;

import com.ghostwatch.incident.model.*;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class IncidentResponse {
    private Long id;
    private String title;
    private String description;
    private IncidentStatus status;
    private Priority priority;
    private Severity severity;
    private UserSummary assignedTo;
    private UserSummary createdBy;
    private LocalDateTime resolvedAt;
    private LocalDateTime slaDeadline;
    private List<String> tags;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static IncidentResponse from(Incident incident) {
        return IncidentResponse.builder()
                .id(incident.getId())
                .title(incident.getTitle())
                .description(incident.getDescription())
                .status(incident.getStatus())
                .priority(incident.getPriority())
                .severity(incident.getSeverity())
                .assignedTo(incident.getAssignedTo() != null ? UserSummary.from(incident.getAssignedTo()) : null)
                .createdBy(UserSummary.from(incident.getCreatedBy()))
                .resolvedAt(incident.getResolvedAt())
                .slaDeadline(incident.getSlaDeadline())
                .tags(incident.getTags())
                .createdAt(incident.getCreatedAt())
                .updatedAt(incident.getUpdatedAt())
                .build();
    }

    @Data
    @Builder
    public static class UserSummary {
        private Long id;
        private String fullName;
        private String email;
        private String avatarUrl;

        public static UserSummary from(User user) {
            return UserSummary.builder()
                    .id(user.getId())
                    .fullName(user.getFullName())
                    .email(user.getEmail())
                    .avatarUrl(user.getAvatarUrl())
                    .build();
        }
    }
}
