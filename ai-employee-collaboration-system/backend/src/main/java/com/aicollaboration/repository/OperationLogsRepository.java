package com.aicollaboration.repository;

import com.aicollaboration.entity.OperationLogs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OperationLogsRepository extends JpaRepository<OperationLogs, UUID> {
}
