package com.aicollaboration.repository;

import com.aicollaboration.entity.AiMessages;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AiMessagesRepository extends JpaRepository<AiMessages, UUID> {
}
