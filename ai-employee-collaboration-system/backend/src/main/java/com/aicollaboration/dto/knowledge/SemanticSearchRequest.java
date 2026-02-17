package com.aicollaboration.dto.knowledge;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SemanticSearchRequest {
    
    @NotBlank(message = "Query is required")
    @Size(max = 500, message = "Query must not exceed 500 characters")
    private String query;
    
    @Min(value = 1, message = "Top K must be at least 1")
    @Max(value = 100, message = "Top K must not exceed 100")
    private Integer topK = 10;
    
    @Min(value = 0, message = "Similarity threshold must be between 0 and 1")
    @Max(value = 1, message = "Similarity threshold must be between 0 and 1")
    private Double similarityThreshold = 0.7;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    private String category;
    
    @Size(max = 500, message = "Tags must not exceed 500 characters")
    private String tags;
}
