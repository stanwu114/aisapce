package com.aicollaboration.service;

import com.aicollaboration.entity.Reminders;
import com.aicollaboration.repository.RemindersRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReminderService {

    private final RemindersRepository remindersRepository;

    public Optional<Reminders> findById(UUID id) {
        return remindersRepository.findById(id);
    }

    public List<Reminders> findAll() {
        return remindersRepository.findAll();
    }

    public List<Reminders> findPendingReminders() {
        return findByStatus("PENDING");
    }

    public List<Reminders> findByStatus(String status) {
        return remindersRepository.findAll().stream()
            .filter(r -> status.equals(r.getStatus()))
            .toList();
    }

    public List<Reminders> findDueReminders() {
        return findDueReminders(LocalDateTime.now());
    }

    public List<Reminders> findDueReminders(LocalDateTime currentTime) {
        return remindersRepository.findAll().stream()
            .filter(r -> "PENDING".equals(r.getStatus()))
            .filter(r -> r.getRemindAt() != null && !r.getRemindAt().isAfter(currentTime))
            .filter(r -> r.getSnoozedUntil() == null || !r.getSnoozedUntil().isAfter(currentTime))
            .toList();
    }

    public List<Reminders> findByProjectId(UUID projectId) {
        return remindersRepository.findAll().stream()
            .filter(r -> projectId.equals(r.getProjectId()))
            .toList();
    }

    public List<Reminders> findByCustomerId(UUID customerId) {
        return remindersRepository.findAll().stream()
            .filter(r -> customerId.equals(r.getCustomerId()))
            .toList();
    }

    public List<Reminders> findByPriority(String priority) {
        return remindersRepository.findAll().stream()
            .filter(r -> priority.equals(r.getPriority()))
            .toList();
    }

    public List<Reminders> findHighPriorityReminders() {
        return findByPriority("high");
    }

    @Transactional
    public Reminders save(Reminders reminder) {
        return remindersRepository.save(reminder);
    }

    @Transactional
    public Reminders create(Reminders reminder) {
        if (reminder.getId() == null) {
            reminder.setId(UUID.randomUUID());
        }
        
        Reminders saved = remindersRepository.save(reminder);
        scheduleNotification(saved);
        
        return saved;
    }

    @Transactional
    public Optional<Reminders> update(UUID id, Reminders updatedReminder) {
        return remindersRepository.findById(id).map(existing -> {
            boolean rescheduleNeeded = false;
            
            if (updatedReminder.getTitle() != null) existing.setTitle(updatedReminder.getTitle());
            if (updatedReminder.getDescription() != null) existing.setDescription(updatedReminder.getDescription());
            if (updatedReminder.getType() != null) existing.setType(updatedReminder.getType());
            if (updatedReminder.getProjectId() != null) existing.setProjectId(updatedReminder.getProjectId());
            if (updatedReminder.getCustomerId() != null) existing.setCustomerId(updatedReminder.getCustomerId());
            if (updatedReminder.getInteractionId() != null) existing.setInteractionId(updatedReminder.getInteractionId());
            
            if (updatedReminder.getRemindAt() != null) {
                existing.setRemindAt(updatedReminder.getRemindAt());
                rescheduleNeeded = true;
            }
            if (updatedReminder.getRepeatType() != null) existing.setRepeatType(updatedReminder.getRepeatType());
            if (updatedReminder.getRepeatConfig() != null) existing.setRepeatConfig(updatedReminder.getRepeatConfig());
            if (updatedReminder.getPriority() != null) existing.setPriority(updatedReminder.getPriority());
            if (updatedReminder.getStatus() != null) existing.setStatus(updatedReminder.getStatus());
            if (updatedReminder.getSnoozedUntil() != null) existing.setSnoozedUntil(updatedReminder.getSnoozedUntil());
            if (updatedReminder.getNotificationChannels() != null) existing.setNotificationChannels(updatedReminder.getNotificationChannels());
            
            Reminders saved = remindersRepository.save(existing);
            
            if (rescheduleNeeded) {
                scheduleNotification(saved);
            }
            
            return saved;
        });
    }

    @Transactional
    public Optional<Reminders> markAsDone(UUID id) {
        return remindersRepository.findById(id).map(reminder -> {
            reminder.setStatus("DONE");
            return remindersRepository.save(reminder);
        });
    }

    @Transactional
    public Optional<Reminders> dismiss(UUID id) {
        return remindersRepository.findById(id).map(reminder -> {
            reminder.setStatus("DISMISSED");
            return remindersRepository.save(reminder);
        });
    }

    @Transactional
    public Optional<Reminders> snooze(UUID id, LocalDateTime snoozeUntil) {
        return remindersRepository.findById(id).map(reminder -> {
            reminder.setStatus("SNOOZED");
            reminder.setSnoozedUntil(snoozeUntil);
            Reminders saved = remindersRepository.save(reminder);
            scheduleNotification(saved);
            return saved;
        });
    }

    @Transactional
    public Optional<Reminders> snoozeForMinutes(UUID id, int minutes) {
        LocalDateTime snoozeUntil = LocalDateTime.now().plusMinutes(minutes);
        return snooze(id, snoozeUntil);
    }

    @Transactional
    public Optional<Reminders> reschedule(UUID id, LocalDateTime newRemindAt) {
        return remindersRepository.findById(id).map(reminder -> {
            reminder.setRemindAt(newRemindAt);
            reminder.setStatus("PENDING");
            reminder.setSnoozedUntil(null);
            Reminders saved = remindersRepository.save(reminder);
            scheduleNotification(saved);
            return saved;
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        remindersRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (remindersRepository.existsById(id)) {
            remindersRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return remindersRepository.existsById(id);
    }

    public long count() {
        return remindersRepository.count();
    }

    private void scheduleNotification(Reminders reminder) {
        log.info("Scheduling notification for reminder: {} at {}", reminder.getId(), reminder.getRemindAt());
        log.debug("Notification channels: {}", reminder.getNotificationChannels());
        log.debug("Priority: {}", reminder.getPriority());
    }

    public void processScheduledReminders() {
        List<Reminders> dueReminders = findDueReminders();
        log.info("Processing {} due reminders", dueReminders.size());
        
        for (Reminders reminder : dueReminders) {
            sendNotification(reminder);
            
            if (!"none".equals(reminder.getRepeatType())) {
                createNextOccurrence(reminder);
            }
        }
    }

    private void sendNotification(Reminders reminder) {
        log.info("Sending notification for reminder: {}", reminder.getId());
        log.debug("Title: {}", reminder.getTitle());
        log.debug("Channels: {}", reminder.getNotificationChannels());
        
        for (String channel : reminder.getNotificationChannels()) {
            sendNotificationToChannel(reminder, channel);
        }
    }

    private void sendNotificationToChannel(Reminders reminder, String channel) {
        log.debug("Sending notification to channel '{}' for reminder: {}", channel, reminder.getId());
    }

    private void createNextOccurrence(Reminders reminder) {
        log.info("Creating next occurrence for repeating reminder: {}", reminder.getId());
        LocalDateTime nextRemindAt = calculateNextOccurrence(reminder);
        
        if (nextRemindAt != null) {
            Reminders nextReminder = Reminders.builder()
                .id(UUID.randomUUID())
                .title(reminder.getTitle())
                .description(reminder.getDescription())
                .type(reminder.getType())
                .projectId(reminder.getProjectId())
                .customerId(reminder.getCustomerId())
                .interactionId(reminder.getInteractionId())
                .remindAt(nextRemindAt)
                .repeatType(reminder.getRepeatType())
                .repeatConfig(reminder.getRepeatConfig())
                .priority(reminder.getPriority())
                .status("PENDING")
                .notificationChannels(reminder.getNotificationChannels())
                .build();
            
            remindersRepository.save(nextReminder);
            scheduleNotification(nextReminder);
        }
    }

    private LocalDateTime calculateNextOccurrence(Reminders reminder) {
        LocalDateTime current = reminder.getRemindAt();
        
        return switch (reminder.getRepeatType()) {
            case "daily" -> current.plusDays(1);
            case "weekly" -> current.plusWeeks(1);
            case "monthly" -> current.plusMonths(1);
            case "yearly" -> current.plusYears(1);
            default -> null;
        };
    }
}
