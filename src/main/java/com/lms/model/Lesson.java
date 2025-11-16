package com.lms.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "lessons")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Lesson {
    
    @Id
    private String id;
    
    @NotBlank(message = "Lesson title is required")
    private String title;
    
    private String description;
    
    @NotNull
    private String courseId; // Reference to course by ID
    
    @NotNull
    private Integer orderIndex;
    
    private ContentType contentType = ContentType.TEXT;
    
    private String content; // For text content or embedded videos
    
    private String videoUrl; // Video file URL
    
    private String documentUrl; // PDF, slides, etc.
    
    private Integer durationMinutes;
    
    private Boolean published = false;
    
    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
    
    public enum ContentType {
        TEXT, VIDEO, DOCUMENT, QUIZ, MIXED
    }
}