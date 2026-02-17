package com.aicollaboration.repository;

import com.aicollaboration.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {
    
    /**
     * Find documents by project ID
     */
    List<Document> findByProjectId(UUID projectId);
    
    /**
     * Find documents by customer ID
     */
    List<Document> findByCustomerId(UUID customerId);
    
    /**
     * Find documents by type
     */
    List<Document> findByType(String type);
    
    /**
     * Find latest version of documents by parent ID
     */
    List<Document> findByParentIdAndIsLatest(UUID parentId, Boolean isLatest);
    
    /**
     * Find all versions of a document by parent ID
     */
    List<Document> findByParentIdOrderByVersionDesc(UUID parentId);
    
    /**
     * Search documents by vector similarity using cosine distance
     */
    @Query(value = "SELECT *, embedding <-> :queryVector as distance FROM documents WHERE embedding IS NOT NULL AND embedding <-> :queryVector < :threshold ORDER BY distance LIMIT :limit", nativeQuery = true)
    List<Document> searchByVectorSimilarity(@Param("queryVector") float[] queryVector, @Param("threshold") float threshold, @Param("limit") int limit);
}
