package com.ghostwatch.incident.repository;

import com.ghostwatch.incident.model.Incident;
import com.ghostwatch.incident.model.IncidentStatus;
import com.ghostwatch.incident.model.Priority;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByStatus(IncidentStatus status);

    Page<Incident> findByAssignedToId(Long userId, Pageable pageable);

    @Query("SELECT i FROM Incident i WHERE " +
           "(:status IS NULL OR i.status = :status) AND " +
           "(:priority IS NULL OR i.priority = :priority) AND " +
           "(:assignedToId IS NULL OR i.assignedTo.id = :assignedToId)")
    Page<Incident> findWithFilters(
            @Param("status") IncidentStatus status,
            @Param("priority") Priority priority,
            @Param("assignedToId") Long assignedToId,
            Pageable pageable);

    @Query("SELECT i.status, COUNT(i) FROM Incident i GROUP BY i.status")
    List<Object[]> countByStatus();

    @Query("SELECT i.priority, COUNT(i) FROM Incident i GROUP BY i.priority")
    List<Object[]> countByPriority();

    @Query("SELECT COUNT(i) FROM Incident i WHERE i.slaDeadline < :now AND i.status NOT IN ('RESOLVED', 'CLOSED')")
    long countSlaBreaches(@Param("now") LocalDateTime now);

    @Query(value = "SELECT * FROM incidents WHERE search_vector @@ plainto_tsquery('english', :query)",
           countQuery = "SELECT COUNT(*) FROM incidents WHERE search_vector @@ plainto_tsquery('english', :query)",
           nativeQuery = true)
    Page<Incident> search(@Param("query") String query, Pageable pageable);
}
