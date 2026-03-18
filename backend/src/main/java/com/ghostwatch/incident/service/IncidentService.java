package com.ghostwatch.incident.service;

import com.ghostwatch.incident.dto.*;
import com.ghostwatch.incident.event.IncidentEventMessage;
import com.ghostwatch.incident.event.IncidentEventPublisher;
import com.ghostwatch.incident.exception.ResourceNotFoundException;
import com.ghostwatch.incident.model.*;
import com.ghostwatch.incident.repository.IncidentEventRepository;
import com.ghostwatch.incident.repository.IncidentRepository;
import com.ghostwatch.incident.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final IncidentEventRepository eventRepository;
    private final UserRepository userRepository;
    private final IncidentEventPublisher eventPublisher;

    @Transactional
    @CacheEvict(value = "dashboard-stats", allEntries = true)
    public IncidentResponse create(IncidentRequest request, User currentUser) {
        var incident = Incident.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority() != null ? request.getPriority() : Priority.MEDIUM)
                .severity(request.getSeverity() != null ? request.getSeverity() : Severity.SEV3)
                .status(IncidentStatus.OPEN)
                .createdBy(currentUser)
                .tags(request.getTags())
                .slaDeadline(calculateSlaDeadline(request.getPriority()))
                .build();

        if (request.getAssignedToId() != null) {
            var assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            incident.setAssignedTo(assignee);
        }

        incident = incidentRepository.save(incident);

        logEvent(incident, currentUser, EventType.CREATED, null, null, "OPEN", null);

        eventPublisher.publishCreated(IncidentEventMessage.builder()
                .incidentId(incident.getId())
                .title(incident.getTitle())
                .eventType("CREATED")
                .newValue("OPEN")
                .triggeredBy(currentUser.getFullName())
                .timestamp(LocalDateTime.now())
                .build());

        return IncidentResponse.from(incident);
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> findAll(IncidentStatus status, Priority priority, Long assignedToId, Pageable pageable) {
        return incidentRepository.findWithFilters(status, priority, assignedToId, pageable)
                .map(IncidentResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<IncidentResponse> search(String query, Pageable pageable) {
        return incidentRepository.search(query, pageable).map(IncidentResponse::from);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "incident-detail", key = "#id")
    public IncidentResponse findById(Long id) {
        return IncidentResponse.from(getIncident(id));
    }

    @Transactional
    @CacheEvict(value = {"incident-detail", "dashboard-stats"}, allEntries = true)
    public IncidentResponse update(Long id, IncidentRequest request, User currentUser) {
        var incident = getIncident(id);

        incident.setTitle(request.getTitle());
        incident.setDescription(request.getDescription());
        incident.setTags(request.getTags());

        if (request.getPriority() != null && request.getPriority() != incident.getPriority()) {
            logEvent(incident, currentUser, EventType.PRIORITY_CHANGED, "priority",
                    incident.getPriority().name(), request.getPriority().name(), null);
            incident.setPriority(request.getPriority());
        }

        if (request.getAssignedToId() != null) {
            var assignee = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));
            logEvent(incident, currentUser, EventType.ASSIGNED, "assignedTo",
                    incident.getAssignedTo() != null ? incident.getAssignedTo().getFullName() : null,
                    assignee.getFullName(), null);
            incident.setAssignedTo(assignee);
        }

        return IncidentResponse.from(incidentRepository.save(incident));
    }

    @Transactional
    @CacheEvict(value = {"incident-detail", "dashboard-stats"}, allEntries = true)
    public IncidentResponse updateStatus(Long id, StatusUpdateRequest request, User currentUser) {
        var incident = getIncident(id);
        var oldStatus = incident.getStatus();

        incident.setStatus(request.getStatus());

        logEvent(incident, currentUser, EventType.STATUS_CHANGED, "status",
                oldStatus.name(), request.getStatus().name(), request.getComment());

        var saved = incidentRepository.save(incident);

        eventPublisher.publishStatusChange(IncidentEventMessage.builder()
                .incidentId(saved.getId())
                .title(saved.getTitle())
                .eventType("STATUS_CHANGED")
                .oldValue(oldStatus.name())
                .newValue(request.getStatus().name())
                .triggeredBy(currentUser.getFullName())
                .timestamp(LocalDateTime.now())
                .build());

        return IncidentResponse.from(saved);
    }

    @Transactional
    @CacheEvict(value = {"incident-detail", "dashboard-stats"}, allEntries = true)
    public void delete(Long id) {
        if (!incidentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Incident not found: " + id);
        }
        incidentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "dashboard-stats")
    public DashboardStats getStats() {
        var byStatus = new LinkedHashMap<String, Long>();
        incidentRepository.countByStatus().forEach(row ->
                byStatus.put(((IncidentStatus) row[0]).name(), (Long) row[1]));

        var byPriority = new LinkedHashMap<String, Long>();
        incidentRepository.countByPriority().forEach(row ->
                byPriority.put(((Priority) row[0]).name(), (Long) row[1]));

        long slaBreaches = incidentRepository.countSlaBreaches(LocalDateTime.now());

        var allIncidents = incidentRepository.findAll();
        double avgHours = allIncidents.stream()
                .filter(i -> i.getResolvedAt() != null)
                .mapToLong(i -> Duration.between(i.getCreatedAt(), i.getResolvedAt()).toHours())
                .average()
                .orElse(0);

        return DashboardStats.builder()
                .totalIncidents(incidentRepository.count())
                .byStatus(byStatus)
                .byPriority(byPriority)
                .slaBreaches(slaBreaches)
                .avgResolutionHours(avgHours)
                .build();
    }

    private Incident getIncident(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident not found: " + id));
    }

    private void logEvent(Incident incident, User user, EventType type,
                          String field, String oldVal, String newVal, String comment) {
        var event = IncidentEvent.builder()
                .incident(incident)
                .user(user)
                .eventType(type)
                .fieldName(field)
                .oldValue(oldVal)
                .newValue(newVal)
                .comment(comment)
                .build();
        eventRepository.save(event);
    }

    private LocalDateTime calculateSlaDeadline(Priority priority) {
        if (priority == null) priority = Priority.MEDIUM;
        return switch (priority) {
            case CRITICAL -> LocalDateTime.now().plusHours(4);
            case HIGH -> LocalDateTime.now().plusHours(8);
            case MEDIUM -> LocalDateTime.now().plusHours(24);
            case LOW -> LocalDateTime.now().plusHours(72);
        };
    }
}
