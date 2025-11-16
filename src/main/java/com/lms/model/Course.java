package com.lms.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Course {
    
    @Id
    private String id;
    
    @NotBlank(message = "Course title is required")
    @Size(min = 5, max = 200)
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(min = 20, max = 5000)
    private String description;
    
    private String category;
    
    @NotNull(message = "Difficulty level is required")
    private DifficultyLevel level = DifficultyLevel.BEGINNER;
    
    private BigDecimal price = BigDecimal.ZERO;
    
    private String thumbnailUrl;
    
    private Boolean published = false;
    
    private Integer durationHours;
    
    private String requirements;
    
    private String learningOutcomes;
    
    @DBRef
    private User instructor;
    
    private String instructorId; // Store instructor ID separately for queries
    
    private List<String> lessonIds = new ArrayList<>(); // Store lesson IDs
    
    private Integer enrollmentCount = 0;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    public enum DifficultyLevel {
        BEGINNER, INTERMEDIATE, ADVANCED
    }
    
    public int getLessonCount() {
        return lessonIds != null ? lessonIds.size() : 0;
    }
}