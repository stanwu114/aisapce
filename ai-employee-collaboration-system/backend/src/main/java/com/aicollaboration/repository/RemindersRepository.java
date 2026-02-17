package com.aicollaboration.repository;

import com.aicollaboration.entity.Reminders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface RemindersRepository extends JpaRepository<Reminders, UUID> {
}
