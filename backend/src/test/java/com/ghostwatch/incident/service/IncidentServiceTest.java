package com.ghostwatch.incident.service;

import com.ghostwatch.incident.dto.IncidentRequest;
import com.ghostwatch.incident.dto.StatusUpdateRequest;
import com.ghostwatch.incident.event.IncidentEventPublisher;
import com.ghostwatch.incident.exception.ResourceNotFoundException;
import com.ghostwatch.incident.model.*;
import com.ghostwatch.incident.repository.IncidentEventRepository;
import com.ghostwatch.incident.repository.IncidentRepository;
import com.ghostwatch.incident.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncidentServiceTest {

    @Mock private IncidentRepository incidentRepository;
    @Mock private IncidentEventRepository eventRepository;
    @Mock private UserRepository userRepository;
    @Mock private IncidentEventPublisher eventPublisher;

    @InjectMocks private IncidentService incidentService;

    private User currentUser;
    private Incident testIncident;

    @BeforeEach
    void setUp() {
        currentUser = User.builder()
                .id(1L)
                .email("engineer@ghostwatch.io")
                .fullName("Test Engineer")
                .role(Role.ENGINEER)
                .build();

        testIncident = Incident.builder()
                .id(1L)
                .title("Database connection pool exhausted")
                .description("PostgreSQL max connections reached")
                .status(IncidentStatus.OPEN)
                .priority(Priority.CRITICAL)
                .severity(Severity.SEV1)
                .createdBy(currentUser)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .slaDeadline(LocalDateTime.now().plusHours(4))
                .tags(List.of("database", "production"))
                .build();
    }

    @Nested
    @DisplayName("Create Incident")
    class CreateTests {

        @Test
        @DisplayName("should create incident with SLA and publish event")
        void createWithDefaults() {
            var request = new IncidentRequest();
            request.setTitle("API gateway timeout");
            request.setDescription("Upstream timeout on /api/v2");
            request.setPriority(Priority.HIGH);
            request.setSeverity(Severity.SEV2);
            request.setTags(List.of("api", "gateway"));

            when(incidentRepository.save(any())).thenAnswer(inv -> {
                Incident saved = inv.getArgument(0);
                saved.setId(2L);
                saved.setCreatedAt(LocalDateTime.now());
                saved.setUpdatedAt(LocalDateTime.now());
                return saved;
            });
            when(eventRepository.save(any())).thenReturn(null);

            var response = incidentService.create(request, currentUser);

            assertThat(response.getTitle()).isEqualTo("API gateway timeout");
            assertThat(response.getCreatedBy().getFullName()).isEqualTo("Test Engineer");
            verify(eventPublisher).publishCreated(any());
            verify(eventRepository).save(any());
        }

        @Test
        @DisplayName("should assign user when assignedToId provided")
        void createWithAssignment() {
            var assignee = User.builder().id(2L).fullName("On-Call Engineer").email("oncall@ghostwatch.io").build();
            var request = new IncidentRequest();
            request.setTitle("Memory leak detected");
            request.setAssignedToId(2L);

            when(userRepository.findById(2L)).thenReturn(Optional.of(assignee));
            when(incidentRepository.save(any())).thenAnswer(inv -> {
                Incident saved = inv.getArgument(0);
                saved.setId(3L);
                saved.setCreatedAt(LocalDateTime.now());
                saved.setUpdatedAt(LocalDateTime.now());
                return saved;
            });
            when(eventRepository.save(any())).thenReturn(null);

            var response = incidentService.create(request, currentUser);

            assertThat(response.getAssignedTo()).isNotNull();
            assertThat(response.getAssignedTo().getFullName()).isEqualTo("On-Call Engineer");
        }
    }

    @Nested
    @DisplayName("Update Status")
    class StatusUpdateTests {

        @Test
        @DisplayName("should transition status and publish event")
        void updateStatusSuccess() {
            var request = new StatusUpdateRequest();
            request.setStatus(IncidentStatus.IN_PROGRESS);
            request.setComment("Investigating root cause");

            when(incidentRepository.findById(1L)).thenReturn(Optional.of(testIncident));
            when(incidentRepository.save(any())).thenReturn(testIncident);
            when(eventRepository.save(any())).thenReturn(null);

            var response = incidentService.updateStatus(1L, request, currentUser);

            verify(eventPublisher).publishStatusChange(argThat(msg ->
                    msg.getOldValue().equals("OPEN") && msg.getNewValue().equals("IN_PROGRESS")
            ));
        }

        @Test
        @DisplayName("should throw when incident not found")
        void updateStatusNotFound() {
            var request = new StatusUpdateRequest();
            request.setStatus(IncidentStatus.RESOLVED);

            when(incidentRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> incidentService.updateStatus(999L, request, currentUser))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("999");
        }
    }

    @Nested
    @DisplayName("Query Incidents")
    class QueryTests {

        @Test
        @DisplayName("should return filtered page of incidents")
        void findAllWithFilters() {
            var page = new PageImpl<>(List.of(testIncident));
            when(incidentRepository.findWithFilters(any(), any(), any(), any())).thenReturn(page);

            var result = incidentService.findAll(IncidentStatus.OPEN, Priority.CRITICAL, null, PageRequest.of(0, 20));

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getPriority()).isEqualTo(Priority.CRITICAL);
        }

        @Test
        @DisplayName("should return stats with aggregations")
        void getStatsSuccess() {
            when(incidentRepository.countByStatus()).thenReturn(List.of(
                    new Object[]{IncidentStatus.OPEN, 5L},
                    new Object[]{IncidentStatus.RESOLVED, 3L}
            ));
            when(incidentRepository.countByPriority()).thenReturn(List.of(
                    new Object[]{Priority.CRITICAL, 2L},
                    new Object[]{Priority.HIGH, 6L}
            ));
            when(incidentRepository.countSlaBreaches(any())).thenReturn(1L);
            when(incidentRepository.count()).thenReturn(8L);
            when(incidentRepository.findAll()).thenReturn(List.of(testIncident));

            var stats = incidentService.getStats();

            assertThat(stats.getTotalIncidents()).isEqualTo(8);
            assertThat(stats.getByStatus()).containsEntry("OPEN", 5L);
            assertThat(stats.getSlaBreaches()).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("Delete Incident")
    class DeleteTests {

        @Test
        @DisplayName("should delete existing incident")
        void deleteSuccess() {
            when(incidentRepository.existsById(1L)).thenReturn(true);
            incidentService.delete(1L);
            verify(incidentRepository).deleteById(1L);
        }

        @Test
        @DisplayName("should throw when deleting non-existent incident")
        void deleteNotFound() {
            when(incidentRepository.existsById(999L)).thenReturn(false);
            assertThatThrownBy(() -> incidentService.delete(999L))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
