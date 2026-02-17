package com.aicollaboration.repository;

import com.aicollaboration.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ProjectRepository extends JpaRepository<Project, UUID> {
    
    /**
     * Find projects by customer ID
     */
    List<Project> findByCustomerId(UUID customerId);
    
    /**
     * Find projects by status
     */
    List<Project> findByStatus(String status);
    
    /**
     * Search projects by name containing the search term (case-insensitive)
     */
    List<Project> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find projects by status ordered by updated date descending
     */
    List<Project> findByStatusOrderByUpdatedAtDesc(String status);
}
