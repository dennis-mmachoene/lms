package com.lms.dto;

import com.lms.model.Lesson;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LessonDto {
    
    private String id;
    
    @NotBlank(message = "Lesson title is required")
    private String title;
    
    private String description;
    
    @NotNull(message = "Course ID is required")
    private String courseId;
    
    @NotNull(message = "Order index is required")
    private Integer orderIndex;
    
    @NotNull(message = "Content type is required")
    private String contentType;
    
    private String content;
    
    private String videoUrl;
    
    private String documentUrl;
    
    private Integer durationMinutes;
    
    private Boolean published = false;
    
    public Lesson.ContentType getContentTypeEnum() {
        return Lesson.ContentType.valueOf(contentType.toUpperCase());
    }
}