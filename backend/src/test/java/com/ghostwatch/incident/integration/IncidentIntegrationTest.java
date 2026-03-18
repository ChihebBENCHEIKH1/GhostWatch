package com.ghostwatch.incident.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghostwatch.incident.dto.AuthRequest;
import com.ghostwatch.incident.dto.AuthResponse;
import com.ghostwatch.incident.dto.IncidentRequest;
import com.ghostwatch.incident.dto.RegisterRequest;
import com.ghostwatch.incident.model.Priority;
import com.ghostwatch.incident.model.Severity;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class IncidentIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("ghostwatch_test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static RabbitMQContainer rabbitmq = new RabbitMQContainer("rabbitmq:3-management-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbitmq::getHost);
        registry.add("spring.rabbitmq.port", rabbitmq::getAmqpPort);
        registry.add("spring.data.redis.host", () -> "localhost");
        registry.add("spring.data.redis.port", () -> "16379");
        registry.add("spring.autoconfigure.exclude", () ->
                "org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration");
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    private static String accessToken;

    @Test
    @Order(1)
    @DisplayName("Full auth flow — register then login")
    void authFlow() throws Exception {
        // Register
        var registerReq = new RegisterRequest();
        registerReq.setFullName("Integration Test User");
        registerReq.setEmail("integration@ghostwatch.io");
        registerReq.setPassword("password123");

        var registerResult = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.role").value("ENGINEER"))
                .andReturn();

        // Login with same credentials
        var loginReq = new AuthRequest();
        loginReq.setEmail("integration@ghostwatch.io");
        loginReq.setPassword("password123");

        var loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();

        var response = objectMapper.readValue(
                loginResult.getResponse().getContentAsString(), AuthResponse.class);
        accessToken = response.getAccessToken();
    }

    @Test
    @Order(2)
    @DisplayName("Full incident lifecycle — create, read, update status, delete")
    void incidentLifecycle() throws Exception {
        // Create
        var createReq = new IncidentRequest();
        createReq.setTitle("Database failover triggered");
        createReq.setDescription("Primary DB went down, failover to replica");
        createReq.setPriority(Priority.CRITICAL);
        createReq.setSeverity(Severity.SEV1);
        createReq.setTags(List.of("database", "production", "failover"));

        var createResult = mockMvc.perform(post("/api/incidents")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Database failover triggered"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.priority").value("CRITICAL"))
                .andExpect(jsonPath("$.slaDeadline").isNotEmpty())
                .andExpect(jsonPath("$.createdBy.fullName").value("Integration Test User"))
                .andReturn();

        var incidentId = objectMapper.readTree(
                createResult.getResponse().getContentAsString()).get("id").asLong();

        // Read
        mockMvc.perform(get("/api/incidents/" + incidentId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags[0]").value("database"));

        // Update status to IN_PROGRESS
        mockMvc.perform(patch("/api/incidents/" + incidentId + "/status")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"IN_PROGRESS\",\"comment\":\"Investigating\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        // Update status to RESOLVED
        mockMvc.perform(patch("/api/incidents/" + incidentId + "/status")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVED\",\"comment\":\"Fixed by restoring primary\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));

        // List all — should have our incident
        mockMvc.perform(get("/api/incidents")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));

        // Stats
        mockMvc.perform(get("/api/incidents/stats")
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncidents").value(1));

        // Delete
        mockMvc.perform(delete("/api/incidents/" + incidentId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNoContent());

        // Verify deleted
        mockMvc.perform(get("/api/incidents/" + incidentId)
                        .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isNotFound());
    }

    @Test
    @Order(3)
    @DisplayName("Unauthenticated requests should return 403")
    void unauthorizedAccess() throws Exception {
        mockMvc.perform(get("/api/incidents"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(4)
    @DisplayName("Duplicate registration should fail")
    void duplicateRegistration() throws Exception {
        var request = new RegisterRequest();
        request.setFullName("Duplicate User");
        request.setEmail("integration@ghostwatch.io");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
