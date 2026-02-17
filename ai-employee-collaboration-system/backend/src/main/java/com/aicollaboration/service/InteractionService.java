package com.aicollaboration.service;

import com.aicollaboration.entity.Interaction;
import com.aicollaboration.repository.InteractionRepository;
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
public class InteractionService {

    private final InteractionRepository interactionRepository;

    public Optional<Interaction> findById(UUID id) {
        return interactionRepository.findById(id);
    }

    public List<Interaction> findAll() {
        return interactionRepository.findAll();
    }

    @Transactional
    public Interaction save(Interaction interaction) {
        return interactionRepository.save(interaction);
    }

    @Transactional
    public Interaction create(Interaction interaction) {
        if (interaction.getId() == null) {
            interaction.setId(UUID.randomUUID());
        }
        return interactionRepository.save(interaction);
    }

    @Transactional
    public Interaction recordInteraction(Interaction interaction) {
        if (interaction.getId() == null) {
            interaction.setId(UUID.randomUUID());
        }
        
        Interaction saved = interactionRepository.save(interaction);
        generateAISummaryAsync(saved.getId());
        
        return saved;
    }

    @Transactional
    public Optional<Interaction> update(UUID id, Interaction updatedInteraction) {
        return interactionRepository.findById(id).map(existing -> {
            if (updatedInteraction.getCustomerId() != null) existing.setCustomerId(updatedInteraction.getCustomerId());
            if (updatedInteraction.getProjectId() != null) existing.setProjectId(updatedInteraction.getProjectId());
            if (updatedInteraction.getContactIds() != null) existing.setContactIds(updatedInteraction.getContactIds());
            if (updatedInteraction.getType() != null) existing.setType(updatedInteraction.getType());
            if (updatedInteraction.getSubject() != null) existing.setSubject(updatedInteraction.getSubject());
            if (updatedInteraction.getContent() != null) existing.setContent(updatedInteraction.getContent());
            if (updatedInteraction.getSummary() != null) existing.setSummary(updatedInteraction.getSummary());
            if (updatedInteraction.getKeyPoints() != null) existing.setKeyPoints(updatedInteraction.getKeyPoints());
            if (updatedInteraction.getSentiment() != null) existing.setSentiment(updatedInteraction.getSentiment());
            if (updatedInteraction.getNextActions() != null) existing.setNextActions(updatedInteraction.getNextActions());
            if (updatedInteraction.getNextActionAt() != null) existing.setNextActionAt(updatedInteraction.getNextActionAt());
            if (updatedInteraction.getInteractionAt() != null) existing.setInteractionAt(updatedInteraction.getInteractionAt());
            if (updatedInteraction.getDuration() != null) existing.setDuration(updatedInteraction.getDuration());
            if (updatedInteraction.getLocation() != null) existing.setLocation(updatedInteraction.getLocation());
            return interactionRepository.save(existing);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        interactionRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (interactionRepository.existsById(id)) {
            interactionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return interactionRepository.existsById(id);
    }

    public long count() {
        return interactionRepository.count();
    }

    public void generateAISummaryAsync(UUID interactionId) {
        log.info("Starting AI summary generation for interaction: {}", interactionId);
        interactionRepository.findById(interactionId).ifPresent(interaction -> {
            String summary = generateSummary(interaction);
            String keyPoints = extractKeyPoints(interaction);
            String sentiment = analyzeSentiment(interaction);
            String nextActions = suggestNextActions(interaction);
            
            interaction.setSummary(summary);
            interaction.setKeyPoints(keyPoints);
            interaction.setSentiment(sentiment);
            interaction.setNextActions(nextActions);
            
            interactionRepository.save(interaction);
            log.info("AI summary generation completed for interaction: {}", interactionId);
        });
    }

    private String generateSummary(Interaction interaction) {
        log.debug("AI Agent placeholder: Generating summary for interaction {}", interaction.getId());
        return "AI-generated summary: " + interaction.getSubject() + " - Key discussion points covered.";
    }

    private String extractKeyPoints(Interaction interaction) {
        log.debug("AI Agent placeholder: Extracting key points from interaction {}", interaction.getId());
        return "{\"points\": [\"Key point 1\", \"Key point 2\", \"Key point 3\"]}";
    }

    private String analyzeSentiment(Interaction interaction) {
        log.debug("AI Agent placeholder: Analyzing sentiment for interaction {}", interaction.getId());
        return "positive";
    }

    private String suggestNextActions(Interaction interaction) {
        log.debug("AI Agent placeholder: Suggesting next actions for interaction {}", interaction.getId());
        return "{\"actions\": [{\"action\": \"Follow up on proposal\", \"deadline\": \"2024-12-31\", \"priority\": \"high\"}]}";
    }

    public List<String> getFollowUpSuggestions(UUID interactionId) {
        return interactionRepository.findById(interactionId)
            .map(interaction -> generateFollowUpSuggestions(interaction))
            .orElse(List.of());
    }

    private List<String> generateFollowUpSuggestions(Interaction interaction) {
        log.debug("AI Agent placeholder: Generating follow-up suggestions for interaction {}", interaction.getId());
        return List.of(
            "Schedule a follow-up meeting within 2 weeks",
            "Send detailed proposal document",
            "Connect with decision maker",
            "Provide technical specifications"
        );
    }

    public Optional<LocalDateTime> suggestNextActionDate(UUID interactionId) {
        return interactionRepository.findById(interactionId)
            .map(interaction -> {
                log.debug("AI Agent placeholder: Suggesting next action date for interaction {}", interaction.getId());
                return LocalDateTime.now().plusDays(7);
            });
    }
}
