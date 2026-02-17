package com.aicollaboration.service;

import com.aicollaboration.entity.Document;
import com.aicollaboration.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private static final String UPLOAD_DIR = "uploads/documents/";

    public Optional<Document> findById(UUID id) {
        return documentRepository.findById(id);
    }

    public List<Document> findAll() {
        return documentRepository.findAll();
    }

    public List<Document> findByProjectId(UUID projectId) {
        return documentRepository.findByProjectId(projectId);
    }

    public List<Document> findByCustomerId(UUID customerId) {
        return documentRepository.findByCustomerId(customerId);
    }

    public List<Document> findByType(String type) {
        return documentRepository.findByType(type);
    }

    public List<Document> findLatestVersionsByParentId(UUID parentId) {
        return documentRepository.findByParentIdAndIsLatest(parentId, true);
    }

    public List<Document> findAllVersionsByParentId(UUID parentId) {
        return documentRepository.findByParentIdOrderByVersionDesc(parentId);
    }

    public List<Document> searchBySimilarity(float[] queryVector, float threshold, int limit) {
        return documentRepository.searchByVectorSimilarity(queryVector, threshold, limit);
    }

    @Transactional
    public Document save(Document document) {
        return documentRepository.save(document);
    }

    @Transactional
    public Document create(Document document) {
        if (document.getId() == null) {
            document.setId(UUID.randomUUID());
        }
        return documentRepository.save(document);
    }

    @Transactional
    public Document uploadDocument(MultipartFile file, UUID projectId, UUID customerId, String type) throws IOException {
        String originalFilename = file.getOriginalFilename();
        String fileExtension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        
        String filename = UUID.randomUUID() + fileExtension;
        Path uploadPath = Paths.get(UPLOAD_DIR);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        Path filePath = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
        
        Document document = Document.builder()
            .id(UUID.randomUUID())
            .projectId(projectId)
            .customerId(customerId)
            .name(originalFilename)
            .originalName(originalFilename)
            .type(type)
            .filePath(filePath.toString())
            .fileSize(file.getSize())
            .fileExt(fileExtension)
            .mimeType(file.getContentType())
            .version(1)
            .isLatest(true)
            .build();
        
        Document savedDocument = documentRepository.save(document);
        analyzeDocumentAsync(savedDocument.getId());
        
        return savedDocument;
    }

    @Transactional
    public Optional<Document> createNewVersion(UUID documentId, MultipartFile file) throws IOException {
        return documentRepository.findById(documentId).map(existingDoc -> {
            existingDoc.setIsLatest(false);
            documentRepository.save(existingDoc);
            
            try {
                String originalFilename = file.getOriginalFilename();
                String fileExtension = originalFilename != null && originalFilename.contains(".") 
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
                    : "";
                
                String filename = UUID.randomUUID() + fileExtension;
                Path uploadPath = Paths.get(UPLOAD_DIR);
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                
                UUID parentId = existingDoc.getParentId() != null ? existingDoc.getParentId() : existingDoc.getId();
                
                Document newVersion = Document.builder()
                    .id(UUID.randomUUID())
                    .projectId(existingDoc.getProjectId())
                    .customerId(existingDoc.getCustomerId())
                    .name(originalFilename)
                    .originalName(originalFilename)
                    .type(existingDoc.getType())
                    .filePath(filePath.toString())
                    .fileSize(file.getSize())
                    .fileExt(fileExtension)
                    .mimeType(file.getContentType())
                    .version(existingDoc.getVersion() + 1)
                    .isLatest(true)
                    .parentId(parentId)
                    .build();
                
                Document saved = documentRepository.save(newVersion);
                analyzeDocumentAsync(saved.getId());
                
                return saved;
            } catch (IOException e) {
                log.error("Failed to create new version for document: {}", documentId, e);
                throw new RuntimeException("Failed to create new version", e);
            }
        });
    }

    @Transactional
    public Optional<Document> update(UUID id, Document updatedDocument) {
        return documentRepository.findById(id).map(existing -> {
            if (updatedDocument.getName() != null) existing.setName(updatedDocument.getName());
            if (updatedDocument.getType() != null) existing.setType(updatedDocument.getType());
            if (updatedDocument.getProjectId() != null) existing.setProjectId(updatedDocument.getProjectId());
            if (updatedDocument.getCustomerId() != null) existing.setCustomerId(updatedDocument.getCustomerId());
            if (updatedDocument.getContentText() != null) existing.setContentText(updatedDocument.getContentText());
            if (updatedDocument.getAiAnalysis() != null) existing.setAiAnalysis(updatedDocument.getAiAnalysis());
            if (updatedDocument.getAiSummary() != null) existing.setAiSummary(updatedDocument.getAiSummary());
            if (updatedDocument.getEmbedding() != null) existing.setEmbedding(updatedDocument.getEmbedding());
            if (updatedDocument.getTags() != null) existing.setTags(updatedDocument.getTags());
            return documentRepository.save(existing);
        });
    }

    @Transactional
    public void deleteById(UUID id) {
        documentRepository.deleteById(id);
    }

    @Transactional
    public boolean delete(UUID id) {
        if (documentRepository.existsById(id)) {
            documentRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public boolean existsById(UUID id) {
        return documentRepository.existsById(id);
    }

    public long count() {
        return documentRepository.count();
    }

    public void analyzeDocumentAsync(UUID documentId) {
        log.info("Starting AI analysis for document: {}", documentId);
        documentRepository.findById(documentId).ifPresent(document -> {
            String analysis = analyzeDocumentWithAI(document);
            String summary = generateDocumentSummary(document);
            float[] embedding = generateDocumentEmbedding(document);
            
            document.setAiAnalysis(analysis);
            document.setAiSummary(summary);
            document.setEmbedding(embedding);
            documentRepository.save(document);
            
            log.info("AI analysis completed for document: {}", documentId);
        });
    }

    private String analyzeDocumentWithAI(Document document) {
        log.debug("AI Agent placeholder: Analyzing document {}", document.getId());
        return "{\"status\": \"analyzed\", \"confidence\": 0.95, \"categories\": [\"technical\"], \"entities\": []}";
    }

    private String generateDocumentSummary(Document document) {
        log.debug("AI Agent placeholder: Generating summary for document {}", document.getId());
        return "AI-generated summary placeholder for document: " + document.getName();
    }

    private float[] generateDocumentEmbedding(Document document) {
        log.debug("AI Agent placeholder: Generating embedding for document {}", document.getId());
        float[] embedding = new float[1536];
        for (int i = 0; i < embedding.length; i++) {
            embedding[i] = (float) Math.random();
        }
        return embedding;
    }

    public List<Document> findSimilarDocuments(UUID documentId, int limit) {
        return documentRepository.findById(documentId)
            .map(doc -> {
                if (doc.getEmbedding() != null) {
                    return documentRepository.searchByVectorSimilarity(doc.getEmbedding(), 0.5f, limit);
                }
                return List.<Document>of();
            })
            .orElse(List.of());
    }
}
