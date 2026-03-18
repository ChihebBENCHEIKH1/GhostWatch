package com.ghostwatch.incident.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghostwatch.incident.config.JwtService;
import com.ghostwatch.incident.dto.DashboardStats;
import com.ghostwatch.incident.dto.IncidentRequest;
import com.ghostwatch.incident.dto.IncidentResponse;
import com.ghostwatch.incident.model.IncidentStatus;
import com.ghostwatch.incident.model.Priority;
import com.ghostwatch.incident.model.Severity;
import com.ghostwatch.incident.service.IncidentService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(IncidentController.class)
@AutoConfigureMockMvc(addFilters = false)
class IncidentControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private IncidentService incidentService;
    @MockBean private JwtService jwtService;
    @MockBean private UserDetailsService userDetailsService;

    private IncidentResponse sampleResponse() {
        return IncidentResponse.builder()
                .id(1L)
                .title("API latency spike")
                .status(IncidentStatus.OPEN)
                .priority(Priority.HIGH)
                .severity(Severity.SEV2)
                .createdBy(IncidentResponse.UserSummary.builder()
                        .id(1L).fullName("Test User").email("test@ghostwatch.io").build())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .tags(List.of("api", "latency"))
                .build();
    }

    @Test
    @DisplayName("GET /api/incidents — 200 with paginated results")
    void getIncidents() throws Exception {
        var page = new PageImpl<>(List.of(sampleResponse()));
        when(incidentService.findAll(any(), any(), any(), any())).thenReturn(page);

        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("API latency spike"))
                .andExpect(jsonPath("$.content[0].priority").value("HIGH"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/incidents/{id} — 200")
    void getIncidentById() throws Exception {
        when(incidentService.findById(1L)).thenReturn(sampleResponse());

        mockMvc.perform(get("/api/incidents/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("API latency spike"));
    }

    @Test
    @DisplayName("POST /api/incidents — 201 created")
    void createIncident() throws Exception {
        var request = new IncidentRequest();
        request.setTitle("New incident");
        request.setPriority(Priority.MEDIUM);

        when(incidentService.create(any(), any())).thenReturn(sampleResponse());

        mockMvc.perform(post("/api/incidents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("DELETE /api/incidents/{id} — 204 no content")
    void deleteIncident() throws Exception {
        mockMvc.perform(delete("/api/incidents/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/incidents/stats — 200 with aggregations")
    void getStats() throws Exception {
        var stats = DashboardStats.builder()
                .totalIncidents(42)
                .byStatus(Map.of("OPEN", 15L, "RESOLVED", 20L))
                .byPriority(Map.of("CRITICAL", 5L, "HIGH", 12L))
                .slaBreaches(3)
                .avgResolutionHours(6.5)
                .build();

        when(incidentService.getStats()).thenReturn(stats);

        mockMvc.perform(get("/api/incidents/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncidents").value(42))
                .andExpect(jsonPath("$.slaBreaches").value(3))
                .andExpect(jsonPath("$.avgResolutionHours").value(6.5));
    }
}
