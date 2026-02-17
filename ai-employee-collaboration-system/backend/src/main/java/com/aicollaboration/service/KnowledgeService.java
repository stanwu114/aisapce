package com.aicollaboration.service;

import com.aicollaboration.entity.Knowledge;
import com.aicollaboration.repository.KnowledgeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeService {

    private final KnowledgeRepository knowledgeRepository;

    public Optional<Knowledge> findById(UUID id) {
        return knowledgeRepository.findById(id);
    }

    public List<Knowledge> findAll() {
        return knowledgeRepository.findAll();
    }

    public List<Knowledge> searchByVectorSimilarity(float[] queryVector, float threshold, int limit) {
        return knowledgeRepository.searchByVectorSimilarity(queryVector, threshold, limit);
    }

    public List<Knowledge> semanticSearch(String query, int limit) {
        float[] queryEmbedding = generateQueryEmbedding(query);
        return knowledgeRepository.searchByVectorSimilarity(queryEmbedding, 0.7f, limit);
    }

    public List<Knowledge> semanticSearchWithThreshold(String query, float threshold, int limit) {
        float[] queryEmbedding = generateQueryEmbedding(query);
        return knowledgeRepository.searchByVectorSimilarity(queryEmbedding, threshold, limit);
    }

    @Transactional
    public Knowledge save(Knowledge knowledge) {
        return knowledgeRepository.save(knowledge);
    }

    @Transactional
    public Knowledge create(Knowledge knowledge) {
        if (knowledge.getId() == null) {
            knowledge.setId(UUID.randomUUID());
        }
        
        if (knowledge.getEmbedding() == null && knowledge.getContent() != null) {
            float[] embedding = generateEmbedding(knowledge.getContent());
            knowledge.setEmbedding(embedding);
        }
        
        return knowledgeRepository.save(knowledge);
    }

    @Transactional
    public Knowledge createWithAutoEmbedding(Knowledge knowledge) {
        if (knowledge.getId() == null) {
            knowledge.setId(UUID.randomUUID());
        }
        
        float[] embedding = generateEmbedding(knowledge.getContent());
        knowledge.setEmbedding(embedding);
        
        return knowledgeRepository.save(knowledge);
    }

    @Transactional
    public Optional<Knowledge> update(UUID id, Knowledge updatedKnowledge) {
        return knowledgeRepository.findById(id).map(existing -> {
            boolean contentChanged = false;
            
            if (updatedKnowledge.getTitle() != null) existing.setTitle(updatedKnowledge.getTitle());
            if (updatedKnowledge.getContent() != null) {
                existing.setContent(updatedKnowledge.getContent());
                contentChanged = true;
            }
            if (updatedKnowledge.getSummary() != null) existing.setSummary(updatedKnowledge.getSummary());
            if (updatedKnowledge.getCategory() != null) existing.setCategory(updatedKnowledge.getCategory());
            if (updatedKnowledge.getSubcategory() != null) existing.setSubcategory(updatedKnowledge.getSubcategory());
            if (updatedKnowledge.getSourceType() != null) existing.setSourceType(updatedKnowledge.getSourceType());
            if (updatedKnowledge.getSourceId() != null) existing.setSourceId(updatedKnowledge.getSourceId());
            if (updatedKnowledge.getSourceName() != null) existing.setSourceName(updatedKnowledge.getSourceName());
            if (updatedKnowledge.getAuthor() != null) existing.setAuthor(updatedKnowledge.getAuthor());
            if (updatedKnowledge.getTags() != null) existing.setTags(updatedKnowledge.getTags());
            if (updatedKnowledge.getKeywords() != null) existing.setKeywords(updatedKnowledge.getKeywords());
            if (updatedKnowledge.getViewCount() != null) existing.setViewCount(updatedKnowledge.getViewCount());
            if (updatedKnowledge.getUseCount() != null) existing.setUseCount(updatedKnowledge.getUseCount());
            if (updatedKnowledge.getRating() != null) existing.setRating(updatedKnowledge.getRating());
            if (updatedKnowledge.getIsVerified() != null) existing.setIsVerified(updatedKnowledge.getIsVerified());
            if (updatedKnowledge.getIsFeatured() != null) existing.setIsFeatured(updatedKnowledge.getIsFeatured());
            
            if (contentChanged) {
                float[] newEmbedding = generateEmbedding(existing.getContent());
                existing.setEmbedding(newEmbedding);
            } else if (updatedKnowledge.getEmbedding() != null) {
                existing.setEmbedding(updatedKnowledge.getEmbedding());
            }
            
            return knowledgeRepository.save(existing);
        });
    }

    @Transactional
    public Optional<Knowledge> regenerateEmbedding(UUID id) {
        return knowledgeRepository.findById(id).map(knowledge -> {
            float[] newEmbedding = generateEmbedding(knowledge.getContent());
            knowledge.setEmbedding(newEmbedding);
            return knowledgeRepository.save(knowledge);
        });
    }

    @Transactional
    public Optional<Knowledge> incrementViewCount(UUID id) {
        return knowledgeRepository.findById(id).map(knowledge -> {
            int currentCount = knowledge.getViewCount() != null ? knowledge.getViewCount() : 0;
            knowledge.setViewCount(currentCount + 1);
            return knowledgeRepository.save(knowledge);
        });
    }

    @Transactional
    public Optional<Knowledge> incrementUseCount(UUID id) {
        return knowledgeRepository.findById(id).map(knowledge -> {
            int currentCount = knowledge.getUseCount() != null ? knowledge.getUseCount() : 0;
            knowledge.setUseCount(currentCount + 1);
            return knowledgeRepository.save(knowledge);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        knowledgeRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (knowledgeRepository.existsById(id)) {
            knowledgeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return knowledgeRepository.existsById(id);
    }

    public long count() {
        return knowledgeRepository.count();
    }

    private float[] generateEmbedding(String content) {
        log.debug("AI Agent placeholder: Generating embedding for content");
        float[] embedding = new float[1536];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) Math.random();
        }
        return embedding;
    }

    private float[] generateQueryEmbedding(String query) {
        log.debug("AI Agent placeholder: Generating embedding for query: {}", query);
        float[] embedding = new float[1536];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) Math.random();
        }
        return embedding;
    }

    public List<Knowledge> findSimilarKnowledge(UUID knowledgeId, int limit) {
        return knowledgeRepository.findById(knowledgeId)
            .map(knowledge -> {
                if (knowledge.getEmbedding() != null) {
                    return knowledgeRepository.searchByVectorSimilarity(knowledge.getEmbedding(), 0.5f, limit + 1);
                }
                return List.<Knowledge>of();
            })
            .orElse(List.of());
    }

    public List<Knowledge> findRelatedKnowledgeByProject(UUID projectId, String query, int limit) {
        log.debug("Finding knowledge related to project {} with query: {}", projectId, query);
        float[] queryEmbedding = generateQueryEmbedding(query);
        return knowledgeRepository.searchByVectorSimilarity(queryEmbedding, 0.7f, limit);
    }
}
