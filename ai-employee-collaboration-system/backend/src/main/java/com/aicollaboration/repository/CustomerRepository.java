package com.aicollaboration.repository;

import com.aicollaboration.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
    
    /**
     * Search customers by name containing the search term (case-insensitive)
     */
    List<Customer> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find customers by type
     */
    List<Customer> findByType(String type);
    
    /**
     * Find customers by level
     */
    List<Customer> findByLevel(String level);
    
    /**
     * Find customers by industry
     */
    List<Customer> findByIndustry(String industry);
    
    /**
     * Find customers requiring follow-up (next_follow_up_at <= specified date)
     */
    @Query("SELECT c FROM Customer c WHERE c.nextFollowUpAt IS NOT NULL AND c.nextFollowUpAt <= :date")
    List<Customer> findCustomersRequiringFollowUp(@Param("date") LocalDateTime date);
    
    /**
     * Find customers by relationship score range
     */
    @Query("SELECT c FROM Customer c WHERE c.relationshipScore >= :minScore AND c.relationshipScore <= :maxScore")
    List<Customer> findByRelationshipScoreRange(@Param("minScore") Integer minScore, @Param("maxScore") Integer maxScore);
}
