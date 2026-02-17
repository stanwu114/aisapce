package com.aicollaboration.repository;

import com.aicollaboration.entity.AiSessions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AiSessionsRepository extends JpaRepository<AiSessions, UUID> {
}
