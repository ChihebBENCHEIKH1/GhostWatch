package com.ghostwatch.incident.repository;

import com.ghostwatch.incident.model.IncidentEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentEventRepository extends JpaRepository<IncidentEvent, Long> {
    List<IncidentEvent> findByIncidentIdOrderByCreatedAtDesc(Long incidentId);
}
