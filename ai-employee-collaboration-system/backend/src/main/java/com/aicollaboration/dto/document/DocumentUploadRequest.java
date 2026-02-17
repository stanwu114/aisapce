package com.aicollaboration.dto.document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DocumentUploadRequest {
    
    @NotNull(message = "File is required")
    private MultipartFile file;
    
    @NotBlank(message = "Entity type is required")
    @Size(max = 50, message = "Entity type must not exceed 50 characters")
    private String entityType;
    
    @NotNull(message = "Entity ID is required")
    private Long entityId;
    
    @Size(max = 200, message = "Document name must not exceed 200 characters")
    private String documentName;
    
    @Size(max = 100, message = "Document type must not exceed 100 characters")
    private String documentType;
    
    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;
    
    @Size(max = 500, message = "Tags must not exceed 500 characters")
    private String tags;
}
