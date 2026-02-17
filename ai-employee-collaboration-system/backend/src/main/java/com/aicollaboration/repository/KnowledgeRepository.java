package com.aicollaboration.repository;

import com.aicollaboration.entity.Knowledge;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface KnowledgeRepository extends JpaRepository<Knowledge, UUID> {
    
    /**
     * Search for knowledge entries by vector similarity using cosine distance.
     * Uses pgvector extension's <-> operator for cosine distance calculation.
     * 
     * @param queryVector the query embedding vector
     * @param threshold maximum distance threshold (lower is more similar)
     * @param limit maximum number of results to return
     * @return list of knowledge entries ordered by similarity
     */
    @Query(value = "SELECT *, embedding <-> :queryVector as distance FROM knowledge WHERE embedding <-> :queryVector < :threshold ORDER BY distance LIMIT :limit", nativeQuery = true)
    List<Knowledge> searchByVectorSimilarity(@Param("queryVector") float[] queryVector, @Param("threshold") float threshold, @Param("limit") int limit);
}
